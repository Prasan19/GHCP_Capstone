# Stage 6 Code Review — Rerun

## Scope and Evidence

Read-only reassessment of the approved requirements, architecture, design review, implementation plan, implementation summary, `pom.xml`, `application.properties`, `.env.example`, `README.md`, schema, application resources, all main Java classes, all test Java classes, and Surefire reports.

No source files or this review file were modified before the creation of this rerun report.

The latest executed Maven test evidence is inspected and accepted:

- Controller tests: 8 run, 0 failures, 0 errors, 0 skipped.
- Service tests: 14 run, 0 failures, 0 errors, 0 skipped.
- Total: 22 run, 0 failures, 0 errors, 0 skipped.

## Final Status

**READY_FOR_VERIFICATION**

The Stage 6 rerun findings are resolved. The implementation satisfies the rerun verification conditions, and there is no genuinely missing correction that prevents handoff to Stage 7 verification.

## Changes from Previous Review

The previous report found only one-identity authentication and missing cross-employee privacy coverage. Both original Major findings are resolved:

- **Previous MAJOR-1 resolved:** `SecurityConfig` now configures exactly two identities from `APP_EMPLOYEE_1_*` and `APP_EMPLOYEE_2_*`. The legacy single-employee properties have been removed, and both identities use BCrypt-encoded passwords.
- **Previous MAJOR-2 resolved:** Controller and service tests now cover Employee A and Employee B separately. Service tests verify employee-scoped repository queries and controller tests verify separate A/B listing behavior.

The previous Minor findings are also addressed in the implementation:

- Malformed date strings are no longer passed to `LocalDate` conversion by Spring MVC; the controller parses strings and raises controlled validation messages for each malformed date field.
- Blank and missing reasons are rejected after trimming.
- Authentication names are required to be non-null and non-blank.
- `DataAccessException` is handled by a generic leave-request form response, while logging records only the exception type rather than sensitive exception content.
- README and `.env.example` document the database variables and exactly two employee environment-variable pairs.
- Unexpected persistence failures are covered by both service and controller tests.

## Verification Results

### Exactly Two Environment-Configured Employee Identities

**VERIFIED.** `SecurityConfig` declares exactly two `@Value` identity pairs:

- `APP_EMPLOYEE_1_USERNAME` and `APP_EMPLOYEE_1_PASSWORD`
- `APP_EMPLOYEE_2_USERNAME` and `APP_EMPLOYEE_2_PASSWORD`

An in-memory `InMemoryUserDetailsManager` is constructed with exactly the Employee 1 and Employee 2 user details. No employee registration or additional identity source is present.

The README and `.env.example` agree with this configuration. The example contains placeholders for exactly two identities and no legacy authentication variables.

### Employee A Cannot Access Employee B

**VERIFIED.** Ownership is derived only from `Authentication.getName()` in submission and listing operations. No request parameter supplies or overrides employee ownership.

Listing passes the authenticated name to `findByEmployeeUsername(...)`, which performs an employee-filtered repository query. Submission similarly associates the new entity with the authenticated name. The entity marks ownership and submitted fields as non-updatable.

Tests cover:

- Employee A listing returns only A-owned mock data.
- Employee B listing returns only B-owned mock data.
- The service queries the repository by `employeeA` or `employeeB`, never a client-supplied identifier.
- A's repository result assertion excludes another employee owner.

This test strategy proves the scoping implementation boundary, although it does not require a database-backed two-employee integration test for the current rerun disposition.

### Malformed Date Handling

**VERIFIED.** Date request parameters are accepted as strings, parsed with `LocalDate.parse(...)`, and malformed values are converted to `LeaveRequestValidationException` with controlled field-specific messages:

- malformed start date: `Start date must be a valid date.`
- malformed end date: `End date must be a valid date.`

Blank or missing date strings become `null` and are subsequently rejected by service validation as missing dates. Past dates and end-before-start dates are also rejected. Controller tests cover malformed start and malformed end dates.

### Blank Reason

**VERIFIED.** Service validation rejects `null`, empty, and whitespace-only reasons after trimming. The valid submission path trims the reason before construction and persistence. The entity and PostgreSQL schema also enforce a non-blank reason. Direct service tests cover `null` and whitespace-only reasons.

### Authentication Handling

**VERIFIED.** Spring Security protects every request except `/css/**` and `/login`; submission and viewing require authentication. The controller obtains identity from `Authentication`, and the service rejects null, unauthenticated, or blank-name authentication contexts.

CSRF remains enabled for browser form submissions. Login failures use the application's login view, and logout remains available.

Tests cover unauthenticated submission and listing redirects plus authenticated A/B listing and submission behavior.

### DataAccessException Handling

**VERIFIED.** `GlobalExceptionHandler` has a `@ExceptionHandler(DataAccessException.class)` handler that:

- logs only the exception class name/type;
- does not expose exception messages or stack details to the employee;
- renders the leave-request form with a generic retry message.

Controller testing demonstrates a `DataRetrievalFailureException` with a secret-bearing message is not returned to the view; only the generic message is rendered.

### No Edit or Cancel Operations

**VERIFIED.** The controller has no edit or cancel route, and the application exposes only login, listing, form display, and submission mappings. The service and repository have no update or delete operation for employees. Entity fields used for ownership and submitted immutable data are marked `updatable = false`; only no status-change workflow is implemented.

### Documentation Accuracy

**VERIFIED.**

- README lists all database and exactly two employee environment variables and states that embedded/registration credentials do not exist.
- `.env.example` contains placeholders for the database and exactly two identities.
- Implementation summary reports the 22-test result and 8/14 test class split accurately.
- Application resources implement submission, own-listing, login/logout, and generic validation feedback without documenting unsupported features.
- Requirements and approved scope remain consistent: no edit/cancel, registration, status authority, or approver workflow is implemented.

No documentation claim was found that conflicts with the implementation.

## Dependency Safety

**No known unsafe direct dependency or unnecessary custom dependency is present.**

The project uses Spring Boot 3.3.12 through the managed parent and standard starters for web, Thymeleaf, Security, JPA, Validation, PostgreSQL, test support, and Security test support. No dependency-specific version overrides or extra application libraries are declared.

No dependency vulnerability scan or network-based CVE database check was executed in this read-only rerun. Therefore this review does not claim an exhaustive vulnerability result. Based on the inspected `pom.xml`, dependency usage is appropriate and test-adjacent, and no dependency correction is required as a condition of readiness.

## Test Adequacy

**ADEQUATE for Stage 6 handoff.**

The 22-test suite covers:

- valid submission and Pending status initialization;
- missing and blank reasons;
- missing dates;
- past dates;
- end-before-start dates;
- null and unauthenticated contexts;
- blank authentication names;
- A/B repository scoping;
- malformed start/end dates;
- unauthenticated submission/listing;
- generic data-access failure handling;
- A/B listing behavior.

Coverage remains unit/mock-focused rather than database-backed, and no live PostgreSQL integration test is present. This is a test adequacy limitation, but it is not a genuinely missing Stage 6 correction: the rerun's 22-test evidence, A/B scope tests, and schema constraints provide adequate handoff evidence for verification.

## Original Major and Minor Findings

### Original MAJOR-1

**Resolved.** Exactly two environment-configured employee identities now exist.

### Original MAJOR-2

**Resolved.** Employee A/B privacy coverage and authenticated repository scoping are now present.

### Original MINOR-1

**Resolved.** Malformed date handling is controlled and tested.

### Original MINOR-2

**Resolved.** Authentication environment variables are documented in README and `.env.example`.

### Original MINOR-3

**Resolved.** Blank reason and authentication edge cases have direct service coverage.

### Original MINOR-4

**Resolved.** `DataAccessException` has generic application handling and test coverage.

## Final Disposition

**READY_FOR_VERIFICATION**

All original Major findings and the identified genuine corrections are resolved. No source modification or Stage 7 work should occur as part of this review. Stage 7 verification may proceed based on the inspected and passing 22-test Maven evidence.
