package com.example.waitlist.api;

import com.example.waitlist.application.CatalogService;
import com.example.waitlist.application.result.OfferingSummary;
import com.example.waitlist.api.dto.CreateOfferingRequest;
import com.example.waitlist.api.dto.LearnerRegistrationResult;
import com.example.waitlist.api.dto.RegisterLearnerRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Provides endpoints for creating offerings and registering learners. */
@RestController
@RequestMapping("/api")
@Validated
@Tag(name = "Catalog", description = "Create offerings and register learners")
public class CatalogController {
    private final CatalogService catalog;

    public CatalogController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @PostMapping("/offerings")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create an offering", description = "Creates an offering with a unique ID and initial capacity.")
    public OfferingSummary createOffering(@Valid @RequestBody CreateOfferingRequest request) {
        return catalog.createOffering(request.offeringId(), request.capacity());
    }

    @PostMapping("/learners")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a learner", description = "Registers a learner and explicitly sets prerequisite eligibility.")
    public LearnerRegistrationResult registerLearner(@Valid @RequestBody RegisterLearnerRequest request) {
        catalog.registerLearner(request.learnerId(), request.eligible());
        return new LearnerRegistrationResult(request.learnerId(), request.eligible());
    }
}
