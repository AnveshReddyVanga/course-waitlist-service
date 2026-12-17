package com.example.waitlist.application;

import com.example.waitlist.application.result.CapacityUpdateResult;
import com.example.waitlist.domain.OfferingState;
import com.example.waitlist.exception.ApiException;
import com.example.waitlist.repository.OfferingRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/** Applies capacity changes and coordinates promotion when additional seats open. */
@Service
public class OfferingCapacityService {
    private final OfferingRepository repository;
    private final WaitlistPromotionService promotionService;
    /**
     * Creates the service with the offering repository and promotion use case.
     *
     * @param repository source of offering state
     * @param promotionService waitlist promotion use case
     */
    public OfferingCapacityService(OfferingRepository repository, WaitlistPromotionService promotionService) {
        this.repository = repository; this.promotionService = promotionService;
    }
    /**
     * Sets a non-negative capacity; increases trigger FIFO promotion and decreases preserve enrollments.
     *
     * @param offeringId offering whose capacity changes
     * @param capacity requested non-negative capacity
     * @return the updated capacity and offering counts
     */
    public CapacityUpdateResult updateCapacity(String offeringId, int capacity) {
        if (capacity < 0) throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_CAPACITY", "Capacity must not be negative");
        OfferingState state = repository.findById(offeringId).orElseThrow(() ->
                new ApiException(HttpStatus.NOT_FOUND, "OFFERING_NOT_FOUND", "Offering not found: " + offeringId));
        state.lock().lock();
        try {
            int oldCapacity = state.capacity();
            state.capacity(capacity);
            if (capacity > oldCapacity) promotionService.promoteLocked(state);
            return new CapacityUpdateResult(offeringId, state.capacity(), state.enrolledCount(),
                    state.waitlistCount(), "Capacity updated");
        } finally { state.lock().unlock(); }
    }
}
