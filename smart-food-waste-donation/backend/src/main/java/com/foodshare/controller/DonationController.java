package com.foodshare.controller;

import com.foodshare.dto.*;
import com.foodshare.service.DonationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/donations")
public class DonationController {

    private final DonationService donationService;

    @Autowired
    public DonationController(DonationService donationService) {
        this.donationService = donationService;
    }

    @PostMapping
    public ResponseEntity<DonationResponse> postDonation(@Valid @RequestBody DonationRequest request) {
        DonationResponse created = donationService.postDonation(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<DonationResponse>> getAllDonations(
            @RequestParam(required = false) Long donorId,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(donationService.getAllDonations(donorId, status));
    }

    @GetMapping("/available")
    public ResponseEntity<List<DonationResponse>> getAvailableDonations(
            @RequestParam(required = false) String foodType,
            @RequestParam(required = false) String query) {
        return ResponseEntity.ok(donationService.getAvailableDonations(foodType, query));
    }

    @GetMapping("/statistics")
    public ResponseEntity<StatisticsResponse> getStatistics() {
        return ResponseEntity.ok(donationService.getStatistics());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DonationResponse> getDonationById(@PathVariable Long id) {
        return ResponseEntity.ok(donationService.getDonationById(id));
    }

    @PostMapping("/{id}/request")
    public ResponseEntity<CollectionRequestResponse> requestCollection(
            @PathVariable Long id,
            @Valid @RequestBody CollectionRequestDto requestDto) {
        CollectionRequestResponse created = donationService.requestCollection(id, requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<DonationResponse> updateDonationStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest updateRequest) {
        return ResponseEntity.ok(donationService.updateDonationStatus(id, updateRequest));
    }

    @GetMapping("/{id}/requests")
    public ResponseEntity<List<CollectionRequestResponse>> getDonationRequests(@PathVariable Long id) {
        return ResponseEntity.ok(donationService.getRequestsForDonation(id));
    }
}
