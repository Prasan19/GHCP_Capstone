# feat: Implement Employee Leave Management

## 1. Summary

This pull request implements the approved Employee Leave Management feature as a Spring Boot application.

The implementation provides authenticated leave-request submission and employee-scoped viewing. Submitted requests default to `PENDING`, while the only supported status values are `PENDING`, `APPROVED`, and `REJECTED`. Employee ownership is derived from the authenticated username, and no employee edit or cancel operation is implemented.

Authentication is limited to exactly two in-memory identities configured through environment variables. PostgreSQL configuration is also environment-based.

## 2. Changes

- Added leave-request submission and own-request listing flows.
- Added server-side validation for:
  - required start date;
  - required end date;
  - non-blank reason;
  - dates that are not in the past;
  - end date not before start date;
  - malformed date input.
- Added authentication-derived employee ownership and repository-scoped listing by authenticated username.
- Added Spring Security configuration for exactly two environment-configured employee identities.
- Added controlled validation and persistence-failure responses that do not expose sensitive exception content.
- Added login, logout, submission, listing, and status-display UI templates.
- Added PostgreSQL schema constraints and JPA entity rules for required values and immutable submitted fields.
- Added no registration, edit, cancel, approval, status-transition, leave-balance, notification, reporting, or administrative functionality.
- Added/updated documentation, including `CHANGELOG.md` and this PR description.

## 3. Testing

### Verification Status

**VERIFIED_WITH_LIMITATIONS**

### Maven Evidence

| Command | Result | Evidence |
|---|---|---|
| `mvn test` | BUILD SUCCESS | 22 tests run: 0 failures, 0 errors, 0 skipped |
| `mvn compile` | BUILD SUCCESS | Main and resource compilation completed successfully |

Test split:

- `LeaveRequestControllerTest`: 8 tests, 0 failures, 0 errors, 0 skipped.
- `LeaveRequestServiceTest`: 14 tests, 0 failures, 0 errors, 0 skipped.
- Combined total: 22 tests, 0 failures, 0 errors, 0 skipped.

Surefire reports confirm the test result:

- `target/surefire-reports/com.example.leave.controller.LeaveRequestControllerTest.txt`
- `target/surefire-reports/com.example.leave.service.LeaveRequestServiceTest.txt`
- `target/surefire-reports/TEST-com.example.leave.controller.LeaveRequestControllerTest.xml`
- `target/surefire-reports/TEST-com.example.leave.service.LeaveRequestServiceTest.xml`

The tests cover valid submission, Pending initialization, missing and blank fields, past dates, end-before-start dates, malformed dates, authentication guards, Employee A/B repository and listing privacy, and generic persistence-failure handling.

### Known Limitations

- Live PostgreSQL was not started or contacted; JPA/schema constraint behavior against PostgreSQL is not deployment-grade confirmed.
- A live running application, real login sessions, browser submission/viewing, and live two-employee end-to-end verification were not executed.
- Controller tests use mocked services and MockMvc security contexts.
- Service tests use mocked repositories.
- No database-backed `@DataJpaTest` or live HTTP integration test was included.
- No direct database immutability test or live HTTP 404/405 edit/cancel test was executed.
- No network-based dependency/CVE scan was executed.

## 4. Related Documentation

- `input/user_story.md`
- `output/requirements.md`
- `output/architecture.md`
- `output/design-review.md`
- `output/impl-plan.md`
- `output/implementation-summary.md`
- `output/code-review.md`
- `output/verification-report.md`
- `README.md`
- `CHANGELOG.md`

## 5. Reviewer Checklist

- [ ] Confirm the implementation matches the approved requirements and stated scope.
- [ ] Confirm submission derives ownership only from the authenticated employee identity.
- [ ] Confirm Employee A cannot view or distinguish Employee B's leave requests.
- [ ] Confirm unauthenticated submission and listing are rejected.
- [ ] Confirm required fields, date rules, and controlled validation behavior are correct.
- [ ] Confirm only `PENDING`, `APPROVED`, and `REJECTED` status values are supported.
- [ ] Confirm no employee edit or cancel route or operation exists.
- [ ] Confirm no registration, approval workflow, status-transition authority, or out-of-scope feature was added.
- [ ] Confirm persistence failures and validation errors do not expose sensitive exception details or secrets.
- [ ] Confirm environment variables are documented and no real credentials are committed.
- [ ] Review the 22-test `mvn test` result and 22/22 pass count.
- [ ] Review the successful `mvn compile` evidence.
- [ ] Decide whether live PostgreSQL and live end-to-end verification are required before deployment approval.

## Branches

- Source branch: `TBD`
- Target branch: `TBD`

The workspace is not a Git repository, so branch names and Git metadata cannot be determined.

## Publication Status

This description is documentation only. No commit, push, pull request creation, merge, or publication was performed.
