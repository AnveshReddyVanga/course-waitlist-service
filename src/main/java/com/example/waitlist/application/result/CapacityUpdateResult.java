package com.example.waitlist.application.result;

/**
 * Result of a capacity change, including the resulting enrollment and queue counts.
 *
 * @param offeringId offering whose capacity changed
 * @param capacity updated capacity
 * @param enrolledCount number of active enrollments after the update
 * @param waitlistCount number of waitlisted learners after the update
 * @param message human-readable operation result
 */
public record CapacityUpdateResult(String offeringId, int capacity, int enrolledCount, int waitlistCount, String message) { }
