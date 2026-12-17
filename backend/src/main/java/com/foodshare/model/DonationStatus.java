package com.foodshare.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.foodshare.exception.BadRequestException;

import java.util.Arrays;

/**
 * Lifecycle status of a surplus food donation.
 */
public enum DonationStatus {
    AVAILABLE("Available"),
    REQUESTED("Requested"),
    ACCEPTED("Accepted"),
    COLLECTED("Collected"),
    EXPIRED("Expired");

    private final String label;

    DonationStatus(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    @JsonCreator
    public static DonationStatus fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException("Donation status cannot be empty");
        }
        String normalized = value.trim();
        return Arrays.stream(values())
                .filter(status -> status.name().equalsIgnoreCase(normalized)
                        || status.label.equalsIgnoreCase(normalized))
                .findFirst()
                .orElseThrow(() -> new BadRequestException(
                        "Invalid donation status '" + value + "'. Allowed values: Available, Requested, Accepted, Collected, Expired"
                ));
    }
}
