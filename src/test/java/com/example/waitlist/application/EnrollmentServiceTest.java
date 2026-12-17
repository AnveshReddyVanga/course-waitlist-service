package com.example.waitlist.application;

import com.example.waitlist.application.result.EnrollmentResult;
import com.example.waitlist.domain.EnrollmentStatus;
import com.example.waitlist.domain.OfferingState;
import com.example.waitlist.eligibility.InMemoryEligibilityStrategy;
import com.example.waitlist.exception.ApiException;
import com.example.waitlist.repository.InMemoryOfferingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

class EnrollmentServiceTest {
    private InMemoryOfferingRepository repository;
    private InMemoryEligibilityStrategy eligibility;
    private WaitlistPromotionService promotion;
    private EnrollmentService enrollment;
    private OfferingCapacityService capacity;

    @BeforeEach void setUp() {
        repository = new InMemoryOfferingRepository();
        repository.add(new OfferingState("TEST", 2));
        eligibility = new InMemoryEligibilityStrategy();
        for (int i = 1; i <= 30; i++) eligibility.setEligible("T%03d".formatted(i), true);
        promotion = new WaitlistPromotionService(repository, eligibility);
        enrollment = new EnrollmentService(repository, eligibility, promotion);
        capacity = new OfferingCapacityService(repository, promotion);
    }

    @Test void enrollsWhenSeatAvailable() {
        assertEquals(EnrollmentStatus.ENROLLED, enrollment.enroll("TEST", "T001").status());
    }

    @Test void waitlistsWhenFullAndPreservesFifo() {
        enrollment.enroll("TEST", "T001"); enrollment.enroll("TEST", "T002");
        assertEquals(EnrollmentStatus.WAITLISTED, enrollment.enroll("TEST", "T003").status());
        assertEquals(EnrollmentStatus.WAITLISTED, enrollment.enroll("TEST", "T004").status());
        enrollment.drop("TEST", "T001");
        assertTrue(repository.findById("TEST").orElseThrow().isEnrolled("T003"));
        assertFalse(repository.findById("TEST").orElseThrow().isEnrolled("T004"));
    }

    @Test void duplicateEnrollmentDoesNotCreateDuplicate() {
        enrollment.enroll("TEST", "T001");
        assertThrows(ApiException.class, () -> enrollment.enroll("TEST", "T001"));
        assertEquals(1, repository.findById("TEST").orElseThrow().enrolledCount());
    }

    @Test void ineligibleQueueHeadIsRetainedAndBlocksLaterLearners() {
        enrollment.enroll("TEST", "T001"); enrollment.enroll("TEST", "T002");
        enrollment.enroll("TEST", "T003"); enrollment.enroll("TEST", "T004");
        eligibility.setEligible("T003", false);
        enrollment.drop("TEST", "T001");
        var state = repository.findById("TEST").orElseThrow();
        assertEquals("T003", state.waitlistHead().learnerId());
        assertFalse(state.isEnrolled("T004"));
        assertEquals(1, state.enrolledCount());
    }

    @Test void explicitRetryPromotesHeadAfterEligibilityChanges() {
        enrollment.enroll("TEST", "T001"); enrollment.enroll("TEST", "T002");
        enrollment.enroll("TEST", "T003");
        eligibility.setEligible("T003", false);
        enrollment.drop("TEST", "T001");
        eligibility.setEligible("T003", true);
        assertEquals(List.of("T003"), promotion.promote("TEST").promotedLearnerIds());
    }

    @Test void explicitRetryRetainsIneligibleHeadAndBlocksLaterLearners() {
        enrollment.enroll("TEST", "T001"); enrollment.enroll("TEST", "T002");
        enrollment.enroll("TEST", "T003"); enrollment.enroll("TEST", "T004");
        eligibility.setEligible("T003", false);
        enrollment.drop("TEST", "T001");

        var result = promotion.promote("TEST");
        var state = repository.findById("TEST").orElseThrow();

        assertTrue(result.promotedLearnerIds().isEmpty());
        assertTrue(result.blockedByIneligibleLearner());
        assertEquals(List.of("T003", "T004"), state.waitlistSnapshot().stream().map(entry -> entry.learnerId()).toList());
        assertFalse(state.isEnrolled("T004"));
    }

    @Test void capacityIncreaseTriggersPromotionAndDecreasePreservesEnrollments() {
        enrollment.enroll("TEST", "T001"); enrollment.enroll("TEST", "T002"); enrollment.enroll("TEST", "T003");
        capacity.updateCapacity("TEST", 3);
        assertEquals(3, repository.findById("TEST").orElseThrow().enrolledCount());
        capacity.updateCapacity("TEST", 1);
        assertEquals(3, repository.findById("TEST").orElseThrow().enrolledCount());
        assertEquals(EnrollmentStatus.WAITLISTED, enrollment.enroll("TEST", "T004").status());
    }

    @Test void rejectsNegativeCapacity() {
        assertThrows(ApiException.class, () -> capacity.updateCapacity("TEST", -1));
        assertEquals(2, repository.findById("TEST").orElseThrow().capacity());
    }

    @Test void repeatedDropDoesNotCorruptState() {
        enrollment.enroll("TEST", "T001");
        enrollment.drop("TEST", "T001");
        assertThrows(ApiException.class, () -> enrollment.drop("TEST", "T001"));
        assertEquals(0, repository.findById("TEST").orElseThrow().enrolledCount());
    }

    @Test void droppingLearnerWhoIsNotEnrolledDoesNotMutateState() {
        enrollment.enroll("TEST", "T001");
        enrollment.enroll("TEST", "T002");
        enrollment.enroll("TEST", "T003");

        assertThrows(ApiException.class, () -> enrollment.drop("TEST", "T004"));
        var state = repository.findById("TEST").orElseThrow();
        assertEquals(2, state.enrolledCount());
        assertEquals(List.of("T003"), state.waitlistSnapshot().stream().map(entry -> entry.learnerId()).toList());
    }

    @Test void learnerCanEnrollAgainAfterDropping() {
        assertEquals(EnrollmentStatus.ENROLLED, enrollment.enroll("TEST", "T001").status());
        enrollment.drop("TEST", "T001");

        assertEquals(EnrollmentStatus.ENROLLED, enrollment.enroll("TEST", "T001").status());
        assertTrue(repository.findById("TEST").orElseThrow().isEnrolled("T001"));
    }

    @Test void zeroCapacityWaitlistsEligibleLearner() {
        capacity.updateCapacity("TEST", 0);

        assertEquals(EnrollmentStatus.WAITLISTED, enrollment.enroll("TEST", "T001").status());
        var state = repository.findById("TEST").orElseThrow();
        assertEquals(0, state.enrolledCount());
        assertEquals(1, state.waitlistCount());
    }

    @Test void rejectsIneligibleEnrollment() {
        assertThrows(ApiException.class, () -> enrollment.enroll("TEST", "UNKNOWN"));
        assertEquals(0, repository.findById("TEST").orElseThrow().enrolledCount());
    }

    @Test void concurrentEnrollmentNeverOverbooks() throws Exception {
        int requests = 20;
        ExecutorService executor = Executors.newFixedThreadPool(requests);
        CountDownLatch ready = new CountDownLatch(requests);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<EnrollmentResult>> futures = new ArrayList<>();
        try {
            for (int i = 1; i <= requests; i++) {
                final String learner = "T%03d".formatted(i);
                futures.add(executor.submit(() -> { ready.countDown(); start.await(); return enrollment.enroll("TEST", learner); }));
            }
            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();
            for (Future<EnrollmentResult> future : futures) future.get(5, TimeUnit.SECONDS);
            var state = repository.findById("TEST").orElseThrow();
            assertEquals(2, state.enrolledCount());
            assertEquals(18, state.waitlistCount());
            assertTrue(state.enrolledLearnerIds().stream().noneMatch(id -> state.waitlistSnapshot().stream().anyMatch(w -> w.learnerId().equals(id))));
        } finally {
            start.countDown(); executor.shutdownNow();
        }
    }

    @Test void concurrentDropsPromoteDistinctLearnersInFifoOrder() throws Exception {
        enrollment.enroll("TEST", "T001");
        enrollment.enroll("TEST", "T002");
        enrollment.enroll("TEST", "T003");
        enrollment.enroll("TEST", "T004");

        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            Future<String> first = executor.submit(() -> {
                ready.countDown();
                start.await();
                return enrollment.drop("TEST", "T001").promotedLearnerId();
            });
            Future<String> second = executor.submit(() -> {
                ready.countDown();
                start.await();
                return enrollment.drop("TEST", "T002").promotedLearnerId();
            });

            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();
            List<String> promoted = List.of(first.get(5, TimeUnit.SECONDS), second.get(5, TimeUnit.SECONDS));
            var state = repository.findById("TEST").orElseThrow();

            assertEquals(List.of("T003", "T004"), promoted.stream().sorted().toList());
            assertEquals(2, state.enrolledCount());
            assertTrue(state.isEnrolled("T003"));
            assertTrue(state.isEnrolled("T004"));
            assertTrue(state.isWaitlistEmpty());
            assertTrue(state.enrolledLearnerIds().stream().noneMatch(id ->
                    state.waitlistSnapshot().stream().anyMatch(entry -> entry.learnerId().equals(id))));
        } finally {
            start.countDown();
            executor.shutdownNow();
        }
    }
}
