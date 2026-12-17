package com.example.waitlist.api.dto;

/** Result of registering a learner and their eligibility. */
public record LearnerRegistrationResult(String learnerId, boolean eligible) { }
