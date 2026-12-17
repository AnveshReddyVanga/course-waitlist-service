package com.example.waitlist.domain;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * Owns an offering's mutable enrollment and FIFO waitlist state.
 * Callers must hold {@link #lock()} while reading or changing state.
 */
public final class OfferingState {
    private final CourseOffering offering;
    private final Map<String, Enrollment> enrollments = new LinkedHashMap<>();
    private final Deque<WaitlistEntry> waitlist = new ArrayDeque<>();
    private final ReentrantLock lock = new ReentrantLock();
    private long nextSequence = 1L;

    /**
     * Creates an empty aggregate for an offering with the supplied capacity.
     *
     * @param offeringId stable offering identifier
     * @param capacity initial non-negative capacity
     */
    public OfferingState(
            @NotBlank(message = "offeringId must not be blank") String offeringId,
            @Min(value = 0, message = "capacity must not be negative") int capacity) {
        this.offering = new CourseOffering(offeringId, capacity);
    }

    /** @return the offering identifier */
    public String offeringId() { return offering.offeringId(); }

    /** @return the offering entity owned by this aggregate */
    public CourseOffering offering() { return offering; }

    /** @return the current capacity */
    public int capacity() { return offering.capacity(); }

    /**
     * Changes capacity; callers must hold the aggregate lock.
     *
     * @param capacity new non-negative capacity
     */
    public void capacity(int capacity) { offering.updateCapacity(capacity); }

    /** @return lock guarding all mutable aggregate state */
    public ReentrantLock lock() { return lock; }

    /** @return number of active enrollments */
    public int enrolledCount() { return enrollments.size(); }

    /** @return number of waitlisted learners */
    public int waitlistCount() { return waitlist.size(); }

    /**
     * Checks whether the learner currently holds an enrollment.
     *
     * @param learnerId learner to check
     * @return {@code true} when the learner is enrolled
     */
    public boolean isEnrolled(String learnerId) { return enrollments.containsKey(learnerId); }

    /**
     * Checks whether the learner currently appears in the waitlist.
     *
     * @param learnerId learner to check
     * @return {@code true} when the learner is waitlisted
     */
    public boolean isWaitlisted(String learnerId) {
        return waitlist.stream().anyMatch(entry -> entry.learnerId().equals(learnerId));
    }

    /** @return {@code true} when the waitlist has no entries */
    public boolean isWaitlistEmpty() { return waitlist.isEmpty(); }

    /** @return FIFO head, or {@code null} when the queue is empty */
    public WaitlistEntry waitlistHead() { return waitlist.peekFirst(); }

    /** @return and removes the FIFO head; throws when the queue is empty */
    public WaitlistEntry removeWaitlistHead() { return waitlist.removeFirst(); }

    /**
     * Appends an entry to the tail of the FIFO waitlist.
     *
     * @param entry waitlist entry to append
     */
    public void addWaitlistEntry(WaitlistEntry entry) {
        if (entry == null) throw new IllegalArgumentException("waitlist entry must not be null");
        waitlist.addLast(entry);
    }

    /**
     * Adds or replaces the active enrollment for the learner.
     *
     * @param enrollment enrollment to store
     */
    public void addEnrollment(Enrollment enrollment) {
        if (enrollment == null) throw new IllegalArgumentException("enrollment must not be null");
        enrollments.put(enrollment.learnerId(), enrollment);
    }

    /**
     * Removes and returns the learner's active enrollment, or {@code null} if absent.
     *
     * @param learnerId learner whose enrollment is removed
     * @return removed enrollment, or {@code null} if absent
     */
    public Enrollment removeEnrollment(String learnerId) { return enrollments.remove(learnerId); }

    /** @return next monotonically increasing waitlist sequence number */
    public long nextSequence() { return nextSequence++; }

    /** @return immutable snapshot of the waitlist in FIFO order */
    public List<WaitlistEntry> waitlistSnapshot() { return List.copyOf(waitlist); }

    /** @return immutable snapshot of active learner IDs */
    public List<String> enrolledLearnerIds() { return List.copyOf(enrollments.keySet()); }
}
