package com.example.waitlist.application.result;
import java.util.List;

/**
 * Outcome of a promotion attempt, including promoted IDs and any FIFO block reason.
 *
 * @param offeringId offering processed
 * @param promotedLearnerIds learner IDs promoted in queue order
 * @param blockedByIneligibleLearner whether an ineligible queue head stopped promotion
 * @param message human-readable operation result
 */
public record PromotionResult(String offeringId, List<String> promotedLearnerIds, boolean blockedByIneligibleLearner, String message) { }
