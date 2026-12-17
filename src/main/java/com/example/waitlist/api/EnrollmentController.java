package com.example.waitlist.api;

import com.example.waitlist.application.EnrollmentService;
import com.example.waitlist.application.result.DropResult;
import com.example.waitlist.application.result.EnrollmentResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/** Exposes enrollment and drop operations over HTTP. */
@RestController
@RequestMapping("/api/offerings/{offeringId}/enrollments")
@Validated
@Tag(name = "Enrollments", description = "Enrollment and drop operations")
public class EnrollmentController {
    private final EnrollmentService service;

    /**
     * Creates the controller with its enrollment use-case service.
     *
     * @param service service that performs enrollment and drop operations
     */
    public EnrollmentController(EnrollmentService service) { this.service = service; }

    /**
     * Enrolls or waitlists a learner, returning 201 or 202 according to the outcome.
     *
     * @param offeringId offering to enroll in
     * @param learnerId learner requesting enrollment
     * @return enrollment result with the corresponding success status
     */
    @PostMapping("/{learnerId}")
    @Operation(
            summary = "Enroll or waitlist a learner",
            description = "Enrolls an eligible learner when a seat is available, otherwise adds the learner to the FIFO waitlist.")
    public ResponseEntity<EnrollmentResult> enroll(
            @PathVariable @NotBlank(message = "offeringId must not be blank") String offeringId,
            @PathVariable @NotBlank(message = "learnerId must not be blank") String learnerId) {
        EnrollmentResult result = service.enroll(offeringId, learnerId);
        return ResponseEntity.status(result.status() == com.example.waitlist.domain.EnrollmentStatus.ENROLLED
                ? HttpStatus.CREATED : HttpStatus.ACCEPTED).body(result);
    }

    /**
     * Drops an active enrollment and returns the resulting promotion information.
     *
     * @param offeringId offering to leave
     * @param learnerId learner dropping the enrollment
     * @return drop result and optional first promotion
     */
    @DeleteMapping("/{learnerId}")
    @Operation(
            summary = "Drop an active enrollment",
            description = "Removes an active enrollment and attempts strict-FIFO promotion.")
    public DropResult drop(
            @PathVariable @NotBlank(message = "offeringId must not be blank") String offeringId,
            @PathVariable @NotBlank(message = "learnerId must not be blank") String learnerId) {
        return service.drop(offeringId, learnerId);
    }
}
