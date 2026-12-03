# Changelog

## [Unreleased]

### Added

- Added Employee Leave Management submission and own-request viewing behavior.
- Added Spring Security authentication with exactly two environment-configured employee identities.
- Added server-side validation for required dates and reason, past dates, and end-before-start dates.
- Added employee-scoped leave-request repository queries and immutable submitted fields.
- Added Pending, Approved, and Rejected status values.
- Added login, leave-request submission, leave-request listing, logout, validation, and controlled persistence-failure UI behavior.
- Added controller and service test coverage for submission, authentication, privacy, validation, malformed dates, and persistence failures.

### Changed

- Updated README and environment configuration documentation for PostgreSQL and exactly two employee identities.
- Added generic controlled handling for data-access failures without exposing exception details or secrets.

### Removed

- No employee edit or cancel operations are exposed.
- No employee registration, approval workflow, status-change authority, leave balance, notification, reporting, or administrative feature was added.

### Verification

- Verification status: **VERIFIED_WITH_LIMITATIONS**.
- `mvn test`: **BUILD SUCCESS**; 22 tests run, 0 failures, 0 errors, 0 skipped.
- `mvn compile`: **BUILD SUCCESS**.
- Live PostgreSQL and live two-employee end-to-end application verification were not executed.
