package com.foodshare.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.foodshare.exception.BadRequestException;

import java.util.Arrays;

/**
 * Decision lifecycle status for an NGO's food collection request.
 */
public enum RequestStatus {
    PENDING("Pending"),
    ACCEPTED("Accepted"),
    REJECTED("Rejected"),
    COLLECTED("Collected");

    private final String label;

    RequestStatus(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    @JsonCreator
    public static RequestStatus fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException("Request status cannot be empty");
        }
        String normalized = value.trim();
        return Arrays.stream(values())
                .filter(status -> status.name().equalsIgnoreCase(normalized)
                        || status.label.equalsIgnoreCase(normalized))
                .findFirst()
                .orElseThrow(() -> new BadRequestException(
                        "Invalid request status '" + value + "'. Allowed values: Pending, Accepted, Rejected, Collected"
                ));
    }
}
