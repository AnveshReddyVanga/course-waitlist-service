package com.example.waitlist.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Validated request for registering a learner and their prerequisite eligibility. */
@Schema(description = "Learner registration and prerequisite eligibility")
public record RegisterLearnerRequest(
        @Schema(description = "Unique learner identifier", example = "L021")
        @NotBlank(message = "learnerId must not be blank")
        String learnerId,
        @Schema(description = "Whether the learner currently satisfies the prerequisite", example = "true")
        @NotNull(message = "eligible is required")
        Boolean eligible
) { }
