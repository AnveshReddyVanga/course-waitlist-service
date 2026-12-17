# Course Waitlist Management — Implementation Plan

**Version:** 1.0  
**Approach:** Specification-driven, incremental implementation

## 1. Working method

For each task:
1. Read the relevant approved specification.
2. Make one bounded implementation change.
3. Review generated or AI-suggested code.
4. Run focused tests.
5. Run the full test suite.
6. Record decisions and verification in `ai-usage.md`.
7. Update the specification only through an explicit, documented decision.

Do not generate the entire application in one AI prompt.

## 2. Implementation sequence

| Step | Work item | Expected output |
|---|---|---|
| 1 | Create Java 21 Spring Boot Maven project | Buildable skeleton |
| 2 | Add domain models and enums | Offering, enrollment, waitlist models |
| 3 | Define repository, eligibility, and learner-registry interfaces | Abstractions |
| 4 | Implement in-memory offering repository and learner eligibility registry | Multiple offerings and registered learners |
| 5 | Implement offering creation and learner registration use cases | Unique catalog records |
| 6 | Implement enrollment use case | Enroll or waitlist behavior |
| 7 | Implement strict FIFO promotion | Queue-head policy |
| 8 | Implement drop use case | Drop and promotion |
| 9 | Implement dynamic capacity update | Increase/decrease behavior |
| 10 | Add explicit promotion retry | Eligibility-change handling |
| 11 | Add REST controllers and validated DTOs | API contract |
| 12 | Add exception mapping and validation | Consistent errors |
| 13 | Add unit and API tests | Acceptance evidence |
| 14 | Add concurrency test | No overbooking evidence |
| 15 | Review, document, and package | Submission-ready project |

## 3. Suggested class/interface contracts

Illustrative signatures; refine only when implementation details require it.

```java
public interface EligibilityStrategy {
    boolean isEligible(String learnerId);
}

public interface OfferingRepository {
    Optional<OfferingState> findById(String offeringId);
    boolean addIfAbsent(OfferingState state);
}

public interface LearnerRegistry {
    boolean register(String learnerId, boolean eligible);
}

public interface EnrollmentService {
    EnrollmentResult enroll(String offeringId, String learnerId);
    DropResult drop(String offeringId, String learnerId);
}

public interface WaitlistPromotionService {
    PromotionResult promote(String offeringId);
}

public interface OfferingCapacityService {
    CapacityUpdateResult updateCapacity(String offeringId, int capacity);
}
```

Repository access to mutable state must remain controlled. Do not expose internal maps, deques, or lock objects to controllers.

## 4. Key implementation decisions

- Use constructor injection.
- Use DTOs for API requests and responses.
- Create offerings and register learners through catalog APIs; reject duplicate IDs.
- Require eligibility explicitly when registering learners.
- Use an enum for registration status.
- Use `ArrayDeque` for FIFO queue operations.
- Use a per-offering `ReentrantLock`.
- Hold the lock for the complete state transition, including promotion.
- Retain an ineligible queue head and stop promotion.
- Trigger promotion after successful drop and capacity increase.
- Provide explicit promotion retry after eligibility changes.
- Preserve existing enrollments after capacity reduction.
- Avoid database, messaging, frontend, and distributed-lock infrastructure.

## 5. Verification gates

### Gate A — Domain
- Domain state cannot be mutated outside controlled operations.
- Enrollment and waitlist uniqueness rules hold.

### Gate B — Use cases
- Enrollment, drop, capacity update, and promotion meet the requirements.

### Gate C — API
- Endpoints match `03-api-contract.md`.
- Offering creation and learner registration validate required fields and reject duplicate IDs.
- Invalid input and domain errors map consistently.

### Gate D — Concurrency
- Simultaneous enrollments cannot overbook.
- Concurrent drop/promotion operations cannot promote the same learner twice.

### Gate E — Submission
- Full test suite passes from a clean checkout.
- README setup and test commands work.
- AI-use record is accurate and includes verification evidence.

## 6. AI-assisted engineering protocol

For every AI-assisted task, record:
- Task and specification section.
- Exact prompt or a faithful prompt excerpt.
- Relevant AI output summary.
- Accepted, edited, or rejected suggestions.
- Human review performed.
- Tests or other evidence used to verify the result.
- Files affected.

Never claim a test passed unless it was actually run. Never claim AI output was independently verified without recording the verification.

## 7. Suggested time allocation

The assessment suggests 7–8 hours. Prioritize correct state transitions and focused tests over extra infrastructure:
- Requirements/design review: 45 minutes.
- Domain and repository: 60 minutes.
- Core workflows: 120 minutes.
- API and validation: 45 minutes.
- Automated tests and concurrency: 120 minutes.
- Documentation and final review: 60 minutes.

Adjust based on actual implementation and test results.

## 8. Source control contents

The repository should include application source, tests, Maven configuration, README,
and specifications. Exclude generated Maven output and IDE-specific workspace files
from version control.

## 9. Branch workflow

- Keep `main` as the primary, stable branch; do not push feature work directly to it.
- Use `develop` as the integration branch for completed and reviewed feature work.
- Create each task branch from the latest `develop` using `feature/<short-description>`.
- Push the feature branch and merge it into `develop` through a pull request after checks pass.
- Promote tested `develop` changes into `main` through a pull request when ready.
- Do not rewrite published branch history to correct an earlier direct push.

## 10. Assessment role terminology

Use “engineer” to refer to the person implementing and reviewing this project in
assessment-facing documentation. Use “learner” for people enrolling in the course
offering; avoid ambiguous role labels.
