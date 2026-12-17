package com.example.waitlist.application;

import com.example.waitlist.application.result.OfferingSummary;
import com.example.waitlist.domain.OfferingState;
import com.example.waitlist.eligibility.LearnerRegistry;
import com.example.waitlist.exception.ApiException;
import com.example.waitlist.repository.OfferingRepository;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/** Creates offerings and registers learners for the in-memory service. */
@Service
@Validated
public class CatalogService {
    private final OfferingRepository offerings;
    private final LearnerRegistry learners;

    public CatalogService(OfferingRepository offerings, LearnerRegistry learners) {
        this.offerings = offerings;
        this.learners = learners;
    }

    public OfferingSummary createOffering(
            @NotBlank(message = "offeringId must not be blank") String offeringId,
            @Min(value = 0, message = "capacity must be zero or greater") int capacity) {
        OfferingState state = new OfferingState(offeringId, capacity);
        if (!offerings.addIfAbsent(state)) {
            throw new ApiException(HttpStatus.CONFLICT, "OFFERING_ALREADY_EXISTS",
                    "Offering already exists: " + offeringId);
        }
        return new OfferingSummary(offeringId, capacity, 0, 0, capacity);
    }

    public void registerLearner(
            @NotBlank(message = "learnerId must not be blank") String learnerId,
            boolean eligible) {
        if (!learners.register(learnerId, eligible)) {
            throw new ApiException(HttpStatus.CONFLICT, "LEARNER_ALREADY_EXISTS",
                    "Learner already exists: " + learnerId);
        }
    }
}
