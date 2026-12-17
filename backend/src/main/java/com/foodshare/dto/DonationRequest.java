package com.foodshare.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class DonationRequest {

    @NotNull(message = "Donor ID is required")
    private Long donorId;

    @NotBlank(message = "Food name is required")
    @Size(max = 150)
    private String foodName;

    @NotBlank(message = "Food type is required")
    @Size(max = 60)
    private String foodType;

    @NotNull(message = "Quantity in kg is required")
    @Positive(message = "Quantity must be greater than zero")
    private Double quantityKg;

    @Positive(message = "Servings count must be greater than zero")
    private Integer servingsCount;

    @NotBlank(message = "Pickup location is required")
    @Size(max = 255)
    private String pickupLocation;

    @NotNull(message = "Expiry time is required")
    private LocalDateTime expiryTime;

    @Size(max = 500)
    private String description;

    public Long getDonorId() {
        return donorId;
    }

    public void setDonorId(Long donorId) {
        this.donorId = donorId;
    }

    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public String getFoodType() {
        return foodType;
    }

    public void setFoodType(String foodType) {
        this.foodType = foodType;
    }

    public Double getQuantityKg() {
        return quantityKg;
    }

    public void setQuantityKg(Double quantityKg) {
        this.quantityKg = quantityKg;
    }

    public Integer getServingsCount() {
        return servingsCount;
    }

    public void setServingsCount(Integer servingsCount) {
        this.servingsCount = servingsCount;
    }

    public String getPickupLocation() {
        return pickupLocation;
    }

    public void setPickupLocation(String pickupLocation) {
        this.pickupLocation = pickupLocation;
    }

    public LocalDateTime getExpiryTime() {
        return expiryTime;
    }

    public void setExpiryTime(LocalDateTime expiryTime) {
        this.expiryTime = expiryTime;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
