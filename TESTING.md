# Testing guide

For the ordered Postman collection, import files, OTP checkpoints, and separate admin test setup, follow [the Postman runbook](postman/POSTMAN_GUIDE.md). Import [the collection](postman/Lost-And-Found-Backend.postman_collection.json) and [the environment](postman/Lost-And-Found-Backend.postman_environment.json) together.

This project is a Java 21 / Spring Boot 3.2.4 REST API. It uses Maven, MySQL, Spring Security with JWT, Jakarta validation, and email OTP. This guide covers the checks available today and the code-level tests that should be added to catch regressions.

## 1. Before testing

Install a 64-bit JDK 21 and confirm Java is available:

```powershell
java -version
```

The Maven wrapper is included, so a separate Maven installation is not required. On Windows, run commands from the repository root with `.\mvnw.cmd`.

The app's default configuration connects to a local MySQL database named `lost_and_found` on port 3306. Start MySQL and create a dedicated test database/user, or override `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` for your local run. Avoid running tests against production or a database containing data you need: Hibernate is configured with `ddl-auto=update`.

The email OTP flows require a reachable SMTP account to test end to end. For automated tests, mock the mail service or use a local mail catcher; do not send real OTP email from unit tests. If SMTP credentials are needed locally, provide `BREVO_SMTP_USERNAME`, `BREVO_SMTP_KEY`, and `BREVO_FROM_EMAIL` through environment variables or your IDE run configuration. Never commit credentials.

## 2. Fast checks

Run these from PowerShell in the project root:

```powershell
# Compile production and test code
.\mvnw.cmd -B test-compile

# Run all automated tests
.\mvnw.cmd -B test

# Package the application (also runs tests)
.\mvnw.cmd -B verify

# Start the API locally
.\mvnw.cmd spring-boot:run
```

Test reports are written under `target\surefire-reports`. A nonzero Maven exit code means a check failed; read the first test failure and its stack trace before changing code. `test-compile` verifies compilation only and does not prove behavior is correct.

The existing test is `LostAndFoundBackendApplicationTests.contextLoads()`. It starts the Spring application context and therefore depends on the application configuration and database being available. It does not currently test endpoint behavior or business rules.

## 3. Recommended code-level test layers

Add tests in `src/test/java/com/aptc/lostandfound/`, mirroring the package of the production class. Keep tests deterministic and independent of live SMTP and personal databases.

| Layer | What to test | Typical Spring/JUnit tool |
| --- | --- | --- |
| Unit | Service rules, permissions, edge cases, mappings | JUnit 5, Mockito, AssertJ |
| Web/controller | URL, status, JSON, validation, security behavior | `@WebMvcTest`, `MockMvc` |
| Repository | JPA queries, constraints, entity mapping | `@DataJpaTest` with an isolated test DB (Testcontainers is a strong option) |
| Integration | Real request through security, services, and persistence | `@SpringBootTest` + `@AutoConfigureMockMvc` and isolated MySQL/Testcontainers |
| API/manual | Complete user flows and compatibility with the request examples | Postman suite in `postman/collections/` |

For each behavior, cover a successful case, invalid input, missing data, and an unauthorized/forbidden case where applicable. Assertions should check response status and important response fields, plus relevant database state; a test that only asserts “no exception” can miss incorrect behavior.

## 4. High-value tests for this codebase

### Authentication and OTP

- Signup accepts valid input, stores a password hash (never the raw password), creates an unverified account, and returns no password in JSON.
- Duplicate email returns the documented conflict response and does not create another user.
- Invalid signup fields return a client error with useful validation details.
- Account OTP accepts the correct, unexpired code; rejects wrong, expired, reused, or unknown-account codes.
- Resending an OTP replaces or invalidates the previous code according to the intended rule.
- Sign-in rejects bad credentials, unverified users, and banned users; valid sign-in sends an OTP and does not issue a JWT before OTP verification.
- Sign-in OTP returns a usable JWT for the right user and rejects wrong/expired codes.
- Mock `OtpEmailService` or the mail sender so tests never send real mail.

### Lost and found item behavior

For both item types, test create, list, get by ID, partial update, and delete. Include required fields missing, invalid values, unknown IDs, and malformed update fields. Verify the saved owner is the authenticated user and that the response contains the expected status and fields.

Test authorization rules explicitly: anonymous users cannot create/update/delete; the owner can change or delete their item; a different authenticated user cannot; an admin can perform only the intended admin actions. Also check that a failed update/delete leaves the database unchanged.

### Search and filtering

Test each supported type and filter separately and in combination: keyword, category, location, status, and date range where the endpoint supports them. Include empty results, case/whitespace behavior, invalid type, invalid date format, and start date after end date. Confirm filters are applied in the intended way rather than silently ignored.

### Admin, validation, and error handling

- Non-admin cannot list users, ban accounts, change item status, or view reports; admin can.
- Ban/status updates reject invalid IDs and invalid enum/status values.
- Exceptions map to stable HTTP statuses and the project's `ApiErrorResponse` shape; avoid leaking stack traces, passwords, OTPs, or tokens.
- DTO validation rejects null, blank, too-long, malformed email, and out-of-range values as appropriate.
- JSON uses the configured snake_case naming convention and response wrappers remain consistent.

### Persistence and security

- Repository tests confirm the custom find/search queries return the right rows and don't include unrelated records.
- Passwords are hashed and JWT claims/expiry/signature are checked; tampered, expired, malformed, and missing bearer tokens are rejected.
- Verify public routes are limited to the intended auth/search/read endpoints and all protected routes require the expected role.
- Exercise database constraints and relationships with an isolated test database. Do not rely on the developer's local schema for automated test results.

## 5. Manual API testing with Postman

The request examples are under `postman/collections/Lost and Found Final Project - Complete Test Suite/`. Open/import them in Postman and set the base URL to `http://localhost:8080` (or the actual local server URL). The files in this repository are a Postman collection folder export; if your Postman version does not import the YAML files directly, import the folder through Postman's collection import UI or recreate the requests from the examples.

Run requests in this dependency order because later steps need user data, OTPs, IDs, and a JWT:

1. Authentication & OTP Flow: signup, verify account OTP, signin, verify signin OTP.
2. Lost Items Management: create, list, get, patch, delete. Check the unauthorized create request without a bearer token too.
3. Found Items Management: create, list, get, patch, delete.
4. Search & Filtering: unified search, lost search, found search.
5. Admin Management & Reports: run with a user that actually has admin authority.

The collection may require you to enter the OTP received by email and capture returned IDs/token as variables. Use a disposable test account and test data. Check the expected status and body for every request; a `200` alone does not prove the operation changed the right record. The included globals file currently has no variables configured.

## 6. Suggested regression workflow

1. Before changing code, run `java -version` and `.\mvnw.cmd -B test` to record the baseline.
2. Make a focused change and add a test for the bug or rule it affects.
3. Run the narrow test first, for example `.\mvnw.cmd -Dtest=AuthServiceImplTest test`.
4. Run the full suite with `.\mvnw.cmd -B verify` before merging.
5. For API or security changes, run the relevant Postman flow against a disposable local/test database.
6. Review `target\surefire-reports` and ensure failures are fixed, not skipped or suppressed.

## 7. Current gaps to address

- Automated coverage currently consists of a single application context startup test; the service, controller, validation, security, and repository behaviors above are not covered by automated tests yet.
- The startup test uses the configured MySQL connection. For repeatable CI testing, add a dedicated test profile and isolated database (prefer Testcontainers MySQL for behavior that depends on MySQL) and ensure tests never point to production.
- Add explicit validation tests for request DTOs and stable error-response tests for `GlobalExceptionHandler`.
- Keep test data and secrets out of source control. Move local datasource credentials and any signing secrets into environment-specific configuration before sharing or deploying the project.
- The Postman collection documents useful happy paths and a few errors, but it does not replace code-level regression tests and may require manual OTP/variable setup.

## 8. Troubleshooting

| Symptom | Likely cause | Check |
| --- | --- | --- |
| `UnsupportedClassVersionError` / wrong Java version | JDK older than 21 | `java -version`; set IDE and `JAVA_HOME` to JDK 21 |
| Maven cannot resolve dependencies | Network/proxy or Maven repository issue | Retry with network access and inspect Maven's first `[ERROR]` lines |
| Cannot connect to MySQL / access denied | MySQL stopped, wrong port/database/user/password | Confirm MySQL is listening on 3306 and datasource environment values are correct |
| Mail authentication/connection error | Missing or invalid SMTP settings | Set the `BREVO_*` values; mock mail in automated tests |
| 401 on a protected request | Missing, expired, or malformed JWT | Send `Authorization: Bearer <token>` from verify-signin-otp |
| 403 on admin request | Logged-in user lacks admin authority | Use an admin test account and verify role mapping in security/user code |
| `NoSuchElementException` or 500 on an unknown ID | Missing record is not mapped to a 404 consistently | Add a service/controller test and map the not-found case in exception handling |
| Test passes locally but fails in CI | Hidden dependency on local DB, data, timezone, or SMTP | Use isolated data, fixed test inputs, and mocked external services |


