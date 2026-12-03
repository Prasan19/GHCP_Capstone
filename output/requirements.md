# Requirements Analysis

## Source

- **Document:** `input/user_story.md`
- **Title:** Employee Leave Management

## Objective

Allow an authenticated employee to submit a leave request through the application and view only that employee's own leave requests, while enabling the employee to request time off without contacting HR manually.

## Functional Requirements

| ID | Requirement | Source support |
|---|---|---|
| FR-1 | The system shall allow an authenticated employee to submit a leave request. | User story; Acceptance Criteria 1; approved clarification: authentication required |
| FR-2 | The system shall allow the employee to provide a leave start date. | Acceptance Criteria 2; approved clarification: start date is mandatory |
| FR-3 | The system shall allow the employee to provide a leave end date. | Acceptance Criteria 2; approved clarification: end date is mandatory |
| FR-4 | The system shall allow the employee to provide a reason for leave. | Acceptance Criteria 3; approved clarification: reason is mandatory |
| FR-5 | The system shall allow an employee to view the status of only their own leave requests. | Acceptance Criteria 4; approved clarification: own-request privacy |
| FR-6 | The system shall prevent invalid leave requests. | Acceptance Criteria 5; approved clarification: date and required-field rules |
| FR-7 | A leave request shall use only the statuses Pending, Approved, and Rejected. | Approved clarification: request statuses |
| FR-8 | An employee shall not be able to edit or cancel a leave request after it has been submitted. | Approved clarification: submitted requests are not editable or cancellable by employees |

## Non-Functional Requirements

No additional non-functional requirements can be reliably inferred from the supplied story. Security-sensitive behavior, including authentication and privacy, is required as an explicit clarification; implementation details and platform requirements are not specified.

Supported platforms and devices remain TBD.

## Acceptance Criteria

The following criteria are reproduced or directly restated from the supplied story and approved clarifications:

| ID | Acceptance criterion |
|---|---|
| AC-1 | An employee can submit a leave request. |
| AC-2 | The employee can select leave start and end dates. |
| AC-3 | The employee can provide a reason for leave. |
| AC-4 | The employee can view the status of their own leave requests. |
| AC-5 | The system prevents invalid leave requests. |
| AC-6 | Valid leave request dates are not in the past, and the end date is not before the start date. |
| AC-7 | Start date, end date, and reason are mandatory. |
| AC-8 | Request statuses are Pending, Approved, and Rejected. |
| AC-9 | An employee cannot edit or cancel a submitted leave request. |
| AC-10 | Authentication is required, and an employee cannot view another employee's leave requests. |

## Given-When-Then Scenarios

### Submission

- **GWT-1 — Submitted request:**
  - **Given** an authenticated employee provides valid leave request data,
  - **When** the employee submits the leave request,
  - **Then** the leave request is submitted for that employee.

### Valid Dates

- **GWT-2 — Valid future or present date range:**
  - **Given** an authenticated employee provides a start date and an end date that are not in the past,
  - **And** the end date is on or after the start date,
  - **When** the employee submits the leave request,
  - **Then** the date range is accepted.

- **GWT-3 — Past date:**
  - **Given** an authenticated employee provides a start date or end date in the past,
  - **When** the employee submits the leave request,
  - **Then** the leave request is not submitted.

- **GWT-4 — End date before start date:**
  - **Given** an authenticated employee provides an end date that is before the start date,
  - **When** the employee submits the leave request,
  - **Then** the leave request is not submitted.

### Reason

- **GWT-5 — Reason provided:**
  - **Given** an authenticated employee provides a reason,
  - **And** the start date and end date are otherwise valid,
  - **When** the employee submits the leave request,
  - **Then** the request is accepted for submission.

- **GWT-6 — Reason missing:**
  - **Given** an authenticated employee omits the reason,
  - **And** otherwise valid start and end dates are provided,
  - **When** the employee submits the leave request,
  - **Then** the leave request is not submitted.

### Status

- **GWT-7 — Allowed status values:**
  - **Given** a leave request exists,
  - **When** its status is stored or displayed,
  - **Then** its status shall be one of Pending, Approved, or Rejected.

- **GWT-8 — View own request status:**
  - **Given** an authenticated employee has a submitted leave request,
  - **When** the employee views that request,
  - **Then** the employee can view the request's status.

### Invalid Date and Required Fields

- **GWT-9 — Start date missing:**
  - **Given** an authenticated employee omits the start date,
  - **And** provides an end date and reason,
  - **When** the employee submits the leave request,
  - **Then** the leave request is not submitted.

- **GWT-10 — End date missing:**
  - **Given** an authenticated employee omits the end date,
  - **And** provides a start date and reason,
  - **When** the employee submits the leave request,
  - **Then** the leave request is not submitted.

- **GWT-11 — Reason missing:**
  - **Given** an authenticated employee omits the reason,
  - **And** provides valid start and end dates,
  - **When** the employee submits the leave request,
  - **Then** the leave request is not submitted.

### Own-Request Privacy

- **GWT-12 — Employee views own request:**
  - **Given** an authenticated employee submitted a leave request,
  - **When** the employee views their leave requests,
  - **Then** the submitted leave request is included.

- **GWT-13 — Employee cannot view another employee's request:**
  - **Given** an authenticated employee has no ownership of another employee's leave request,
  - **When** the employee attempts to view that request,
  - **Then** the other employee's leave request is not returned.

- **GWT-14 — Unauthenticated access:**
  - **Given** a user is not authenticated,
  - **When** the user attempts to submit or view leave requests,
  - **Then** the application does not allow the submission or viewing action.

### Submitted Request Modification

- **GWT-15 — Submitted request cannot be edited or cancelled by employee:**
  - **Given** an employee has submitted a leave request,
  - **When** the employee attempts to edit or cancel it,
  - **Then** the request remains submitted and the employee cannot edit or cancel it.

## Assumptions

- “Application” refers to the leave management feature described by this story; no technology or deployment environment is specified.
- “Employees” refers to authenticated application users eligible to submit or view leave requests; no additional eligibility rules are specified.
- A submitted leave request is associated with the authenticated employee who submitted it, for ownership and privacy enforcement.
- The supplied story and approved clarifications do not define reason length or format constraints beyond its requirement to be provided.

## Unresolved Questions

The following items are not resolved by the supplied story or approved clarifications:

1. What length or format limits apply to the reason text?
2. Who, if anyone besides the employee, may submit or view leave requests?
3. Who may change a leave request status, and by what process?
4. How and when status values change are not specified.
5. What confirmation or feedback should appear after submission or rejection of a submission?
6. How should invalid requests be communicated to the employee?
7. What platforms and devices must support the feature?
8. Are any service levels, response times, retention rules, or accessibility standards required?

## Out-of-Scope Items

The supplied story and approved clarifications do not support the following items; they are not included as requirements:

- HR manual workflow integration
- Leave balance management
- Overlapping leave rules
- Notice period rules
- Maximum leave duration
- Approver or manager roles and approval workflows
- Status transition rules or status-change authorities
- Leave policy configuration
- Editing or cancellation of submitted requests by employees
- Notifications or messaging
- Reporting or analytics
- Administrative management features
- Technical architecture, data storage, integrations, or deployment
- Confirmation text and feedback wording

## Traceability

| Source element | Requirements | Acceptance criteria |
|---|---|---|
| Employee applies for leave through the application | FR-1 | AC-1, GWT-1 |
| Request time off without contacting HR manually | FR-1 | AC-1, GWT-1 |
| Select leave start and end dates | FR-2, FR-3, FR-6 | AC-2, AC-6, GWT-2, GWT-3, GWT-4 |
| Provide a reason for leave | FR-4, FR-6 | AC-3, AC-7, GWT-5, GWT-6 |
| View leave request status | FR-5, FR-7 | AC-4, AC-8, GWT-7, GWT-8 |
| Prevent invalid leave requests | FR-6 | AC-5, AC-6, AC-7, GWT-3, GWT-4, GWT-9, GWT-10, GWT-11 |
| Authentication clarification | FR-1, FR-5 | AC-10, GWT-14 |
| Own-request privacy clarification | FR-5 | AC-10, GWT-12, GWT-13 |
| Submitted request edit/cancel clarification | FR-8 | AC-9, GWT-15 |

## Approval Status

**APPROVED.** Requirements were explicitly approved by the user on 2026-12-03. Architecture Design may proceed.
