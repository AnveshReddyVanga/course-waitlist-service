package com.example.waitlist.api;

import com.example.waitlist.application.EnrollmentService;
import com.example.waitlist.application.OfferingCapacityService;
import com.example.waitlist.application.OfferingQueryService;
import com.example.waitlist.application.WaitlistPromotionService;
import com.example.waitlist.application.result.*;
import com.example.waitlist.api.dto.CapacityRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** Exposes offering capacity, summary, waitlist, and promotion operations over HTTP. */
@RestController
@RequestMapping("/api/offerings/{offeringId}")
public class OfferingController {
    private final OfferingCapacityService capacityService;
    private final OfferingQueryService queryService;
    private final WaitlistPromotionService promotionService;

    /**
     * Creates the controller with its capacity, query, and promotion use cases.
     *
     * @param capacityService capacity update use case
     * @param queryService offering read use cases
     * @param promotionService waitlist promotion use case
     */
    public OfferingController(OfferingCapacityService capacityService, OfferingQueryService queryService,
                              WaitlistPromotionService promotionService) {
        this.capacityService = capacityService; this.queryService = queryService; this.promotionService = promotionService;
    }

    /**
     * Updates capacity after validating the request body and returns the updated counts.
     *
     * @param offeringId offering whose capacity is updated
     * @param request validated capacity request
     * @return updated capacity and offering counts
     */
    @PatchMapping("/capacity")
    public CapacityUpdateResult updateCapacity(@PathVariable String offeringId, @Valid @RequestBody CapacityRequest request) {
        return capacityService.updateCapacity(offeringId, request.capacity());
    }

    /**
     * Retries strict-FIFO promotion for the requested offering.
     *
     * @param offeringId offering whose waitlist is processed
     * @return promotion outcome
     */
    @PostMapping("/waitlist/promote")
    public PromotionResult promote(@PathVariable String offeringId) { return promotionService.promote(offeringId); }

    /**
     * Returns the current capacity and enrollment summary.
     *
     * @param offeringId offering to summarize
     * @return offering counts and available seats
     */
    @GetMapping
    public OfferingSummary summary(@PathVariable String offeringId) { return queryService.summary(offeringId); }

    /**
     * Returns waitlisted learners in queue order with one-based positions.
     *
     * @param offeringId offering whose queue is queried
     * @return waitlist positions in FIFO order
     */
    @GetMapping("/waitlist")
    public List<WaitlistPosition> waitlist(@PathVariable String offeringId) { return queryService.waitlist(offeringId); }
}
