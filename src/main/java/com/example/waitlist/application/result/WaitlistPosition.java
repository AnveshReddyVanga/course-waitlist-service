package com.example.waitlist.application.result;

/**
 * Read model for a learner's one-based position in the waitlist.
 *
 * @param learnerId learner currently in the queue
 * @param position one-based FIFO position
 */
public record WaitlistPosition(String learnerId, int position) { }
