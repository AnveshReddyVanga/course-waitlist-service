package com.example.waitlist.domain;

import java.time.Instant;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Immutable record of a learner's enrollment status in an offering.
 *
 * @param offeringId offering associated with the registration
 * @param learnerId learner associated with the registration
 * @param status current registration status
 * @param createdAt time the registration record was created
 */
public record Enrollment(
        @NotBlank(message = "offeringId must not be blank") String offeringId,
        @NotBlank(message = "learnerId must not be blank") String learnerId,
        @NotNull(message = "status must not be null") EnrollmentStatus status,
        Instant createdAt
) {
    public Enrollment {
        if (offeringId == null || offeringId.isBlank()) {
            throw new IllegalArgumentException("offeringId must not be blank");
        }
        if (learnerId == null || learnerId.isBlank()) {
            throw new IllegalArgumentException("learnerId must not be blank");
        }
        if (status == null) {
            throw new IllegalArgumentException("status must not be null");
        }
    }
}
