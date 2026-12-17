package com.example.waitlist.domain;

import java.time.Instant;

/**
 * Immutable record of a learner's enrollment status in an offering.
 *
 * @param offeringId offering associated with the registration
 * @param learnerId learner associated with the registration
 * @param status current registration status
 * @param createdAt time the registration record was created
 */
public record Enrollment(String offeringId, String learnerId, EnrollmentStatus status, Instant createdAt) { }
