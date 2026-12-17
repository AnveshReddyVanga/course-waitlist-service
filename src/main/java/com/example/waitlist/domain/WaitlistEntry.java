package com.example.waitlist.domain;

import java.time.Instant;

/**
 * Immutable queue entry recording a learner's place in an offering's waitlist.
 *
 * @param offeringId offering associated with the queue entry
 * @param learnerId learner waiting for a seat
 * @param sequence monotonically increasing queue sequence
 * @param createdAt time the learner joined the waitlist
 */
public record WaitlistEntry(String offeringId, String learnerId, long sequence, Instant createdAt) { }
