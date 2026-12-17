# Course Waitlist Management — Data Model and State

**Version:** 1.0  
**Storage:** In-memory, multiple offerings and learner eligibility records

## 1. Logical entities

### CourseOffering
| Field | Type | Constraint |
|---|---|---|
| offeringId | String | `@NotBlank`; constructor rejects null or blank |
| capacity | int | `@Min(0)`; constructor/mutator rejects negative values |

### Enrollment
| Field | Type | Constraint |
|---|---|---|
| offeringId | String | `@NotBlank`; constructor rejects null or blank |
| learnerId | String | `@NotBlank`; constructor rejects null or blank |
| status | EnrollmentStatus | `@NotNull`; constructor rejects null |
| createdAt | Instant (optional) | Informational |

### WaitlistEntry
| Field | Type | Constraint |
|---|---|---|
| offeringId | String | `@NotBlank`; constructor rejects null or blank |
| learnerId | String | `@NotBlank`; constructor rejects null or blank |
| sequence | long | `@Positive`; monotonically increasing within the offering |
| createdAt | Instant (optional) | Informational |

### EnrollmentStatus
- `ENROLLED`
- `WAITLISTED`
- `DROPPED`

### Learner eligibility
Learner IDs are registered in the in-memory eligibility registry as a mapping from unique learner ID to an explicit eligibility boolean. The registry seeds demo learners `L001` through `L020` as eligible. New learner registrations must supply eligibility; unknown learner IDs are ineligible.

## 2. Aggregate state

Each offering has an independent `OfferingState` consistency boundary:

```java
final class OfferingState {
    private final CourseOffering offering;
    private final Map<String, Enrollment> enrollments;
    private final Deque<WaitlistEntry> waitlist;
    private final ReentrantLock lock;
    private long nextWaitlistSequence;
}
```

This is illustrative; implementation visibility and constructors should preserve encapsulation.

## 3. Key constraints

1. At most one active registration per `(offeringId, learnerId)`.
2. A learner cannot be both enrolled and waitlisted.
3. Waitlist sequence is unique and increasing within the offering.
4. Queue order is sequence order.
5. Capacity is non-negative.
6. Enrollment count may temporarily exceed the newly reduced capacity because existing enrollments are preserved.
7. A learner at the waitlist head is not removed unless successfully promoted or explicitly removed through a separately defined operation. This assessment does not require a waitlist-cancel endpoint.

## 4. In-memory representation

Recommended:
- `Map<String, Enrollment>` keyed by learner ID for active enrollments.
- `Deque<WaitlistEntry>` for waitlist FIFO.
- `Map<String, Boolean>` or an eligibility strategy backed by a small in-memory prerequisite dataset for the prototype.
- `ReentrantLock` inside the offering state.
- `long` sequence counter incremented under the same lock.

If dropped history is retained, store it separately or replace the active record while ensuring duplicate checks use only active statuses.

## 5. State transitions

```text
No registration
   | eligible + seat
   v
 ENROLLED -------- drop --------> DROPPED / no active registration
   |
   | no seat, eligible
   v
 WAITLISTED
   |
   | head becomes eligible and seat available
   v
 ENROLLED
```

An ineligible waitlisted learner remains `WAITLISTED`; they are not transitioned or removed during a blocked promotion attempt.

## 6. Capacity calculations

`availableSeats = max(0, capacity - enrolledCount)`

`isAtOrOverCapacity = enrolledCount >= capacity`

For capacity zero, no direct enrollment is possible. Eligible learners may be waitlisted.

## 7. Eligibility model

The assessment uses a simple `EligibilityStrategy` interface. The concrete implementation may consult an in-memory map of learner prerequisite completion. Eligibility is evaluated:
- On the initial enrollment request.
- Again when the learner reaches the waitlist head during promotion.

Eligibility changes are outside the enrollment record itself. An explicit promotion retry allows the system to re-evaluate the queue head.

## 8. Consistency boundary

All writes to the offering, enrollment map, waitlist deque, and sequence counter must occur while holding the offering's lock. Read operations should return snapshots under the lock to avoid exposing concurrently changing state.
