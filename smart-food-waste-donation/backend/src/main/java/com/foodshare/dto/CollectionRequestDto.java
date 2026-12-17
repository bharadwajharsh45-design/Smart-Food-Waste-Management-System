package com.foodshare.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class CollectionRequestDto {

    @NotNull(message = "NGO ID is required")
    private Long ngoId;

    @Positive(message = "Requested quantity must be greater than zero")
    private Double requestedQuantityKg;

    @Size(max = 300)
    private String pickupNotes;

    public Long getNgoId() {
        return ngoId;
    }

    public void setNgoId(Long ngoId) {
        this.ngoId = ngoId;
    }

    public Double getRequestedQuantityKg() {
        return requestedQuantityKg;
    }

    public void setRequestedQuantityKg(Double requestedQuantityKg) {
        this.requestedQuantityKg = requestedQuantityKg;
    }

    public String getPickupNotes() {
        return pickupNotes;
    }

    public void setPickupNotes(String pickupNotes) {
        this.pickupNotes = pickupNotes;
    }
}
