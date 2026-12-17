# Course Waitlist Management

A bounded Java 21 / Spring Boot REST service implementing enrollment, dropping, dynamic capacity, and strict FIFO waitlist promotion. It uses an in-memory repository and a per-offering `ReentrantLock`.

## Clone
```bash
git clone https://github.com/AnveshReddyVanga/course-waitlist-service.git
cd course-waitlist-service
```

## Prerequisites
- JDK 21
- Maven 3.9+

## Run
```bash
mvn clean test
mvn spring-boot:run
```
The API listens on `http://localhost:8080`. The demo offering is `CS101`, initially with capacity 2. Demo learners `L001` through `L020` satisfy the prerequisite; unknown learner IDs are ineligible.

To enable development-level application logging, activate the optional `dev` profile:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

The profile is not active by default. It sets `com.example.waitlist` logging to `DEBUG`; shared settings remain in `application.yml`.

## API examples
```bash
# Enroll (201 if enrolled, 202 if waitlisted)
curl -i -X POST http://localhost:8080/api/offerings/CS101/enrollments/L001
curl -i -X POST http://localhost:8080/api/offerings/CS101/enrollments/L002
curl -i -X POST http://localhost:8080/api/offerings/CS101/enrollments/L003

# Inspect offering and FIFO waitlist
curl http://localhost:8080/api/offerings/CS101
curl http://localhost:8080/api/offerings/CS101/waitlist

# Drop; this attempts promotion
curl -i -X DELETE http://localhost:8080/api/offerings/CS101/enrollments/L001

# Increase/decrease capacity; increase triggers promotion
curl -X PATCH -H 'Content-Type: application/json' \
  -d '{"capacity":4}' http://localhost:8080/api/offerings/CS101/capacity

# Explicitly retry promotion after eligibility has changed
curl -X POST http://localhost:8080/api/offerings/CS101/waitlist/promote
```

## Important behavior
- Strict FIFO is intentional. If the queue head is ineligible at promotion time, they remain at the head and later learners are not bypassed.
- A new eligible request does not bypass an existing waitlist, even if a seat is vacant because the head is ineligible.
- Capacity reduction preserves current enrollments. If enrolled count is at or above capacity, no direct seat is available.
- The in-memory eligibility component is a demo prerequisite source. It exposes `setEligible` for tests/application wiring; no public eligibility-management endpoint is included in the assessment API.
- State is lost on restart. The lock coordinates threads only inside this one JVM; it is not distributed locking.

## Tests
```bash
mvn test
mvn clean verify
```

The suite contains 10 service tests and 5 MockMvc REST integration tests. A clean verification run on 2026-12-17 passed all 15 tests with 0 failures and 0 errors.
The test suite covers capacity, duplicate registration, prerequisites, strict FIFO blocking/retry, drops, dynamic capacity, and concurrent enrollment.

## Project structure
```text
src/main/java/com/example/waitlist/
  api/             REST controllers
    advice/        HTTP exception handling
    dto/           request DTOs
  application/     use-case services and result records
  domain/          offering aggregate and domain records
  eligibility/     Strategy interface and in-memory implementation
  repository/      Repository abstraction and in-memory adapter
src/test/java/     focused service and concurrency tests
specs/             approved requirements, design, API, data, plan, test specs
```
