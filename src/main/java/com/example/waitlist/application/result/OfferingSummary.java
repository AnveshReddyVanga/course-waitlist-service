package com.example.waitlist.application.result;

/**
 * Read model of offering capacity, current counts, and available seats.
 *
 * @param offeringId offering identifier
 * @param capacity configured seat capacity
 * @param enrolledCount number of active enrollments
 * @param waitlistCount number of queued learners
 * @param availableSeats seats available, clamped to zero when over capacity
 */
public record OfferingSummary(String offeringId, int capacity, int enrolledCount, int waitlistCount, int availableSeats) { }
