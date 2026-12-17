# Course Waitlist Management — Requirements Specification

**Version:** 1.0  
**Status:** Approved  
**Stack:** Java 21, Spring Boot, Maven  
**Persistence:** In-memory  
**Scope:** Multiple in-memory course offerings and learner records

## 1. Objective

Implement a bounded course-registration service supporting offering creation, learner registration, enrollment, dropping, dynamic capacity changes, and FIFO waitlist promotion. The implementation must validate prerequisites, prevent duplicate registrations, preserve state consistency, and handle concurrent requests safely.

## 2. Scope

### In scope
- Create offerings with unique IDs and non-negative capacities.
- Register learners with explicit prerequisite eligibility.
- Enroll eligible learners in a course offering.
- Add eligible learners to a waitlist when no seat is available.
- Prevent duplicate enrollment and waitlist entries.
- Drop an enrolled learner.
- Promote waitlisted learners according to strict FIFO eligibility policy.
- Increase or decrease offering capacity.
- Retry promotion explicitly after eligibility changes.
- Return clear results for invalid and duplicate operations.
- Provide automated tests and AI-use evidence.

### Out of scope
- Frontend, course catalog, payments, authentication, identity integrations.
- Multi-term registration and persistent learner accounts.
- External database, distributed deployment, and distributed locking.
- Configurable prerequisite or queue-policy engines.

## 3. Terminology

- **Offering:** A course instance with a unique offering ID and capacity.
- **Enrolled learner:** A learner currently holding a seat.
- **Waitlisted learner:** An eligible learner waiting for a seat.
- **Eligible:** A learner who satisfies the offering's prerequisite rule at the time of evaluation.
- **Strict FIFO:** Queue order is preserved; an ineligible learner at the head blocks promotion of everyone behind them.

## 4. Functional requirements

| ID | Requirement |
|---|---|
| FR-01 | Enroll an eligible learner directly when `enrolledCount < capacity`. |
| FR-02 | Add an eligible learner to the waitlist when no seat is available. |
| FR-03 | Prevent duplicate active enrollment or waitlist entries. |
| FR-04 | Reject enrollment when the learner is already enrolled or waitlisted. |
| FR-05 | Reject an ineligible learner; do not add them to the waitlist. |
| FR-06 | Allow an enrolled learner to drop the offering. |
| FR-07 | A successful drop triggers waitlist promotion. |
| FR-08 | Promote the eligible learner at the head of the FIFO queue. |
| FR-09 | If the head learner is ineligible, retain them at the head and stop promotion. |
| FR-10 | Support capacity increases and decreases. |
| FR-11 | Increasing capacity triggers promotion. |
| FR-12 | Decreasing capacity does not remove existing enrollments. |
| FR-13 | Provide an explicit promotion-retry operation for changed eligibility. |
| FR-14 | Reject negative capacity. |
| FR-15 | Return clear results for invalid, duplicate, and not-found operations. |
| FR-16 | Create offerings with unique IDs and non-negative capacities. |
| FR-17 | Register learners with unique IDs and explicitly supplied eligibility. |

## 5. Business rules and assumptions

### 5.1 Enrollment
1. The offering must exist.
2. Learner ID must be valid and nonblank. API validation must use `@NotBlank`; direct domain construction must also reject null or blank IDs.
3. The learner must be registered and satisfy the prerequisite when requesting enrollment.
4. A learner may have only one active registration per offering.
5. If `enrolledCount < capacity`, enroll the learner.
6. Otherwise, add the learner to the waitlist.
7. An enrollment request for a learner already enrolled or waitlisted is a conflict and must not mutate state.

### 5.2 Catalog registration
1. Offering IDs and learner IDs must be unique within their respective registries.
2. Offering creation requires a nonblank ID and a non-negative initial capacity.
3. Learner registration requires a nonblank ID and an explicit eligibility value.

### 5.3 Waitlist and promotion
1. The waitlist is FIFO.
2. Only eligible learners may join the waitlist.
3. Promotion is attempted while a seat is available and the queue is nonempty.
4. Evaluate only the queue head.
5. If the head is eligible, remove them from the queue and enroll them.
6. If the head is ineligible, retain them at the head and stop the promotion run.
7. Do not bypass an ineligible learner.
8. An explicit retry may be invoked after eligibility changes.

### 5.4 Drop
1. Only an enrolled learner can drop.
2. A successful drop releases one seat.
3. Promotion is attempted immediately after the drop.
4. If the queue head is ineligible, the seat remains vacant.
5. Dropping a learner who is not enrolled returns a conflict/not-enrolled result and does not mutate state.

### 5.5 Dynamic capacity
1. Capacity must be zero or greater.
2. Increasing capacity triggers promotion.
3. Decreasing capacity does not remove existing enrollments.
4. If `enrolledCount > capacity`, the offering is over capacity due to the administrative reduction.
5. While over capacity, no new learner can be directly enrolled.
6. New eligible learners may join the waitlist while no seat is available.
7. A seat is available only when `enrolledCount < capacity`.

### 5.6 Eligibility changes
Eligibility is checked when a learner requests enrollment and again when they reach the head for promotion. A learner who becomes ineligible while waiting remains in place and blocks the queue. When eligibility changes, an authorized caller may invoke the promotion-retry operation.

## 6. Non-functional requirements

| ID | Requirement |
|---|---|
| NFR-01 | State-changing operations must be atomic within the process. |
| NFR-02 | Concurrent requests must not overbook capacity. |
| NFR-03 | A learner must not be simultaneously enrolled and waitlisted. |
| NFR-04 | FIFO ordering must be deterministic. |
| NFR-05 | Business logic must be independently testable. |
| NFR-06 | Responses and errors must be understandable. |
| NFR-07 | Implementation should remain proportionate to the bounded scope. |

## 7. Domain invariants

1. No duplicate active registration exists for a learner and offering.
2. A learner cannot be both enrolled and waitlisted.
3. Only eligible learners can be enrolled.
4. Only eligible learners can be newly added to the waitlist.
5. Waitlist order is preserved.
6. An ineligible queue head blocks subsequent promotion and new arrivals do not bypass the existing queue.
7. Capacity is never negative.
8. After a capacity reduction, existing enrollment may exceed capacity; no additional direct enrollment is allowed until `enrolledCount < capacity`.
9. Failed operations do not partially mutate state.

## 8. Acceptance criteria

- AC-01: Eligible learner enrolls when capacity is available.
- AC-02: Eligible learner is waitlisted when the offering is full.
- AC-03: Duplicate enrollment does not create duplicate records.
- AC-04: Ineligible learner is neither enrolled nor waitlisted.
- AC-05: Dropping an enrolled learner releases a seat.
- AC-06: The first eligible queue-head learner is promoted.
- AC-07: An ineligible queue head remains waiting and blocks later learners.
- AC-08: Increasing capacity triggers promotion.
- AC-09: Decreasing capacity preserves existing enrollments.
- AC-10: Negative capacity is rejected without mutation.
- AC-11: Explicit retry promotes the queue head if they have become eligible.
- AC-12: Concurrent enrollment cannot overbook available seats.
- AC-13: Invalid or repeated drops do not corrupt state.
- AC-14: A valid offering can be created and duplicate offering IDs are rejected.
- AC-15: A learner can be registered with explicit eligibility; duplicate IDs and invalid requests are rejected.
- AC-16: A registered eligible learner can enroll in a newly created offering.

## 9. Definition of done

- All in-scope requirements are implemented.
- Domain invariants are maintained.
- Focused automated tests pass.
- Concurrency behavior is tested.
- Design decisions, assumptions, and limitations are documented.
- AI prompts, contributions, review decisions, and verification evidence are recorded.
- Setup and test commands are documented.
