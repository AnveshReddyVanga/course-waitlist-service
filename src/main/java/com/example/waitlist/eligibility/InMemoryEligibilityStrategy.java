package com.example.waitlist.eligibility;

import org.springframework.stereotype.Component;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Provides the demo prerequisite source using an in-memory set.
 * Unknown learners are ineligible unless explicitly marked eligible.
 */
@Component
public class InMemoryEligibilityStrategy implements EligibilityStrategy {
    private final Set<String> eligibleLearners = ConcurrentHashMap.newKeySet();

    /** Seeds the demo set with learner IDs {@code L001} through {@code L020}. */
    public InMemoryEligibilityStrategy() {
        for (int i = 1; i <= 20; i++) eligibleLearners.add("L%03d".formatted(i));
    }

    /** Checks the current in-memory eligibility set; null IDs are ineligible. */
    @Override public boolean isEligible(String learnerId) {
        return learnerId != null && eligibleLearners.contains(learnerId);
    }

    /**
     * Adds or removes a learner from the demo eligibility set.
     *
     * @param learnerId learner whose eligibility changes
     * @param eligible whether the learner should be considered eligible
     */
    public void setEligible(String learnerId, boolean eligible) {
        if (learnerId == null || learnerId.isBlank()) throw new IllegalArgumentException("learnerId must not be blank");
        if (eligible) eligibleLearners.add(learnerId); else eligibleLearners.remove(learnerId);
    }
}
