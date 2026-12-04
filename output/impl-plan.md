# Implementation Plan

## Document Status

- **Stage:** 4 — Implementation Planning
- **Requirements:** `output/requirements.md` — APPROVED
- **Architecture:** `output/architecture.md` — APPROVED by user for this stage transition
- **Design Review:** `output/design-review.md` — APPROVED for this stage transition; no critical findings
- **Technology Stack:** **TBD — no stack has been approved**
- **Implementation Approval:** **NOT APPROVED — WAITING FOR EXPLICIT USER APPROVAL**

## Scope and Planning Basis

This plan covers only the approved leave-request submission and own-request viewing behavior. It does not add approval workflows, status transitions, leave balances, notifications, administration, or employee editing/cancellation.

No implementation direction is selected here. Platform, UI framework, API framework, language, authentication provider, relational database product, hosting, test framework, and deployment mechanism remain TBD pending separate decisions.

## Dependency-Ordered Phases

### Phase 1 — Establish Approved Domain and Data Rules

| Task | Deliverable | Dependencies | Traceability |
|---|---|---|---|
| T1.1 | Define the LeaveRequest data shape and immutable submission fields using approved rules only. | None | FR-1–FR-8, AC-1–AC-10 |
| T1.2 | Define an authoritative server-side validation model for required start date, end date, and reason; date-not-in-past rule; end-date-on-or-after-start-date rule; and allowed status values. | T1.1 | FR-2, FR-3, FR-4, FR-6, FR-7 |
| T1.3 | Define database constraints for required fields and status values; decide the database representation of employee identity after the stack decision. | T1.1 | FR-5, FR-7, MAJOR-2, MINOR-1 |
| T1.4 | Define immutable submitted-record controls: no employee-facing update/delete operations and protections preventing client bypass. | T1.1, T1.3 | FR-8, AC-9, GWT-15, MAJOR-2 |

**Phase exit:** Approved domain rules and storage constraints are defined consistently; unresolved reason limits and time-zone policy remain explicitly blocked.

### Phase 2 — Authentication and Employee Identity Boundary

| Task | Deliverable | Dependencies | Traceability |
|---|---|---|---|
| T2.1 | Implement authentication at all submission and viewing entry points. | Stack/TBD authentication decision | FR-1, FR-5, AC-10, GWT-14 |
| T2.2 | Implement server-side extraction of a stable employee identity and pass it as internal identity context. | T2.1 | FR-1, FR-5, SUGGESTION-1 |
| T2.3 | Reject or ignore client-supplied employee/owner identifiers and never use them for ownership. | T2.2 | FR-5, AC-10, GWT-13 |
| T2.4 | Ensure unauthenticated submission and viewing fail without exposing other employee data. | T2.1–T2.3 | AC-10, GWT-14 |

**Phase exit:** No submission or view operation can proceed without server-derived authenticated employee identity.

### Phase 3 — Centralized Validation and Service Rules

| Task | Deliverable | Dependencies | Traceability |
|---|---|---|---|
| T3.1 | Implement one authoritative server-side validation service using T1.2. | T1.2, T2.2 | FR-2, FR-3, FR-4, FR-6, FR-7, MINOR-2 |
| T3.2 | Implement submit behavior that validates, assigns Pending status, derives employee ownership, and creates an immutable record. | T3.1, T1.4 | FR-1, FR-7, FR-8, GWT-1 |
| T3.3 | Align UI validation with the server rules only for user feedback; do not treat UI validation as authorization or integrity enforcement. | T3.1 and approved UI platform decision | FR-6, MINOR-2 |

**Phase exit:** Valid submissions reach persistence only after centralized server validation and authenticated identity association.

### Phase 4 — Employee-Scoped Repository and Viewing

| Task | Deliverable | Dependencies | Traceability |
|---|---|---|---|
| T4.1 | Implement employee-scoped submission and read operations in the Leave Request Repository boundary. | T1.1, T2.2 | FR-1, FR-5, MAJOR-1 |
| T4.2 | Route viewing from the API through the repository and require the authenticated employee ID for every repository read. | T2.2, T4.1 | FR-5, AC-4, GWT-12, GWT-13, MAJOR-1 |
| T4.3 | Implement repository/database filtering equivalent to `employee_id = authenticated employee ID`; do not return cross-employee records. | T4.1, T4.2 | FR-5, AC-10 |
| T4.4 | Verify repository operations cannot expose or confirm another employee's record state. | T4.2, T4.3 | FR-5, GWT-13, MINOR-3 |

**Phase exit:** All viewing is mediated by the repository and restricted to the authenticated employee.

### Phase 5 — API Boundary and Controlled Errors

| Task | Deliverable | Dependencies | Traceability |
|---|---|---|---|
| T5.1 | Define stable implementation-time error categories only at the conceptual level: authentication required, validation failed, and unexpected/internal failure. | T2.1, T3.1 | FR-1, FR-5, FR-6, MINOR-3 |
| T5.2 | Map each conceptual category to implementation-defined stable codes/status responses without revealing internal details or whether another employee record exists. | T5.1 and approved API decision | AC-5, AC-10, GWT-13, GWT-14 |
| T5.3 | Do not invent unsupported confirmation text, field-specific wording, or additional API error categories. Implement only wording after separate approval if wording is required. | T5.1, T5.2 | Requirements unresolved question 5/6 |

**Implementation-time category names and HTTP mappings:** TBD. These categories are not approved requirements and are limited to consistent, non-sensitive handling of authentication, validation, and unexpected failures.

### Phase 6 — Database Integrity and Persistence

| Task | Deliverable | Dependencies | Traceability |
|---|---|---|---|
| T6.1 | Create required schema/migration components for employee identity reference, dates, reason, status, and immutable submission metadata. | T1.1, T1.3 and approved database choice | Architecture data model |
| T6.2 | Enforce required values and allowed status values at the database boundary. | T1.2, T1.3, T6.1 | FR-6, FR-7, AC-5, AC-7, AC-8 |
| T6.3 | Prevent employee mutation: do not expose employee-facing update/delete operations and enforce immutable submitted fields through repository/data controls. | T1.4, T4.1, T6.1 | FR-8, AC-9, GWT-15 |
| T6.4 | Define status initialization as Pending only. Do not implement any status-change authority or workflow. | T6.1, T6.2 | FR-7, SUGGESTION-2 |

**Phase exit:** Persistence enforces integrity and immutability independently of UI behavior.

### Phase 7 — Integration, Testing, and Verification

| Task | Deliverable | Dependencies | Traceability |
|---|---|---|---|
| T7.1 | Add unit tests for centralized validation and immutable submitted-record behavior. | T3.1, T6.3 | FR-6, FR-8 |
| T7.2 | Add API/integration tests for authentication, identity derivation, submission, repository scoping, and controlled errors. | T2.1–T2.4, T4.1–T4.4, T5.1–T5.3 | FR-1, FR-5, FR-6, AC-10 |
| T7.3 | Add privacy tests proving Employee A cannot receive or distinguish Employee B's records. | T4.3, T4.4 | GWT-13 |
| T7.4 | Add database tests or constraint checks for required fields, allowed statuses, and employee mutation prevention. | T6.1–T6.4 | FR-6, FR-7, FR-8 |
| T7.5 | Verify all approved GWT scenarios and acceptance criteria; report actual test evidence. | T7.1–T7.4 | AC-1–AC-10, GWT-1–GWT-15 |

## Testing Strategy

### Unit Tests

- Missing, blank, and present start/end dates.
- Past dates, valid present/future dates, and end-before-start dates.
- Missing and blank reason.
- Allowed status values and initialization of submitted status to Pending.
- Rejection of client-supplied ownership/employee identifiers.
- Absence or prevention of employee edit/cancel operations.

### API and Integration Tests

- Unauthenticated submission and viewing are rejected.
- Authenticated submission uses the server-derived employee identity.
- Successful submission returns the created submitted record or an approved implementation-level confirmation.
- Employee viewing returns only owned records.
- An employee cannot receive another employee's record or a record-presence indicator.
- Validation failures use a stable, non-sensitive validation category.
- Authentication failures use a stable, non-sensitive authentication category.
- Unexpected failures do not expose internal implementation details.

### Database Tests

- Required fields cannot be persisted as null or blank where the selected database supports the corresponding constraint.
- Status values outside Pending/Approved/Rejected are rejected.
- Repository queries always scope reads by authenticated employee identity.
- Submitted fields remain unchanged through employee-facing paths.

### Verification Outputs

- Executed test evidence with pass/fail counts.
- A requirements/acceptance-criteria traceability check.
- Confirmation that no edit/cancel endpoint or employee mutation path exists.
- Confirmation that no technology choices were implemented before separate approval.

## Dependency Map

1. T1.1 → T1.2–T1.4
2. T1.2 and T2.2 → T3.1–T3.3
3. T2.1–T2.4 → T4.1–T4.4
4. T1.1, T1.3, T6.1 → T6.2–T6.4
5. T3.1 and T4.1 → T5.1–T5.3 and T7.1–T7.5
6. T1.1–T1.4 and T6.1–T6.4 must precede production-like integration verification.

## Risks

| Risk | Severity | Mitigation / Planned Control |
|---|---|---|
| Stack choice could cause validation or constraint implementations to drift. | Medium | One authoritative server validation model; database constraints align with it. |
| Client-supplied employee ID could establish ownership. | High | Ownership derives only from server authentication context; repository enforces it. |
| Viewing bypasses repository scoping. | High | Route every view read through a repository operation requiring authenticated employee ID. |
| Submitted records are accidentally updated or deleted. | High | No employee-facing operations; repository/database controls protect immutable fields. |
| Error responses reveal record existence or internals. | High | Controlled conceptual categories; no existence or detail leakage. |
| Reason limits or time zone remain unresolved. | Medium | Do not infer limits; keep validation behavior blocked until explicit approved decisions. |
| Status-change behavior is accidentally implemented. | Medium | Defer status transition authority and workflow outside this scope. |

## Assumptions

- A stable employee identifier is supplied by an approved authentication mechanism in a future implementation decision.
- “Today” means the application's deployment/configured time zone, but the policy remains TBD.
- The database will store a reference to or stable external employee identity; the employee table must not imply unsupported local identity management.
- The reason is mandatory and non-blank; no length or format limit is assumed.
- Initial request status is Pending; no status transition is planned.
- UI validation is supplementary to server enforcement.

## Blocked Tasks

Implementation tasks are blocked until explicit implementation approval and necessary decisions are made.

| Blocked Item | Reason | Required Approval / Decision |
|---|---|---|
| Any implementation or file change outside this plan | Human approval is required before Stage 5. | Explicit user approval to start implementation |
| Stack/framework/database selection | No approved stack exists. | Separate stack approval |
| Authentication provider/session mechanism | Provider technology is unresolved. | Approved authentication decision |
| Employee identity database representation | Reference-only versus managed employee record remains unresolved. | Approved implementation/data decision |
| Database migration and constraint syntax | Database product and migration strategy are TBD. | Approved database choice |
| Reason text length/format constraints | Requirements intentionally leave these unresolved. | Approved requirements clarification, if needed |
| Time-zone rule for past dates | Time zone is unresolved. | Approved implementation policy |
| API status codes and exact stable error code strings | Endpoint contracts and wording remain unresolved. | Approved API implementation contract |
| UI confirmation/validation feedback wording | Unsupported by approved requirements. | Approved UX/requirements decision |

## Definition of Done

Implementation planning is complete when:

- Every approved requirement and GWT scenario has a corresponding implementation task or test.
- All phases are dependency ordered and no implementation phase assumes an unapproved stack.
- Employee-scoped viewing is explicitly assigned to the repository boundary.
- Authentication and ownership derivation are server-side and client identity spoofing is prevented.
- Centralized validation is defined as the single server-side authority.
- Database constraints and immutable submitted-record controls are explicit implementation tasks.
- Stable, non-sensitive conceptual API error categories are limited to supported concepts and exact names/codes remain deferred.
- No status-change workflow, employee edit/cancel path, or out-of-scope feature is planned.
- Test strategy covers unit, integration, privacy, database, and acceptance scenarios.
- Risks, assumptions, unresolved decisions, and blocked tasks are documented.
- The implementation approval status remains explicit and unresolved.

## Out-of-Scope Items

- HR workflow or integration
- Approver/manager roles
- Status transitions or status-change authority
- Leave balances and leave policy rules
- Overlapping leaves or notice/maximum-duration rules
- Employee editing or cancellation
- Notifications, messaging, analytics, or reporting
- Reason length/format beyond “provided and non-blank”
- Accessibility, retention, availability, and response-time targets not approved by requirements
- Technology stack selection or implementation

## Implementation Approval Status

**NOT APPROVED / WAITING FOR EXPLICIT USER APPROVAL.**

Implementation Planning Agent work stops here. Stage 5 implementation must not begin without explicit approval.
