package com.example.waitlist.application.result;

/**
 * Result of dropping a learner, optionally identifying the first learner promoted.
 *
 * @param offeringId offering from which the learner dropped
 * @param learnerId learner who dropped
 * @param status resulting registration status
 * @param promotedLearnerId first promoted learner, or {@code null} if none was promoted
 * @param message human-readable operation result
 */
public record DropResult(String offeringId, String learnerId, String status, String promotedLearnerId, String message) { }
