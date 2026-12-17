# Verification Notes

- JDK available in the build environment: OpenJDK 21.0.12.
- Main and test Java sources compile through Maven.
- `mvn test` passed on 2026-12-17 with 15 tests and 0 failures.
- `mvn clean verify` passed on 2026-12-17 with 15 tests and 0 failures, compiling all sources and packaging the Spring Boot jar.
- REST/MockMvc integration coverage verifies enrollment, duplicates, waitlist ordering, capacity updates, repeated drops, and unknown offerings.
- Live server startup was not checked in this session:

```bash
mvn clean verify
mvn spring-boot:run
```
