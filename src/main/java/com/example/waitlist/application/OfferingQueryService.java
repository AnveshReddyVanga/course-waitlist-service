package com.example.waitlist.application;

import com.example.waitlist.application.result.OfferingSummary;
import com.example.waitlist.application.result.WaitlistPosition;
import com.example.waitlist.domain.OfferingState;
import com.example.waitlist.exception.ApiException;
import com.example.waitlist.repository.OfferingRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

/** Provides lock-consistent read models for offering summaries and waitlist positions. */
@Service
public class OfferingQueryService {
    private final OfferingRepository repository;

    /**
     * Creates the query service with its offering repository.
     *
     * @param repository source of offering state
     */
    public OfferingQueryService(OfferingRepository repository) { this.repository = repository; }

    /**
     * Returns a consistent snapshot of capacity, counts, and non-negative available seats.
     *
     * @param offeringId offering to summarize
     * @return offering summary
     */
    public OfferingSummary summary(String offeringId) {
        OfferingState state = find(offeringId); state.lock().lock();
        try {
            int enrolled = state.enrolledCount();
            return new OfferingSummary(offeringId, state.capacity(), enrolled, state.waitlistCount(), Math.max(0, state.capacity() - enrolled));
        } finally { state.lock().unlock(); }
    }

    /**
     * Returns an immutable list of waitlisted learners in FIFO order.
     *
     * @param offeringId offering whose queue is queried
     * @return waitlist positions in queue order
     */
    public List<WaitlistPosition> waitlist(String offeringId) {
        OfferingState state = find(offeringId); state.lock().lock();
        try {
            List<WaitlistPosition> result = new ArrayList<>(); int position = 1;
            for (var entry : state.waitlistSnapshot()) result.add(new WaitlistPosition(entry.learnerId(), position++));
            return List.copyOf(result);
        } finally { state.lock().unlock(); }
    }
    private OfferingState find(String id) {
        return repository.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "OFFERING_NOT_FOUND", "Offering not found: " + id));
    }
}
