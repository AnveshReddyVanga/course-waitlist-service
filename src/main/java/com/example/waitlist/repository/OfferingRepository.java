package com.example.waitlist.repository;

import com.example.waitlist.domain.OfferingState;
import java.util.Optional;

/** Provides access to offering aggregate state independently of storage technology. */
public interface OfferingRepository {
    /**
     * Finds the aggregate for the identifier, or returns an empty result when absent.
     *
     * @param offeringId identifier to look up
     * @return matching aggregate, if present
     */
    Optional<OfferingState> findById(String offeringId);

    /**
     * Adds an offering only when its identifier is not already registered.
     *
     * @param state offering state to add
     * @return {@code true} when the offering was added
     */
    boolean addIfAbsent(OfferingState state);
}
