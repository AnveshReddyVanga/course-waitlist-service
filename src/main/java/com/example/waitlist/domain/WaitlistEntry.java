package com.example.waitlist.domain;

import java.time.Instant;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

/**
 * Immutable queue entry recording a learner's place in an offering's waitlist.
 *
 * @param offeringId offering associated with the queue entry
 * @param learnerId learner waiting for a seat
 * @param sequence monotonically increasing queue sequence
 * @param createdAt time the learner joined the waitlist
 */
public record WaitlistEntry(
        @NotBlank(message = "offeringId must not be blank") String offeringId,
        @NotBlank(message = "learnerId must not be blank") String learnerId,
        @Positive(message = "sequence must be positive") long sequence,
        Instant createdAt
) {
    public WaitlistEntry {
        if (offeringId == null || offeringId.isBlank()) {
            throw new IllegalArgumentException("offeringId must not be blank");
        }
        if (learnerId == null || learnerId.isBlank()) {
            throw new IllegalArgumentException("learnerId must not be blank");
        }
        if (sequence < 1) {
            throw new IllegalArgumentException("sequence must be positive");
        }
    }
}
