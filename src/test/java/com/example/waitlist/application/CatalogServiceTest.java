package com.example.waitlist.application;

import com.example.waitlist.domain.OfferingState;
import com.example.waitlist.eligibility.InMemoryEligibilityStrategy;
import com.example.waitlist.exception.ApiException;
import com.example.waitlist.repository.InMemoryOfferingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CatalogServiceTest {
    private InMemoryOfferingRepository offerings;
    private InMemoryEligibilityStrategy learners;
    private CatalogService catalog;

    @BeforeEach
    void setUp() {
        offerings = new InMemoryOfferingRepository();
        learners = new InMemoryEligibilityStrategy();
        catalog = new CatalogService(offerings, learners);
    }

    @Test
    void createsEmptyOfferingWithRequestedCapacity() {
        var summary = catalog.createOffering("MATH201", 25);

        assertEquals("MATH201", summary.offeringId());
        assertEquals(25, summary.capacity());
        assertEquals(25, summary.availableSeats());
        assertEquals(0, summary.enrolledCount());
        assertEquals(0, summary.waitlistCount());
        assertEquals(25, offerings.findById("MATH201").orElseThrow().capacity());
    }

    @Test
    void duplicateOfferingDoesNotReplaceExistingOffering() {
        catalog.createOffering("MATH201", 25);

        assertThrows(ApiException.class, () -> catalog.createOffering("MATH201", 10));
        assertEquals(25, offerings.findById("MATH201").orElseThrow().capacity());
    }

    @Test
    void learnerRegistrationPreservesEligibilityAndRejectsDuplicate() {
        catalog.registerLearner("L021", false);
        assertFalse(learners.isEligible("L021"));

        assertThrows(ApiException.class, () -> catalog.registerLearner("L021", true));
        assertFalse(learners.isEligible("L021"));
    }
}
