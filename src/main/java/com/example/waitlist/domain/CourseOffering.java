package com.example.waitlist.domain;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * Represents an offering's identity and mutable seat capacity.
 * Capacity changes must be made while holding the associated {@link OfferingState} lock.
 */
public final class CourseOffering {
    @NotBlank(message = "offeringId must not be blank")
    private final String offeringId;
    @Min(value = 0, message = "capacity must not be negative")
    private int capacity;

    /**
     * Creates an offering with a validated identifier and non-negative capacity.
     *
     * @param offeringId stable identifier for the offering
     * @param capacity initial non-negative seat capacity
     */
    public CourseOffering(
            @NotBlank(message = "offeringId must not be blank") String offeringId,
            @Min(value = 0, message = "capacity must not be negative") int capacity) {
        if (offeringId == null || offeringId.isBlank()) throw new IllegalArgumentException("offeringId must not be blank");
        updateCapacity(capacity);
        this.offeringId = offeringId;
    }

    /** @return the stable identifier of this offering */
    public String offeringId() { return offeringId; }

    /** @return the current seat capacity */
    public int capacity() { return capacity; }

    /**
     * Replaces the capacity, rejecting negative values.
     *
     * @param capacity new non-negative seat capacity
     */
    public void updateCapacity(int capacity) {
        if (capacity < 0) throw new IllegalArgumentException("capacity must not be negative");
        this.capacity = capacity;
    }
}
