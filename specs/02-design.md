# Course Waitlist Management — Architecture and Design

**Version:** 1.0  
**Status:** Approved design baseline

## 1. Architectural style

Use a small layered Spring Boot application:

1. **API layer:** REST controllers, request validation, response mapping.
2. **Application layer:** catalog creation, learner registration, enrollment, drop, capacity update, and promotion use cases.
3. **Domain layer:** offering state, enrollment, waitlist entry, and business rules.
4. **Infrastructure layer:** in-memory repository and eligibility implementation.

Controllers must not contain business rules. Business services must depend on interfaces rather than concrete storage implementations.

## 2. Proposed package structure

```text
com.example.waitlist
├── api
│   ├── CatalogController
│   ├── EnrollmentController
│   ├── OfferingController
│   ├── dto
│   │   ├── CapacityRequest
│   │   ├── CreateOfferingRequest
│   │   └── RegisterLearnerRequest
│   └── advice
│       └── GlobalExceptionHandler
├── application
│   ├── CatalogService
│   ├── EnrollmentService
│   ├── WaitlistPromotionService
│   └── OfferingCapacityService
├── domain
│   ├── CourseOffering
│   ├── OfferingState
│   ├── Enrollment
│   ├── WaitlistEntry
│   ├── EnrollmentStatus
│   └── exception
├── eligibility
│   ├── EligibilityStrategy
│   ├── LearnerRegistry
│   └── InMemoryEligibilityStrategy
└── infrastructure
    └── InMemoryOfferingRepository
```

## 3. Component responsibilities

| Component | Responsibility |
|---|---|
| CatalogController | Accept offering creation and learner registration requests with validated DTOs. |
| CatalogService | Create unique offerings and register learners with explicit eligibility. |
| EnrollmentController | Accept enrollment and drop requests; delegate to application services. |
| OfferingController | Read offering state, update capacity, and request promotion retry. |
| EnrollmentService | Validate request and coordinate enrollment/drop use cases. |
| WaitlistPromotionService | Apply strict FIFO promotion policy. |
| OfferingCapacityService | Validate and update capacity; trigger promotion after increase. |
| EligibilityStrategy | Abstract prerequisite eligibility evaluation. |
| LearnerRegistry | Register unique learner IDs and their eligibility. |
| InMemoryOfferingRepository | Own and retrieve in-memory offering state. |
| GlobalExceptionHandler | Convert application exceptions to consistent HTTP responses. |

## 4. Design patterns and principles

### Repository Pattern
The application layer uses a repository interface to access offering state. The in-memory adapter implements that interface. This isolates business logic from storage details.

### Strategy Pattern
`EligibilityStrategy` encapsulates prerequisite evaluation. The assessment uses one concrete prerequisite strategy; the interface keeps the policy replaceable without adding a configurable policy engine.

### Facade-style application service
`EnrollmentService` provides a simple use-case boundary and coordinates eligibility, repository state, and promotion. This is a Facade-style application service, not a requirement to add a separate class named `Facade`.

### Patterns intentionally not introduced
- **State Pattern:** An enum and explicit transition rules are sufficient for the small lifecycle.
- **Singleton Pattern:** Spring's default singleton bean scope may be used; it is a bean lifecycle scope, not a thread-safety mechanism.
- **Observer/Event Bus:** Not needed for one synchronous offering workflow.

### Principles
- SRP: controllers, services, eligibility, and persistence have distinct responsibilities.
- DIP: application services depend on repository and eligibility abstractions.
- Encapsulation: state mutations occur through controlled operations.
- Composition: services collaborate through injected dependencies.

## 5. Domain model

### CourseOffering
- `offeringId`
- `capacity`

### Enrollment
- `learnerId`
- `offeringId`
- `status`
- Optional creation/update timestamps

### WaitlistEntry
- `learnerId`
- `offeringId`
- `sequence`
- Optional `createdAt`

### EnrollmentStatus
- `ENROLLED`
- `WAITLISTED`
- `DROPPED`

The implementation may store only active enrollments and waitlist entries, but if it retains dropped records, duplicate checks must distinguish active from dropped status.

## 6. Offering state and data structures

One `OfferingState` owns all mutable state for the offering:

- Offering and capacity.
- Active enrollment map keyed by learner ID.
- FIFO waitlist deque.
- A per-offering lock.
- A monotonically increasing waitlist sequence.

Suggested structures:
- `HashMap<String, Enrollment>` for active enrollment lookup.
- `ArrayDeque<WaitlistEntry>` for FIFO queue operations.
- `ReentrantLock` for state transition synchronization.

The repository owns the aggregate. Avoid returning mutable internal collections to callers; expose snapshots or read-only views.

## 7. Concurrency and atomicity

Use one `ReentrantLock` per offering. Acquire it before reading or mutating capacity, enrollment, or waitlist state. Hold it through the complete use case, including promotion, and release it in `finally`.

Protected operations:
- Enrollment request.
- Drop and resulting promotion.
- Capacity update and resulting promotion.
- Explicit promotion retry.

Do not rely on `ConcurrentHashMap` or concurrent collections alone: they do not make a multi-step business operation atomic.

The eligibility lookup must have a documented consistency assumption. For the assessment, use a fast in-memory eligibility source and evaluate it while holding the offering lock. Do not call slow external services while holding the lock.

## 8. Promotion algorithm

```text
while enrolledCount < capacity and waitlist is not empty:
    learnerAtHead = waitlist.peekFirst()
    if learnerAtHead is ineligible:
        stop; retain learnerAtHead at queue head
    remove learnerAtHead from waitlist
    create active enrollment for learnerAtHead
```

A learner is removed only after eligibility succeeds. This prevents loss of the queue-head entry when promotion is blocked. New eligible enrollment requests append to the tail whenever a waitlist already exists, even if a seat is vacant because the head is blocking promotion; this preserves strict FIFO and prevents bypass.

## 9. Capacity algorithm

- Validate requested capacity is non-negative.
- Update capacity under the offering lock.
- If capacity increases, invoke promotion under the same lock.
- If capacity decreases, preserve all existing enrollments.
- If enrollment count is greater than or equal to capacity, no direct seat is available.
- Do not automatically drop learners when capacity is reduced.

## 10. Error handling

Use domain/application exceptions for not found, duplicate registration, not enrolled, invalid capacity, and invalid input. Map them consistently in the API layer.

## 11. Validation

- Validate controller path variables with Jakarta Bean Validation annotations:
  - `offeringId`: `@NotBlank`
  - `learnerId`: `@NotBlank`
- Validate capacity request bodies with `@NotNull` and `@Min(0)`.
- Apply the same constraints to model fields or record components with `@NotBlank`, `@NotNull`, `@Min`, and `@Positive` where appropriate.
- Bean Validation annotations describe and validate API/model data, but they do not execute automatically during direct Java construction. Constructors and mutators must therefore retain explicit defensive checks for domain invariants.
- Map validation failures to HTTP `400 Bad Request` with `INVALID_REQUEST`.

## 12. Tradeoffs and limitations

- State is lost on process restart.
- A JVM lock does not coordinate multiple application instances.
- There is no database transaction or durable recovery.
- Strict FIFO can leave seats unused when the head learner is ineligible.
- A real distributed implementation would require persistence-level transaction/locking or another coordination mechanism.

## 13. Verification

Test service behavior independently and test REST mappings separately. Include a concurrency test that submits more enrollment requests than available seats and verifies that active enrollment never exceeds capacity.

## 14. Environment profiles

The default `application.yml` contains shared application settings. The optional `dev`
profile increases logging for `com.example.waitlist` during local development. Do not
activate it by default; enable it explicitly with `SPRING_PROFILES_ACTIVE=dev` or the
equivalent Spring Boot run argument.

## 15. Source documentation

Add concise Javadocs to production classes and public methods to describe their
responsibilities, contracts, return values, and meaningful side effects. Document
non-obvious invariants such as lock ownership and strict FIFO behavior. Do not repeat
obvious implementation details or add comments to trivial private helpers and accessors.
