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
}
