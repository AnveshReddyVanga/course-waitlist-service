# Course Waitlist Management — API Contract

**Version:** 1.0  
**Base path:** `/api/offerings`

## 1. Conventions

- Content type: `application/json`.
- IDs are nonblank strings.
- Capacity is an integer greater than or equal to zero.
- All endpoints operate on the single configured offering, while retaining an offering ID in the route for a clear resource boundary.
- Responses use stable status and message fields.

## 2. Enroll a learner

`POST /api/offerings/{offeringId}/enrollments/{learnerId}`

### Success — enrolled
HTTP `201 Created`

```json
{
  "offeringId": "CS101",
  "learnerId": "L001",
  "status": "ENROLLED",
  "message": "Enrollment successful"
}
```

### Success — waitlisted
HTTP `202 Accepted`

```json
{
  "offeringId": "CS101",
  "learnerId": "L002",
  "status": "WAITLISTED",
  "message": "Course is full; learner added to waitlist"
}
```

### Errors
- `400 Bad Request`: blank or malformed identifier.
- `404 Not Found`: offering does not exist.
- `409 Conflict`: learner is already enrolled or waitlisted.
- `422 Unprocessable Entity`: prerequisite not satisfied.

## 3. Drop an enrollment

`DELETE /api/offerings/{offeringId}/enrollments/{learnerId}`

HTTP `200 OK`

```json
{
  "offeringId": "CS101",
  "learnerId": "L001",
  "status": "DROPPED",
  "message": "Enrollment dropped"
}
```

The operation attempts promotion before releasing the offering lock.

Errors:
- `400 Bad Request`: malformed identifier.
- `404 Not Found`: offering does not exist.
- `409 Conflict`: learner is not currently enrolled.

The response may include a `promotedLearnerId` when promotion occurs; otherwise omit it or return null consistently.

## 4. Update capacity

`PATCH /api/offerings/{offeringId}/capacity`

Request:

```json
{
  "capacity": 10
}
```

The request body is represented by `com.example.waitlist.api.dto.CapacityRequest`.
Negative values are rejected by Jakarta Bean Validation at the API boundary before the
capacity use case is invoked.

HTTP `200 OK`

```json
{
  "offeringId": "CS101",
  "capacity": 10,
  "enrolledCount": 5,
  "waitlistCount": 3,
  "message": "Capacity updated"
}
```

Rules:
- Negative capacity returns `400 Bad Request`.
- Unknown offering returns `404 Not Found`.
- Increasing capacity triggers promotion.
- Decreasing capacity does not remove existing enrollments.

## 5. Retry waitlist promotion

`POST /api/offerings/{offeringId}/waitlist/promote`

No request body required.

HTTP `200 OK`

```json
{
  "offeringId": "CS101",
  "promotedLearnerIds": ["L002"],
  "blockedByIneligibleLearner": false,
  "message": "Promotion attempt completed"
}
```

If the queue head is ineligible:

```json
{
  "offeringId": "CS101",
  "promotedLearnerIds": [],
  "blockedByIneligibleLearner": true,
  "message": "Promotion stopped because the waitlist head is ineligible"
}
```

This endpoint exists to retry promotion after eligibility changes. It must apply the same strict FIFO policy.

## 6. Get offering summary

`GET /api/offerings/{offeringId}`

HTTP `200 OK`

```json
{
  "offeringId": "CS101",
  "capacity": 10,
  "enrolledCount": 5,
  "waitlistCount": 3,
  "availableSeats": 5
}
```

`availableSeats` must be calculated as `max(0, capacity - enrolledCount)`; if enrollment exceeds capacity after a reduction, return zero.

## 7. Get waitlist

`GET /api/offerings/{offeringId}/waitlist`

HTTP `200 OK`

```json
{
  "offeringId": "CS101",
  "waitlist": [
    {
      "learnerId": "L002",
      "position": 1
    },
    {
      "learnerId": "L003",
      "position": 2
    }
  ]
}
```

The response order must match the actual FIFO queue order. Do not expose mutable internal collection objects.

## 8. Error response

Use one consistent shape:

```json
{
  "code": "LEARNER_NOT_ENROLLED",
  "message": "Learner is not currently enrolled in this offering"
}
```

Suggested codes:
- `INVALID_REQUEST`
- `OFFERING_NOT_FOUND`
- `DUPLICATE_REGISTRATION`
- `PREREQUISITE_NOT_MET`
- `LEARNER_NOT_ENROLLED`
- `INVALID_CAPACITY`

## 9. API design notes

- Do not return stack traces or internal implementation details.
- Validate path and body inputs at the API boundary.
- Keep business validation in the application/domain layer.
- Use DTOs rather than exposing domain objects directly.
- The assessment does not require authentication or authorization.
