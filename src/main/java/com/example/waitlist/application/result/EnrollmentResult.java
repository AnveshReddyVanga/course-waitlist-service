package com.example.waitlist.application.result;
import com.example.waitlist.domain.EnrollmentStatus;

/**
 * Result describing whether a learner was enrolled or added to the waitlist.
 *
 * @param offeringId offering requested
 * @param learnerId learner who requested enrollment
 * @param status enrollment outcome
 * @param message human-readable operation result
 */
public record EnrollmentResult(String offeringId, String learnerId, EnrollmentStatus status, String message) { }
