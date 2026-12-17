package com.example.waitlist.api.dto;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Validated request body for changing an offering's capacity.
 *
 * @param capacity requested capacity, which must be present and zero or greater
 */
@Schema(description = "Request for changing an offering's seat capacity")
public record CapacityRequest(
        @Schema(description = "New non-negative seat capacity", example = "4", minimum = "0")
        @NotNull(message = "capacity is required")
        @Min(value = 0, message = "capacity must be zero or greater")
        Integer capacity
) { }
