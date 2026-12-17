# Engineering Approach

## Task decomposition
1. Translate the assessment into requirements, assumptions, and acceptance criteria.
2. Define the domain model, API contracts, data structures, and concurrency boundary.
3. Implement an in-memory offering aggregate and repository abstraction.
4. Implement enrollment and duplicate checks.
5. Implement strict FIFO promotion, retaining an ineligible queue head.
6. Implement drop, dynamic capacity updates, and explicit promotion retry.
7. Expose REST endpoints and consistent error responses.
8. Verify core behavior and concurrency with automated tests.

## Key decisions
- One offering is the aggregate consistency boundary.
- `ArrayDeque` provides FIFO queue operations; a map provides active enrollment lookup.
- A per-offering `ReentrantLock` protects complete state transitions, including promotion.
- Strategy Pattern isolates prerequisite evaluation; Repository Pattern abstracts storage; the application service acts as a Facade-style use-case boundary.
- An enum is used for enrollment status instead of introducing a full State Pattern.
- Strict FIFO retains an ineligible queue head and blocks later waitlisted learners. New arrivals do not bypass an existing queue.
- Capacity reduction never removes current learners; available seats are `max(0, capacity - enrolledCount)`.

## Verification approach
Run the unit suite and clean verification from a JDK 21/Maven environment. Review test results, API behavior, and concurrency invariants before submission. Do not report tests as passing unless the commands have actually completed successfully.

## Known limitations
In-memory data is not durable. A JVM lock cannot coordinate multiple application instances. The demo eligibility source is intentionally simple and should be replaced by an authoritative prerequisite source in a larger system.
