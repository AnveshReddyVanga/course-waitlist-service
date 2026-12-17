package com.example.waitlist.api;

import com.example.waitlist.application.EnrollmentService;
import com.example.waitlist.application.OfferingCapacityService;
import com.example.waitlist.application.OfferingQueryService;
import com.example.waitlist.application.WaitlistPromotionService;
import com.example.waitlist.application.result.*;
import com.example.waitlist.api.dto.CapacityRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** Exposes offering capacity, summary, waitlist, and promotion operations over HTTP. */
@RestController
@RequestMapping("/api/offerings/{offeringId}")
@Validated
@Tag(name = "Offerings", description = "Offering capacity, summary, and waitlist operations")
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
    @Operation(
            summary = "Update offering capacity",
            description = "Changes seat capacity. An increase triggers waitlist promotion.")
    public CapacityUpdateResult updateCapacity(
            @PathVariable @NotBlank(message = "offeringId must not be blank") String offeringId,
            @Valid @RequestBody CapacityRequest request) {
        return capacityService.updateCapacity(offeringId, request.capacity());
    }

    /**
     * Retries strict-FIFO promotion for the requested offering.
     *
     * @param offeringId offering whose waitlist is processed
     * @return promotion outcome
     */
    @PostMapping("/waitlist/promote")
    @Operation(summary = "Retry waitlist promotion")
    public PromotionResult promote(
            @PathVariable @NotBlank(message = "offeringId must not be blank") String offeringId) {
        return promotionService.promote(offeringId);
    }

    /**
     * Returns the current capacity and enrollment summary.
     *
     * @param offeringId offering to summarize
     * @return offering counts and available seats
     */
    @GetMapping
    @Operation(summary = "Get offering summary")
    public OfferingSummary summary(
            @PathVariable @NotBlank(message = "offeringId must not be blank") String offeringId) {
        return queryService.summary(offeringId);
    }

    /**
     * Returns waitlisted learners in queue order with one-based positions.
     *
     * @param offeringId offering whose queue is queried
     * @return waitlist positions in FIFO order
     */
    @GetMapping("/waitlist")
    @Operation(summary = "Get waitlist in FIFO order")
    public List<WaitlistPosition> waitlist(
            @PathVariable @NotBlank(message = "offeringId must not be blank") String offeringId) {
        return queryService.waitlist(offeringId);
    }
}
