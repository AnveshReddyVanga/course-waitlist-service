package com.example.waitlist.api.dto;
import jakarta.validation.constraints.Min;

/**
 * Validated request body for changing an offering's capacity.
 *
 * @param capacity requested capacity, which must be zero or greater
 */
public record CapacityRequest(@Min(value = 0, message = "capacity must be zero or greater") int capacity) { }
