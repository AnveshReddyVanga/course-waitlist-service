package com.example.waitlist.eligibility;

/** Defines the prerequisite check used before enrollment and waitlist promotion. */
public interface EligibilityStrategy {
    /**
     * Returns whether the learner currently satisfies the offering's prerequisite.
     *
     * @param learnerId learner to evaluate
     * @return {@code true} when the learner is eligible
     */
    boolean isEligible(String learnerId);
}
