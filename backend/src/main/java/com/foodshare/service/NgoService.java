package com.foodshare.service;

import com.foodshare.component.DonationMapper;
import com.foodshare.dto.NgoRequest;
import com.foodshare.dto.NgoResponse;
import com.foodshare.exception.ConflictException;
import com.foodshare.exception.ResourceNotFoundException;
import com.foodshare.model.NGO;
import com.foodshare.repository.NgoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NgoService {

    private final NgoRepository ngoRepository;
    private final DonationMapper donationMapper;

    @Autowired
    public NgoService(NgoRepository ngoRepository, DonationMapper donationMapper) {
        this.ngoRepository = ngoRepository;
        this.donationMapper = donationMapper;
    }

    @Transactional
    public NgoResponse registerNgo(NgoRequest request) {
        if (ngoRepository.existsByEmailIgnoreCase(request.getEmail().trim())) {
            throw new ConflictException("An NGO with email '" + request.getEmail() + "' is already registered.");
        }
        if (ngoRepository.existsByRegistrationNumberIgnoreCase(request.getRegistrationNumber().trim())) {
            throw new ConflictException("An NGO with registration number '" + request.getRegistrationNumber() + "' is already registered.");
        }

        NGO ngo = new NGO(
                request.getName().trim(),
                request.getRegistrationNumber().trim().toUpperCase(),
                request.getContactPerson().trim(),
                request.getEmail().trim().toLowerCase(),
                request.getPhone().trim(),
                request.getAddress().trim(),
                request.getCity().trim(),
                request.getCapacityKg() != null ? request.getCapacityKg() : 100.0
        );
        NGO saved = ngoRepository.save(ngo);
        return donationMapper.toNgoResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<NgoResponse> getAllNgos() {
        return ngoRepository.findAll()
                .stream()
                .map(donationMapper::toNgoResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public NgoResponse getNgoById(Long id) {
        return donationMapper.toNgoResponse(findNgoEntity(id));
    }

    public NGO findNgoEntity(Long id) {
        return ngoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("NGO not found with ID: " + id));
    }
}
