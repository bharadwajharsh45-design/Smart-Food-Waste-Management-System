package com.foodshare.service;

import com.foodshare.component.DonationMapper;
import com.foodshare.dto.DonorRequest;
import com.foodshare.dto.DonorResponse;
import com.foodshare.exception.ConflictException;
import com.foodshare.exception.ResourceNotFoundException;
import com.foodshare.model.Donor;
import com.foodshare.repository.DonorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DonorService {

    private final DonorRepository donorRepository;
    private final DonationMapper donationMapper;

    @Autowired
    public DonorService(DonorRepository donorRepository, DonationMapper donationMapper) {
        this.donorRepository = donorRepository;
        this.donationMapper = donationMapper;
    }

    @Transactional
    public DonorResponse registerDonor(DonorRequest request) {
        if (donorRepository.existsByEmailIgnoreCase(request.getEmail().trim())) {
            throw new ConflictException("A donor with email '" + request.getEmail() + "' is already registered.");
        }

        Donor donor = new Donor(
                request.getName().trim(),
                request.getOrganizationType().trim(),
                request.getEmail().trim().toLowerCase(),
                request.getPhone().trim(),
                request.getAddress().trim(),
                request.getCity().trim()
        );
        Donor saved = donorRepository.save(donor);
        return donationMapper.toDonorResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<DonorResponse> getAllDonors() {
        return donorRepository.findAll()
                .stream()
                .map(donationMapper::toDonorResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DonorResponse getDonorById(Long id) {
        return donationMapper.toDonorResponse(findDonorEntity(id));
    }

    public Donor findDonorEntity(Long id) {
        return donorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Donor not found with ID: " + id));
    }
}
