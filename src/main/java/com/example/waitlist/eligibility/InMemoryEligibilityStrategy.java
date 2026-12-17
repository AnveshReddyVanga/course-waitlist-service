package com.example.waitlist.eligibility;

import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Provides the demo prerequisite source using an in-memory set.
 * Unknown learners are ineligible unless explicitly marked eligible.
 */
@Component
public class InMemoryEligibilityStrategy implements EligibilityStrategy, LearnerRegistry {
    private final Map<String, Boolean> learners = new ConcurrentHashMap<>();

    /** Seeds the demo set with learner IDs {@code L001} through {@code L020}. */
    public InMemoryEligibilityStrategy() {
        for (int i = 1; i <= 20; i++) learners.put("L%03d".formatted(i), true);
    }

    /** Checks the current in-memory eligibility set; null IDs are ineligible. */
    @Override public boolean isEligible(String learnerId) {
        return Boolean.TRUE.equals(learnerId == null ? null : learners.get(learnerId));
    }

    @Override public boolean register(String learnerId, boolean eligible) {
        if (learnerId == null || learnerId.isBlank()) throw new IllegalArgumentException("learnerId must not be blank");
        return learners.putIfAbsent(learnerId, eligible) == null;
    }

    /**
     * Adds or removes a learner from the demo eligibility set.
     *
     * @param learnerId learner whose eligibility changes
     * @param eligible whether the learner should be considered eligible
     */
    public void setEligible(String learnerId, boolean eligible) {
        if (learnerId == null || learnerId.isBlank()) throw new IllegalArgumentException("learnerId must not be blank");
        learners.put(learnerId, eligible);
    }
}
