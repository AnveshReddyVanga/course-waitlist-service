package com.example.waitlist.domain;

/** Lifecycle states returned for a learner's registration request. */
public enum EnrollmentStatus {
    /** Learner currently holds a seat. */
    ENROLLED,
    /** Learner is waiting for a seat. */
    WAITLISTED,
    /** Learner's active enrollment was removed. */
    DROPPED
}
