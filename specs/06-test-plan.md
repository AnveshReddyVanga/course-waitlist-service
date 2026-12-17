# Course Waitlist Management — Test Plan

**Version:** 1.0  
**Framework:** JUnit 5; Spring Boot Test where API tests are needed

## 1. Test objectives

Verify the functional requirements, strict FIFO policy, dynamic capacity behavior, domain invariants, error handling, and single-process concurrency safety.

## 2. Unit test scenarios

| ID | Scenario | Expected result |
|---|---|---|
| T-01 | Eligible learner enrolls with available seat | Enrolled |
| T-02 | Eligible learner requests enrollment when full | Waitlisted |
| T-03 | Same learner submits enrollment twice | Conflict; no duplicate |
| T-04 | Learner already waitlisted submits enrollment again | Conflict; one queue entry |
| T-05 | Ineligible learner requests enrollment | Rejected; no state mutation |
| T-06 | Enrolled learner drops | Enrollment removed; promotion attempted |
| T-07 | Non-enrolled learner drops | Clear failure; no mutation |
| T-08 | Same learner drops twice | Second request fails; no mutation |
| T-09 | Queue head eligible after a seat opens | Head promoted |
| T-10 | Queue head ineligible after a seat opens | Head retained; no later learner promoted |
| T-11 | Capacity increases | Promotion attempted |
| T-12 | Capacity decreases below enrolled count | Existing enrollment preserved |
| T-13 | Capacity is negative | Rejected; capacity unchanged |
| T-14 | Capacity is zero | No direct enrollment; eligible learner may waitlist |
| T-15 | Eligibility changes from false to true | Explicit retry promotes head if a seat is available |
| T-16 | Eligibility changes but head remains ineligible | Retry retains head and blocks queue |
| T-17 | Waitlist order after multiple requests | FIFO order preserved |
| T-18 | Duplicate learner exists in neither state after drop | Learner can submit a new enrollment request, subject to current eligibility/capacity |

## 3. Promotion-specific test

Initial state:
- Capacity: 2
- Enrolled: L1, L2
- Waitlist: L3 (ineligible), L4 (eligible)

Action: L1 drops.

Expected:
- L1 is no longer enrolled.
- L3 remains at queue position 1.
- L4 remains at queue position 2.
- No learner is promoted.
- One seat is available.

Then make L3 eligible and call explicit promotion retry.

Expected:
- L3 is promoted.
- L4 remains waitlisted.
- Enrollment count returns to 2.

## 4. Dynamic capacity tests

### Increase
Initial state: capacity 2, enrolled 2, waitlist L3 eligible. Increase capacity to 3.

Expected: L3 is promoted and enrolled count becomes 3.

### Decrease
Initial state: capacity 4, enrolled 4. Reduce capacity to 2.

Expected:
- All four existing enrollments remain.
- Available seats is reported as zero.
- A new eligible learner is waitlisted, not directly enrolled.
- After two learners drop, the offering can return to a non-over-capacity state; promotion remains subject to strict FIFO eligibility.

## 5. Concurrency tests

### Concurrent enrollment
- Configure capacity to N.
- Submit more than N concurrent eligible enrollment requests.
- Wait for all requests to finish.
- Assert active enrollment count is exactly N.
- Assert remaining eligible learners are waitlisted.
- Assert no learner appears in both collections.
- Assert no duplicate learner registrations.

### Concurrent drop and promotion
- Create enrolled learners and multiple waitlisted learners.
- Execute concurrent drop requests for distinct enrolled learners.
- Assert each learner is promoted at most once.
- Assert no duplicate active registration and FIFO order is preserved for promotions.

Use a bounded executor, synchronization barrier/latch, and timeouts so tests do not hang. Avoid relying on thread scheduling order for assertions beyond the serialized FIFO result.

## 6. API tests

Verify:
- Correct HTTP status and response body for enrollment.
- Correct HTTP status for drop.
- Capacity validation and update response.
- Waitlist ordering in GET response.
- Offering not found behavior.
- Consistent error JSON from the exception handler.

## 7. Invariant assertions

After each state-changing test, assert:
1. No duplicate learner IDs in active enrollment.
2. No duplicate learner IDs in waitlist.
3. No learner is in both.
4. Every enrolled learner is eligible at the point they were enrolled.
5. Waitlist order is unchanged except for defined append, successful head promotion, or explicitly supported removal operations.
6. Capacity is non-negative.
7. If enrollment count exceeds capacity, it is only because capacity was reduced; no additional direct enrollment occurred.

## 8. Test execution evidence

Record the actual commands and results in the final README/submission. Suggested commands:

```bash
./mvnw test
./mvnw clean verify
```

Do not record passing status until the commands have actually been executed. Include relevant test names and results in the final assessment evidence.
