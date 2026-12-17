# AI-Assisted Engineering Use Record

This assessment uses AI as an engineering assistant. The candidate must review the generated implementation, execute verification, and update this record with actual outcomes before submission.

## Activity 1 — Requirements decomposition
- **Prompt summary:** Analyze the supplied Course Waitlist assessment and extract functional requirements, acceptance criteria, scope, and assumptions.
- **AI contribution:** Structured the requirement set and identified prerequisite and FIFO policy decisions.
- **Decision:** Accepted after candidate-selected policy decisions were made explicit: retain an ineligible learner at the queue head; dynamic capacity.
- **Verification:** Compared the requirements against the assessment PDF acceptance criteria.
- **Files informed:** `specs/01-requirements.md`, `specs/06-test-plan.md`.

## Activity 2 — Architecture and API design
- **Prompt summary:** Produce a proportionate layered design, domain model, API contract, data model, and implementation plan for one offering.
- **AI contribution:** Proposed repository abstraction, eligibility strategy, application-service orchestration, FIFO deque, and per-offering locking.
- **Decision:** Used Repository and Strategy patterns; used a Facade-style application service. Avoided a full State Pattern and unnecessary infrastructure.
- **Verification:** Reviewed the design against scope boundaries and the strict-FIFO/dynamic-capacity decisions.
- **Files informed:** `specs/02-design.md` through `specs/05-implementation-plan.md`.

## Activity 3 — Code and test scaffolding
- **Prompt summary:** Generate a small Java 21 Spring Boot implementation from the approved specifications, including REST endpoints, in-memory state, service logic, and focused tests.
- **AI contribution:** Generated initial project structure, application classes, API DTOs/controllers, exception handling, README, and JUnit test cases.
- **Candidate review:** Inspected lock coverage, duplicate behavior, strict FIFO blocking, capacity reduction, response semantics, and the test suite.
- **Verification performed:** Added MockMvc REST integration tests and ran Maven in the JDK 21 environment. `mvn test` and `mvn clean verify` completed successfully with 15 tests and 0 failures.
- **Limit:** Live server startup was not checked in this session; run `mvn spring-boot:run` for final network-level startup evidence. HTTP integration tests verify controller mappings without starting the network server.
- **Files informed:** `src/main/**`, `src/test/**`, `README.md`, `approach.md`.

## Verification evidence
- Environment / JDK version: OpenJDK 21.0.12.
- Maven: Installed and resolved Spring Boot dependencies.
- Service and integration tests: `mvn test` ran 15 tests with 0 failures and 0 errors.
- REST integration tests: Added `ApiIntegrationTest` for status codes and response JSON.
- Full clean verification: `mvn clean verify` passed and produced `target/course-waitlist-1.0.0.jar`.
- Live HTTP startup: Not run; run `mvn spring-boot:run` before final submission.

## Candidate declaration
AI-assisted output is a starting point, not proof of correctness. The candidate is responsible for reviewing, modifying where necessary, executing tests, and accurately reporting verification evidence. Do not submit this record with uncompleted verification fields represented as passed.
