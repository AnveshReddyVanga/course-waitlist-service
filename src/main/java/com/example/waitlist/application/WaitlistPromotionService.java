package com.example.waitlist.application;

import com.example.waitlist.application.result.PromotionResult;
import com.example.waitlist.domain.Enrollment;
import com.example.waitlist.domain.EnrollmentStatus;
import com.example.waitlist.domain.OfferingState;
import com.example.waitlist.domain.WaitlistEntry;
import com.example.waitlist.eligibility.EligibilityStrategy;
import com.example.waitlist.exception.ApiException;
import com.example.waitlist.repository.OfferingRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** Promotes eligible learners from the head of an offering's FIFO waitlist. */
@Service
public class WaitlistPromotionService {
    private final OfferingRepository repository;
    private final EligibilityStrategy eligibility;

    /**
     * Creates the service with the offering repository and eligibility policy.
     *
     * @param repository source of offering state
     * @param eligibility prerequisite policy
     */
    public WaitlistPromotionService(OfferingRepository repository, EligibilityStrategy eligibility) {
        this.repository = repository; this.eligibility = eligibility;
    }

    /**
     * Locks the offering and attempts promotion according to strict FIFO eligibility.
     *
     * @param offeringId offering whose queue is processed
     * @return promotion outcome
     */
    public PromotionResult promote(String offeringId) {
        OfferingState state = find(offeringId);
        state.lock().lock();
        try { return promoteLocked(state); }
        finally { state.lock().unlock(); }
    }

    /**
     * Promotes eligible queue heads while seats remain; an ineligible head stays queued and blocks later entries.
     *
     * @param state offering state whose lock must already be held by the caller
     * @return promoted learner IDs and whether promotion was blocked by an ineligible head
     */
    public PromotionResult promoteLocked(OfferingState state) {
        List<String> promoted = new ArrayList<>();
        boolean blocked = false;
        while (state.enrolledCount() < state.capacity() && !state.isWaitlistEmpty()) {
            WaitlistEntry head = state.waitlistHead();
            if (!eligibility.isEligible(head.learnerId())) {
                blocked = true;
                break; // Strict FIFO: retain the ineligible head and do not bypass it.
            }
            state.removeWaitlistHead();
            state.addEnrollment(new Enrollment(
                    state.offeringId(), head.learnerId(), EnrollmentStatus.ENROLLED, Instant.now()));
            promoted.add(head.learnerId());
        }
        String message = blocked
                ? "Promotion stopped because the waitlist head is ineligible"
                : "Promotion attempt completed";
        return new PromotionResult(state.offeringId(), List.copyOf(promoted), blocked, message);
    }

    private OfferingState find(String id) {
        return repository.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "OFFERING_NOT_FOUND", "Offering not found: " + id));
    }
}
