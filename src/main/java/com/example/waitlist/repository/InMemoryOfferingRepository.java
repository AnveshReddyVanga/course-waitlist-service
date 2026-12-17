package com.example.waitlist.repository;

import com.example.waitlist.domain.OfferingState;
import org.springframework.stereotype.Repository;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Stores offering aggregates in process memory for the assessment implementation. */
@Repository
public class InMemoryOfferingRepository implements OfferingRepository {
    private final Map<String, OfferingState> offerings = new ConcurrentHashMap<>();

    /** Initializes the demo offering CS101 with capacity two. */
    public InMemoryOfferingRepository() {
        offerings.put("CS101", new OfferingState("CS101", 2));
    }

    /**
     * Returns the aggregate registered under the supplied offering ID, if present.
     *
     * @param offeringId identifier to look up
     * @return matching aggregate, if present
     */
    @Override public Optional<OfferingState> findById(String offeringId) {
        return Optional.ofNullable(offerings.get(offeringId));
    }

    /**
     * Registers or replaces an aggregate for tests and controlled bootstrap.
     *
     * @param state offering aggregate to store
     */
    public void add(OfferingState state) { offerings.put(state.offeringId(), state); }

    /** Adds an offering without replacing an existing entry with the same ID. */
    @Override public boolean addIfAbsent(OfferingState state) {
        return offerings.putIfAbsent(state.offeringId(), state) == null;
    }
}
