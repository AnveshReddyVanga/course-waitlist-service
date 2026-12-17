package com.example.waitlist.eligibility;

/** Allows learners and their prerequisite eligibility to be registered. */
public interface LearnerRegistry {
    /**
     * Registers a learner if the identifier is not already known.
     *
     * @param learnerId learner identifier
     * @param eligible whether the learner satisfies the prerequisite
     * @return {@code true} when registered
     */
    boolean register(String learnerId, boolean eligible);
}
