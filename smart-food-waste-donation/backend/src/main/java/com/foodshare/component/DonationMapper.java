package com.foodshare.component;

import com.foodshare.dto.*;
import com.foodshare.model.CollectionRequest;
import com.foodshare.model.Donation;
import com.foodshare.model.Donor;
import com.foodshare.model.NGO;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Spring Component responsible for converting JPA entities into API response DTOs.
 */
@Component
public class DonationMapper {

    public DonorResponse toDonorResponse(Donor donor) {
        DonorResponse response = new DonorResponse();
        response.setId(donor.getId());
        response.setName(donor.getName());
        response.setOrganizationType(donor.getOrganizationType());
        response.setEmail(donor.getEmail());
        response.setPhone(donor.getPhone());
        response.setAddress(donor.getAddress());
        response.setCity(donor.getCity());
        response.setCreatedAt(donor.getCreatedAt());
        return response;
    }

    public NgoResponse toNgoResponse(NGO ngo) {
        NgoResponse response = new NgoResponse();
        response.setId(ngo.getId());
        response.setName(ngo.getName());
        response.setRegistrationNumber(ngo.getRegistrationNumber());
        response.setContactPerson(ngo.getContactPerson());
        response.setEmail(ngo.getEmail());
        response.setPhone(ngo.getPhone());
        response.setAddress(ngo.getAddress());
        response.setCity(ngo.getCity());
        response.setCapacityKg(ngo.getCapacityKg());
        response.setCreatedAt(ngo.getCreatedAt());
        return response;
    }

    public CollectionRequestResponse toCollectionRequestResponse(CollectionRequest req) {
        CollectionRequestResponse response = new CollectionRequestResponse();
        response.setId(req.getId());
        response.setDonationId(req.getDonation().getId());
        response.setFoodName(req.getDonation().getFoodName());
        response.setFoodType(req.getDonation().getFoodType());
        response.setPickupLocation(req.getDonation().getPickupLocation());
        response.setExpiryTime(req.getDonation().getExpiryTime());
        response.setDonationStatus(req.getDonation().getStatus().getLabel());
        response.setDonorName(req.getDonation().getDonor().getName());
        response.setNgoId(req.getNgo().getId());
        response.setNgoName(req.getNgo().getName());
        response.setNgoPhone(req.getNgo().getPhone());
        response.setRequestedQuantityKg(req.getRequestedQuantityKg());
        response.setPickupNotes(req.getPickupNotes());
        response.setStatus(req.getStatus().getLabel());
        response.setRequestedAt(req.getRequestedAt());
        response.setRespondedAt(req.getRespondedAt());
        response.setCollectedAt(req.getCollectedAt());
        return response;
    }

    public DonationResponse toDonationResponse(Donation donation, List<CollectionRequest> requests) {
        DonationResponse response = new DonationResponse();
        response.setId(donation.getId());
        response.setDonorId(donation.getDonor().getId());
        response.setDonorName(donation.getDonor().getName());
        response.setDonorOrganizationType(donation.getDonor().getOrganizationType());
        response.setDonorPhone(donation.getDonor().getPhone());
        response.setFoodName(donation.getFoodName());
        response.setFoodType(donation.getFoodType());
        response.setQuantityKg(donation.getQuantityKg());
        response.setServingsCount(donation.getServingsCount());
        response.setPickupLocation(donation.getPickupLocation());
        response.setExpiryTime(donation.getExpiryTime());
        response.setDescription(donation.getDescription());
        response.setStatus(donation.getStatus().getLabel());
        response.setCreatedAt(donation.getCreatedAt());
        response.setUpdatedAt(donation.getUpdatedAt());
        response.setRequests(requests.stream().map(this::toCollectionRequestResponse).toList());
        return response;
    }
}
