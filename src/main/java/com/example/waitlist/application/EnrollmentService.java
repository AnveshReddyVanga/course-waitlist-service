package com.example.waitlist.application;

import com.example.waitlist.application.result.DropResult;
import com.example.waitlist.application.result.EnrollmentResult;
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

/** Coordinates enrollment and drop use cases while preserving offering state invariants. */
@Service
public class EnrollmentService {
    private final OfferingRepository repository;
    private final EligibilityStrategy eligibility;
    private final WaitlistPromotionService promotionService;

    /**
     * Creates the service with repository, eligibility, and promotion collaborators.
     *
     * @param repository source of offering state
     * @param eligibility prerequisite policy
     * @param promotionService waitlist promotion use case
     */
    public EnrollmentService(OfferingRepository repository, EligibilityStrategy eligibility,
                             WaitlistPromotionService promotionService) {
        this.repository = repository; this.eligibility = eligibility; this.promotionService = promotionService;
    }

    /**
     * Registers an eligible learner directly when possible, otherwise appends them to the FIFO waitlist.
     * The entire state transition is protected by the offering lock.
     *
     * @param offeringId offering requested
     * @param learnerId learner requesting enrollment
     * @return enrollment or waitlist outcome
     */
    public EnrollmentResult enroll(String offeringId, String learnerId) {
        validateLearnerId(learnerId);
        OfferingState state = find(offeringId);
        state.lock().lock();
        try {
            if (state.isEnrolled(learnerId) || containsWaitlisted(state, learnerId)) {
                throw new ApiException(HttpStatus.CONFLICT, "DUPLICATE_REGISTRATION", "Learner is already enrolled or waitlisted");
            }
            if (!eligibility.isEligible(learnerId)) {
                throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "PREREQUISITE_NOT_MET", "Learner does not satisfy the prerequisite");
            }
            // Never bypass an existing queue, including a blocked strict-FIFO head.
            if (state.enrolledCount() < state.capacity() && state.isWaitlistEmpty()) {
                state.addEnrollment(new Enrollment(offeringId, learnerId, EnrollmentStatus.ENROLLED, Instant.now()));
                return new EnrollmentResult(offeringId, learnerId, EnrollmentStatus.ENROLLED, "Enrollment successful");
            }
            state.addWaitlistEntry(new WaitlistEntry(offeringId, learnerId, state.nextSequence(), Instant.now()));
            return new EnrollmentResult(offeringId, learnerId, EnrollmentStatus.WAITLISTED, "Learner added to waitlist");
        } finally { state.lock().unlock(); }
    }

    /**
     * Removes an active enrollment and attempts promotion before releasing the offering lock.
     *
     * @param offeringId offering to leave
     * @param learnerId learner dropping the enrollment
     * @return the drop outcome and the first learner promoted, if any
     */
    public DropResult drop(String offeringId, String learnerId) {
        validateLearnerId(learnerId);
        OfferingState state = find(offeringId);
        state.lock().lock();
        try {
            Enrollment removed = state.removeEnrollment(learnerId);
            if (removed == null) throw new ApiException(HttpStatus.CONFLICT, "LEARNER_NOT_ENROLLED", "Learner is not currently enrolled in this offering");
            var result = promotionService.promoteLocked(state);
            String promotedId = result.promotedLearnerIds().isEmpty() ? null : result.promotedLearnerIds().get(0);
            return new DropResult(offeringId, learnerId, "DROPPED", promotedId, "Enrollment dropped; " + result.message());
        } finally { state.lock().unlock(); }
    }

    private boolean containsWaitlisted(OfferingState state, String learnerId) {
        return state.isWaitlisted(learnerId);
    }
    private void validateLearnerId(String learnerId) {
        if (learnerId == null || learnerId.isBlank()) throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "learnerId must not be blank");
    }
    private OfferingState find(String id) {
        if (id == null || id.isBlank()) throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "offeringId must not be blank");
        return repository.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "OFFERING_NOT_FOUND", "Offering not found: " + id));
    }
}
