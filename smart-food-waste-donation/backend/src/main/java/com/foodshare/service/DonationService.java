package com.foodshare.service;

import com.foodshare.component.DonationMapper;
import com.foodshare.dto.*;
import com.foodshare.exception.BadRequestException;
import com.foodshare.exception.ConflictException;
import com.foodshare.exception.ResourceNotFoundException;
import com.foodshare.model.*;
import com.foodshare.repository.CollectionRequestRepository;
import com.foodshare.repository.DonationRepository;
import com.foodshare.repository.DonorRepository;
import com.foodshare.repository.NgoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DonationService {

    private final DonationRepository donationRepository;
    private final CollectionRequestRepository collectionRequestRepository;
    private final DonorRepository donorRepository;
    private final NgoRepository ngoRepository;
    private final DonorService donorService;
    private final NgoService ngoService;
    private final DonationMapper donationMapper;

    @Autowired
    public DonationService(DonationRepository donationRepository,
                           CollectionRequestRepository collectionRequestRepository,
                           DonorRepository donorRepository,
                           NgoRepository ngoRepository,
                           DonorService donorService,
                           NgoService ngoService,
                           DonationMapper donationMapper) {
        this.donationRepository = donationRepository;
        this.collectionRequestRepository = collectionRequestRepository;
        this.donorRepository = donorRepository;
        this.ngoRepository = ngoRepository;
        this.donorService = donorService;
        this.ngoService = ngoService;
        this.donationMapper = donationMapper;
    }

    @Transactional
    public DonationResponse postDonation(DonationRequest request) {
        if (!request.getExpiryTime().isAfter(LocalDateTime.now())) {
            throw new BadRequestException("Expiry time must be in the future.");
        }

        Donor donor = donorService.findDonorEntity(request.getDonorId());

        Donation donation = new Donation();
        donation.setDonor(donor);
        donation.setFoodName(request.getFoodName().trim());
        donation.setFoodType(request.getFoodType().trim());
        donation.setQuantityKg(request.getQuantityKg());
        donation.setServingsCount(
                request.getServingsCount() != null
                        ? request.getServingsCount()
                        : Math.max(1, (int) Math.round(request.getQuantityKg() * 2.5))
        );
        donation.setPickupLocation(request.getPickupLocation().trim());
        donation.setExpiryTime(request.getExpiryTime());
        donation.setDescription(request.getDescription() != null ? request.getDescription().trim() : null);
        donation.setStatus(DonationStatus.AVAILABLE);

        Donation saved = donationRepository.save(donation);
        return donationMapper.toDonationResponse(saved, List.of());
    }

    @Transactional
    public List<DonationResponse> getAvailableDonations(String foodType, String query) {
        markExpiredDonations();

        List<Donation> available = donationRepository.findByStatusInAndExpiryTimeAfterOrderByExpiryTimeAsc(
                List.of(DonationStatus.AVAILABLE, DonationStatus.REQUESTED),
                LocalDateTime.now()
        );

        return available.stream()
                .filter(d -> foodType == null || foodType.isBlank()
                        || "All".equalsIgnoreCase(foodType)
                        || d.getFoodType().equalsIgnoreCase(foodType.trim()))
                .filter(d -> matchesSearchQuery(d, query))
                .map(this::toDetailedDonationResponse)
                .toList();
    }

    @Transactional
    public List<DonationResponse> getAllDonations(Long donorId, String status) {
        markExpiredDonations();

        List<Donation> donations = (donorId != null)
                ? donationRepository.findByDonorIdOrderByCreatedAtDesc(donorId)
                : donationRepository.findAllByOrderByCreatedAtDesc();

        if (status != null && !status.isBlank() && !"All".equalsIgnoreCase(status)) {
            DonationStatus filterStatus = DonationStatus.fromString(status);
            donations = donations.stream()
                    .filter(d -> d.getStatus() == filterStatus)
                    .toList();
        }

        return donations.stream()
                .map(this::toDetailedDonationResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DonationResponse getDonationById(Long id) {
        Donation donation = findDonationEntity(id);
        return toDetailedDonationResponse(donation);
    }

    @Transactional
    public CollectionRequestResponse requestCollection(Long donationId, CollectionRequestDto dto) {
        Donation donation = findDonationEntity(donationId);
        NGO ngo = ngoService.findNgoEntity(dto.getNgoId());

        if (donation.getExpiryTime().isBefore(LocalDateTime.now())) {
            donation.setStatus(DonationStatus.EXPIRED);
            donationRepository.save(donation);
            throw new BadRequestException("This donation has already expired and cannot be requested.");
        }

        if (donation.getStatus() == DonationStatus.ACCEPTED || donation.getStatus() == DonationStatus.COLLECTED) {
            throw new ConflictException("This donation has already been " + donation.getStatus().getLabel().toLowerCase() + ".");
        }

        collectionRequestRepository.findByDonationIdAndNgoIdAndStatusIn(
                donationId,
                ngo.getId(),
                List.of(RequestStatus.PENDING, RequestStatus.ACCEPTED)
        ).ifPresent(existing -> {
            throw new ConflictException("Your NGO already has an active request for this donation.");
        });

        double requestedQty = dto.getRequestedQuantityKg() != null
                ? dto.getRequestedQuantityKg()
                : donation.getQuantityKg();

        if (requestedQty > donation.getQuantityKg()) {
            throw new BadRequestException(
                    "Requested quantity (" + requestedQty + " kg) exceeds available quantity (" + donation.getQuantityKg() + " kg)."
            );
        }

        CollectionRequest request = new CollectionRequest();
        request.setDonation(donation);
        request.setNgo(ngo);
        request.setRequestedQuantityKg(requestedQty);
        request.setPickupNotes(dto.getPickupNotes() != null ? dto.getPickupNotes().trim() : null);
        request.setStatus(RequestStatus.PENDING);

        donation.setStatus(DonationStatus.REQUESTED);
        donationRepository.save(donation);

        CollectionRequest saved = collectionRequestRepository.save(request);
        return donationMapper.toCollectionRequestResponse(saved);
    }

    @Transactional
    public DonationResponse updateDonationStatus(Long donationId, StatusUpdateRequest updateRequest) {
        Donation donation = findDonationEntity(donationId);
        String rawStatus = updateRequest.getStatus().trim();

        // Support rejecting a pending request via status="Rejected" (returns donation to Available if no pending requests remain)
        if ("REJECTED".equalsIgnoreCase(rawStatus) || "Reject".equalsIgnoreCase(rawStatus)) {
            return rejectRequestOnDonation(donation, updateRequest.getRequestId());
        }

        DonationStatus targetStatus = DonationStatus.fromString(rawStatus);
        switch (targetStatus) {
            case ACCEPTED -> acceptRequestOnDonation(donation, updateRequest.getRequestId());
            case COLLECTED -> markDonationCollected(donation, updateRequest.getRequestId());
            case AVAILABLE -> resetDonationToAvailable(donation, updateRequest.getRequestId());
            case REQUESTED -> {
                if (donation.getStatus() == DonationStatus.COLLECTED) {
                    throw new BadRequestException("Collected donations cannot move back to Requested.");
                }
                donation.setStatus(DonationStatus.REQUESTED);
            }
            case EXPIRED -> donation.setStatus(DonationStatus.EXPIRED);
        }

        Donation saved = donationRepository.save(donation);
        return toDetailedDonationResponse(saved);
    }

    @Transactional
    public CollectionRequestResponse decideCollectionRequest(Long requestId, String decision) {
        CollectionRequest target = collectionRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Collection request not found with ID: " + requestId));

        if ("ACCEPT".equalsIgnoreCase(decision) || "ACCEPTED".equalsIgnoreCase(decision)) {
            StatusUpdateRequest req = new StatusUpdateRequest();
            req.setStatus(DonationStatus.ACCEPTED.getLabel());
            req.setRequestId(requestId);
            updateDonationStatus(target.getDonation().getId(), req);
        } else if ("REJECT".equalsIgnoreCase(decision) || "REJECTED".equalsIgnoreCase(decision)) {
            StatusUpdateRequest req = new StatusUpdateRequest();
            req.setStatus("Rejected");
            req.setRequestId(requestId);
            updateDonationStatus(target.getDonation().getId(), req);
        } else if ("COLLECT".equalsIgnoreCase(decision) || "COLLECTED".equalsIgnoreCase(decision)) {
            StatusUpdateRequest req = new StatusUpdateRequest();
            req.setStatus(DonationStatus.COLLECTED.getLabel());
            req.setRequestId(requestId);
            updateDonationStatus(target.getDonation().getId(), req);
        } else {
            throw new BadRequestException("Decision must be Accepted, Rejected, or Collected.");
        }

        CollectionRequest refreshed = collectionRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Collection request not found with ID: " + requestId));
        return donationMapper.toCollectionRequestResponse(refreshed);
    }

    @Transactional(readOnly = true)
    public List<CollectionRequestResponse> getRequestsForDonation(Long donationId) {
        findDonationEntity(donationId);
        return collectionRequestRepository.findByDonationIdOrderByRequestedAtDesc(donationId)
                .stream()
                .map(donationMapper::toCollectionRequestResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CollectionRequestResponse> getRequestsByNgo(Long ngoId) {
        ngoService.findNgoEntity(ngoId);
        return collectionRequestRepository.findByNgoIdOrderByRequestedAtDesc(ngoId)
                .stream()
                .map(donationMapper::toCollectionRequestResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CollectionRequestResponse> getAllRequests() {
        return collectionRequestRepository.findAllByOrderByRequestedAtDesc()
                .stream()
                .map(donationMapper::toCollectionRequestResponse)
                .toList();
    }

    @Transactional
    public StatisticsResponse getStatistics() {
        markExpiredDonations();

        List<Donation> allDonations = donationRepository.findAll();

        StatisticsResponse stats = new StatisticsResponse();
        stats.setTotalDonations(allDonations.size());
        stats.setAvailableDonations(donationRepository.countByStatus(DonationStatus.AVAILABLE));
        stats.setRequestedDonations(donationRepository.countByStatus(DonationStatus.REQUESTED));
        stats.setAcceptedDonations(donationRepository.countByStatus(DonationStatus.ACCEPTED));
        stats.setCollectedDonations(donationRepository.countByStatus(DonationStatus.COLLECTED));
        stats.setExpiredDonations(donationRepository.countByStatus(DonationStatus.EXPIRED));

        stats.setTotalQuantityPostedKg(roundTwo(donationRepository.sumTotalQuantityKg()));
        stats.setTotalQuantityCollectedKg(roundTwo(donationRepository.sumQuantityKgByStatus(DonationStatus.COLLECTED)));
        stats.setTotalServingsSaved(donationRepository.sumServingsByStatus(DonationStatus.COLLECTED));
        stats.setTotalDonors(donorRepository.count());
        stats.setTotalNgos(ngoRepository.count());
        stats.setTotalCollectionRequests(collectionRequestRepository.count());

        Map<String, Long> byFoodType = allDonations.stream()
                .collect(Collectors.groupingBy(
                        Donation::getFoodType,
                        LinkedHashMap::new,
                        Collectors.counting()
                ));
        stats.setDonationsByFoodType(byFoodType);

        return stats;
    }

    private void acceptRequestOnDonation(Donation donation, Long requestId) {
        if (donation.getStatus() == DonationStatus.COLLECTED) {
            throw new BadRequestException("Cannot accept a request for an already collected donation.");
        }

        List<CollectionRequest> pendingRequests =
                collectionRequestRepository.findByDonationIdAndStatus(donation.getId(), RequestStatus.PENDING);

        if (!pendingRequests.isEmpty()) {
            CollectionRequest chosen = resolveTargetRequest(pendingRequests, requestId);
            LocalDateTime now = LocalDateTime.now();

            for (CollectionRequest req : pendingRequests) {
                if (req.getId().equals(chosen.getId())) {
                    req.setStatus(RequestStatus.ACCEPTED);
                    req.setRespondedAt(now);
                } else {
                    req.setStatus(RequestStatus.REJECTED);
                    req.setRespondedAt(now);
                }
            }
            collectionRequestRepository.saveAll(pendingRequests);
        }

        donation.setStatus(DonationStatus.ACCEPTED);
    }

    private DonationResponse rejectRequestOnDonation(Donation donation, Long requestId) {
        List<CollectionRequest> pendingRequests =
                collectionRequestRepository.findByDonationIdAndStatus(donation.getId(), RequestStatus.PENDING);

        if (pendingRequests.isEmpty()) {
            throw new BadRequestException("No pending collection requests found to reject for donation ID: " + donation.getId());
        }

        CollectionRequest target = resolveTargetRequest(pendingRequests, requestId);
        target.setStatus(RequestStatus.REJECTED);
        target.setRespondedAt(LocalDateTime.now());
        collectionRequestRepository.save(target);

        boolean stillHasPending = pendingRequests.stream()
                .anyMatch(r -> !r.getId().equals(target.getId()) && r.getStatus() == RequestStatus.PENDING);

        donation.setStatus(stillHasPending ? DonationStatus.REQUESTED : DonationStatus.AVAILABLE);
        Donation saved = donationRepository.save(donation);
        return toDetailedDonationResponse(saved);
    }

    private void markDonationCollected(Donation donation, Long requestId) {
        LocalDateTime now = LocalDateTime.now();
        List<CollectionRequest> requests =
                collectionRequestRepository.findByDonationIdOrderByRequestedAtDesc(donation.getId());

        CollectionRequest target = null;
        if (requestId != null) {
            target = requests.stream()
                    .filter(r -> r.getId().equals(requestId))
                    .findFirst()
                    .orElseThrow(() -> new ResourceNotFoundException("Collection request not found with ID: " + requestId));
        } else {
            target = requests.stream()
                    .filter(r -> r.getStatus() == RequestStatus.ACCEPTED || r.getStatus() == RequestStatus.PENDING)
                    .findFirst()
                    .orElse(null);
        }

        if (target != null) {
            target.setStatus(RequestStatus.COLLECTED);
            if (target.getRespondedAt() == null) {
                target.setRespondedAt(now);
            }
            target.setCollectedAt(now);
            collectionRequestRepository.save(target);
        }

        donation.setStatus(DonationStatus.COLLECTED);
    }

    private void resetDonationToAvailable(Donation donation, Long requestId) {
        if (donation.getStatus() == DonationStatus.COLLECTED) {
            throw new BadRequestException("Collected donations cannot be reverted to Available.");
        }
        if (requestId != null) {
            rejectRequestOnDonation(donation, requestId);
            return;
        }
        donation.setStatus(DonationStatus.AVAILABLE);
    }

    private CollectionRequest resolveTargetRequest(List<CollectionRequest> candidates, Long requestId) {
        if (requestId == null) {
            return candidates.get(0);
        }
        return candidates.stream()
                .filter(r -> r.getId().equals(requestId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Pending collection request not found with ID: " + requestId
                ));
    }

    private void markExpiredDonations() {
        LocalDateTime now = LocalDateTime.now();
        List<Donation> activeDonations = donationRepository.findAll().stream()
                .filter(d -> (d.getStatus() == DonationStatus.AVAILABLE || d.getStatus() == DonationStatus.REQUESTED)
                        && d.getExpiryTime().isBefore(now))
                .toList();

        if (!activeDonations.isEmpty()) {
            activeDonations.forEach(d -> d.setStatus(DonationStatus.EXPIRED));
            donationRepository.saveAll(activeDonations);
        }
    }

    private boolean matchesSearchQuery(Donation donation, String query) {
        if (query == null || query.isBlank()) {
            return true;
        }
        String needle = query.trim().toLowerCase();
        return donation.getFoodName().toLowerCase().contains(needle)
                || donation.getPickupLocation().toLowerCase().contains(needle)
                || donation.getDonor().getName().toLowerCase().contains(needle)
                || donation.getFoodType().toLowerCase().contains(needle);
    }

    private Donation findDonationEntity(Long id) {
        return donationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Donation not found with ID: " + id));
    }

    private DonationResponse toDetailedDonationResponse(Donation donation) {
        List<CollectionRequest> requests =
                collectionRequestRepository.findByDonationIdOrderByRequestedAtDesc(donation.getId());
        return donationMapper.toDonationResponse(donation, requests);
    }

    private double roundTwo(Double value) {
        if (value == null) {
            return 0.0;
        }
        return Math.round(value * 100.0) / 100.0;
    }
}
