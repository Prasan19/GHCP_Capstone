# Design Review

## Document Status

- **Stage:** 3 — Design Review
- **Requirements:** `output/requirements.md` — approved
- **Architecture:** `output/architecture.md` — approved requirements basis; architecture not human-approved
- **Final status:** **READY_FOR_APPROVAL**
- **Architectural approval:** **NOT GRANTED** by this review. Human approval of the architecture remains required.

## Review Scope

This review assesses the proposed architecture independently against the approved requirements and explicitly identifies unresolved design questions. It does not invent requirements, performance targets, or implementation decisions.

## Findings

### Critical

No critical findings identified.

### Major

#### MAJOR-1 — Viewing flow should consistently use the repository boundary

- **Observed:** The component architecture identifies `Leave Request Repository` for employee-scoped reads, but the viewing sequence sends `GET` traffic from the API directly to the application database.
- **Risk:** A direct database query could be implemented without the repository's employee-scoping safeguard, and different submission/view paths could drift on authorization rules.
- **Recommended correction:** Route viewing through `Leave Request Repository` or an equivalent server-side data-access boundary that requires an authenticated `employee_id` and applies `WHERE employee_id = authenticated employee ID`.
- **Requirement traceability:** FR-5, AC-4, AC-10, GWT-12, GWT-13, GWT-14.
- **Component traceability:** Leave Request API, Leave Request Repository, Application Database.

#### MAJOR-2 — Ensure database-level protection for immutable submitted records and required values

- **Observed:** The architecture requires server-side validation and says the database can enforce allowed statuses and required fields, but it does not specify constraints or immutable-row behavior for employee updates/deletes.
- **Risk:** Duplicate or inconsistent validation, invalid persistence, or accidental employee mutation could occur if server-only safeguards are the only implementation controls.
- **Recommended correction:** Define database constraints that fit the approved rules for required fields and status values, and ensure no employee-facing update/delete operation is exposed. If status updates are assigned later, they must use a separately authorized, approved workflow rather than being inferred here.
- **Requirement traceability:** FR-6, FR-7, FR-8, AC-5, AC-7, AC-8, AC-9, GWT-7, GWT-9, GWT-10, GWT-11, GWT-15.
- **Component traceability:** Leave Request Service, Request Validation, Leave Request Repository, Application Database.

### Minor

#### MINOR-1 — Clarify database ownership representation

- **Observed:** The ER model defines an `EMPLOYEE` entity and a foreign key to `employee_id`, while the architecture states that an employee table or identity record is not necessarily managed by this feature.
- **Risk:** The implementation may attempt to create or maintain an employee record even though only the stable external identity identifier is needed.
- **Recommended correction:** State whether the database stores a reference-only employee identity or a managed employee record. Preserve the rule that ownership comes only from the authenticated identity.
- **Requirement traceability:** FR-5, AC-10, GWT-12, GWT-13, GWT-14.
- **Component traceability:** Authentication/Identity Provider, Leave Request Repository, Application Database.

#### MINOR-2 — Centralize validation rules to prevent drift

- **Observed:** Validation is proposed in both UI and API/service layers, and the architecture also suggests database constraints.
- **Risk:** Independent rule implementations could disagree on required fields, date validation, or status values.
- **Recommended correction:** Define one authoritative server-side validation implementation; use UI validation only for feedback and database constraints only for integrity, with both aligned to the server rules.
- **Requirement traceability:** FR-2, FR-3, FR-4, FR-6, FR-7, AC-5, AC-6, AC-7, AC-8.
- **Component traceability:** Leave Request UI, Leave Request API, Leave Request Service, Request Validation, Application Database.

#### MINOR-3 — Add explicit controlled-error behavior to the API design

- **Observed:** The architecture requires controlled and non-sensitive errors but leaves endpoint contracts and feedback wording unresolved.
- **Risk:** Implementations could reveal whether a record exists or return inconsistent authentication/validation responses.
- **Recommended correction:** Before implementation planning, settle the response status categories and stable error codes at a conceptual level while keeping confirmation wording out of this review. Do not reveal another employee's record state or sensitive details.
- **Requirement traceability:** FR-1, FR-5, FR-6, AC-5, AC-10, GWT-13, GWT-14.
- **Component traceability:** Leave Request API, Leave Request UI.

### Suggestions

#### SUGGESTION-1 — Record authenticated identity propagation explicitly

- Add an internal identity/context object or explicit authenticated `employee_id` parameter between the API and service/repository layers. Continue to reject any client-supplied owner identifier.
- **Requirement traceability:** FR-1, FR-5, AC-10, GWT-1, GWT-12, GWT-13.
- **Component traceability:** Leave Request API, Authentication/Identity Provider, Leave Request Service, Leave Request Repository.

#### SUGGESTION-2 — Keep status-change behavior explicitly deferred

- If status transitions are later approved, add their authority and workflow to a future architecture rather than allowing this proposal to imply or assign that behavior.
- **Requirement traceability:** FR-7, AC-8, GWT-7.
- **Component traceability:** Request Validation, Leave Request Service, Application Database.

## Requirement and Component Traceability

| Requirement / criterion | Supporting architecture components | Review disposition |
|---|---|---|
| FR-1, AC-1, GWT-1 | Leave Request API, Authentication, Leave Request Service | Adequate, subject to server-side authentication and identity derivation |
| FR-2, FR-3, AC-2, GWT-2 | Leave Request UI, Request Validation, LeaveRequest fields | Adequate |
| FR-4, AC-3, GWT-5, GWT-6 | Leave Request UI, Request Validation, `reason` field | Adequate, format/length remains unresolved |
| FR-5, AC-4, AC-10, GWT-8, GWT-12, GWT-13 | API authentication, employee-scoped repository/query | Major-1 identifies an internal flow inconsistency |
| FR-6, AC-5, AC-6, AC-7, GWT-3, GWT-4, GWT-9, GWT-10, GWT-11 | Request Validation, Leave Request Service | Adequate server validation; Major-2 and Minor-2 recommend stronger consistency |
| FR-7, AC-8, GWT-7 | `status` field, status enum | Adequate for storage values; status-change authority remains out of scope |
| FR-8, AC-9, GWT-15 | No edit/cancel operation, immutable submitted record | Adequate intent; Major-2 recommends ensuring it cannot be bypassed |
| AC-10, GWT-14 | Authentication at API boundary | Adequate, provided the selected identity mechanism supplies a stable employee ID |

## Open Design Questions

The following unresolved questions are design decisions or implementation choices that do not belong to this Stage 3 review:

1. What authentication provider/session mechanism and technology should supply the stable employee identity?
2. Which platform and UI/API frameworks should be used?
3. Which relational database and hosting environment should be selected?
4. What reason text length or format limits, if any, apply?
5. What time zone should govern “not in the past” date validation?
6. What confirmation or validation-failure feedback should the UI present?
7. What stable API error categories/codes should be returned without exposing record existence or internal details?
8. Should the database store only an external employee identity reference or a locally managed employee record?
9. Which database constraints or migration strategy should enforce required fields and status values?
10. Are any later approved accessibility, retention, availability, or response-time requirements applicable? None are approved in the supplied requirements.

## Overall Assessment

- **Critical findings:** 0
- **Major findings:** 2
- **Minor findings:** 3
- **Suggestions:** 2

### Final Status

**READY_FOR_APPROVAL** — The architecture has no critical finding and can proceed to human review of the listed findings and unresolved design questions. This review does **not** approve the architecture. Human approval is still required before the workflow can proceed to Stage 4 implementation planning.
