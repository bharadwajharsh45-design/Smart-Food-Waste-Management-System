package com.foodshare.controller;

import com.foodshare.dto.CollectionRequestResponse;
import com.foodshare.dto.StatusUpdateRequest;
import com.foodshare.service.DonationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/requests")
public class CollectionRequestController {

    private final DonationService donationService;

    @Autowired
    public CollectionRequestController(DonationService donationService) {
        this.donationService = donationService;
    }

    @GetMapping
    public ResponseEntity<List<CollectionRequestResponse>> getAllRequests() {
        return ResponseEntity.ok(donationService.getAllRequests());
    }

    @GetMapping("/ngo/{ngoId}")
    public ResponseEntity<List<CollectionRequestResponse>> getRequestsByNgo(@PathVariable Long ngoId) {
        return ResponseEntity.ok(donationService.getRequestsByNgo(ngoId));
    }

    @PutMapping("/{requestId}/decision")
    public ResponseEntity<CollectionRequestResponse> decideRequest(
            @PathVariable Long requestId,
            @Valid @RequestBody StatusUpdateRequest updateRequest) {
        return ResponseEntity.ok(donationService.decideCollectionRequest(requestId, updateRequest.getStatus()));
    }
}
