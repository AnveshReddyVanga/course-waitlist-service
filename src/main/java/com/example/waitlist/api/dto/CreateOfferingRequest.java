package com.example.waitlist.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Validated request for registering a new course offering. */
@Schema(description = "New course offering")
public record CreateOfferingRequest(
        @Schema(description = "Unique offering identifier", example = "MATH201")
        @NotBlank(message = "offeringId must not be blank")
        String offeringId,
        @Schema(description = "Initial seat capacity", example = "25", minimum = "0")
        @NotNull(message = "capacity is required")
        @Min(value = 0, message = "capacity must be zero or greater")
        Integer capacity
) { }
