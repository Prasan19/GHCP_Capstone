# Architecture

## Document Status

- **Stage:** 2 — Architecture Design
- **Requirements basis:** `output/requirements.md` (approved requirements)
- **Approval Status:** **APPROVED** — explicitly approved by the user on 2026-12-03.

This document is a proposed architecture only. It does not represent an approved implementation direction.

## Architectural Goals

- Provide authenticated employees with a minimal leave-request submission and viewing experience.
- Enforce ownership so an employee can retrieve only their own requests.
- Validate required fields and date rules before persistence.
- Prevent employee editing or cancellation after submission.
- Keep status values and infrastructure choices constrained and understandable.

## Scope Constraints

The architecture supports only the approved requirements. It does not introduce approver workflows, leave balances, HR integrations, notifications, reporting, policy rules, or submitted-request editing/cancellation.

## Proposed Component Architecture

```mermaid
flowchart LR
    Employee[Authenticated Employee] --> UI[Leave Request UI]
    UI --> API[Leave Request API]
    API --> Auth[Authentication/Identity Provider]
    API --> LeaveService[Leave Request Service]
    LeaveService --> Validation[Request Validation]
    LeaveService --> Repository[Leave Request Repository]
    Repository --> DB[(Application Database)]
```

### Components

| Component | Responsibility |
|---|---|
| Leave Request UI | Collects start date, end date, and reason; submits requests; displays only returned own requests. |
| Leave Request API | Requires authenticated requests, routes submission and listing operations, and returns controlled errors. |
| Authentication/Identity Provider | Establishes the authenticated employee identity. **TBD platform/service.** |
| Leave Request Service | Applies submission rules, associates records with the authenticated employee, and prevents modification. |
| Request Validation | Checks required fields, date values, date range, and allowed status values. |
| Leave Request Repository | Performs employee-scoped reads and creates leave-request records. |
| Application Database | Stores employee identity reference, leave dates, reason, status, and submission metadata. |

## Proposed Technology Choices

All choices are recommendations, not approved decisions. The workspace has no existing application stack.

| Area | Proposed choice | Status |
|---|---|---|
| Platform/UI | Server-rendered web application or a web SPA backed by the API | **TBD**; platform and supported devices unresolved |
| API | REST-style HTTP API with JSON payloads | Proposed; framework TBD |
| Application language/framework | Fit the selected platform; no project stack exists | **TBD** |
| Authentication | Standards-based identity provider/session mechanism providing a stable employee identifier | **TBD provider** |
| Database | Relational database for referential integrity and employee-scoped queries | Proposed; product TBD |
| Hosting | Managed or self-hosted deployment | **TBD** |
| Testing | Unit and API/integration tests; test framework TBD | Proposed |

A minimal single-application deployment with an API and database is sufficient. A separate microservice is not justified by the current requirements.

## Data Model

```mermaid
erDiagram
    EMPLOYEE ||--o{ LEAVE_REQUEST : submits

    EMPLOYEE {
        string employee_id PK
    }

    LEAVE_REQUEST {
        uuid request_id PK
        string employee_id FK
        date start_date
        date end_date
        text reason
        string status
        datetime submitted_at
    }
```

### LeaveRequest

| Field | Type | Rules |
|---|---|---|
| `request_id` | UUID | Unique immutable identifier. |
| `employee_id` | Stable external identity ID | Required; set only from the authenticated identity, never a client-supplied value. |
| `start_date` | Date | Required; must not be in the past. |
| `end_date` | Date | Required; must not be in the past. |
| `reason` | Text | Required and non-blank. Format/length limits are unresolved. |
| `status` | Enum/string | Required; allowed values only: `Pending`, `Approved`, `Rejected`. |
| `submitted_at` | Timestamp | Set at successful submission; immutable. |

The employee table or identity record is not necessarily managed by this feature. Only its stable identifier is needed for ownership. No status-change authority or transition state machine is specified, so status initialization is `Pending`; changing status is not assigned to a component in this architecture.

## Data-Flow Diagrams

### Submission Data Flow

```mermaid
flowchart TD
    A[Employee submits leave request] --> B[Authenticate request]
    B --> C{Authenticated?}
    C -- No --> D[Reject action]
    C -- Yes --> E[Receive date and reason fields]
    E --> F{Required fields present?}
    F -- No --> G[Reject with validation result]
    F -- Yes --> H{Dates valid?}
    H -- No --> G
    H -- Yes --> I[Associate request with authenticated employee]
    I --> J[Set Pending status]
    J --> K[Persist LeaveRequest]
    K --> L[Return created request or controlled confirmation]
```

### Own-Request Viewing Data Flow

```mermaid
flowchart TD
    A[Employee requests leave-request view] --> B[Authenticate request]
    B --> C{Authenticated?}
    C -- No --> D[Reject action]
    C -- Yes --> E[Get stable employee identity]
    E --> F[Query requests by employee_id]
    F --> G[Return only matching records]
```

## Submission Sequence

```mermaid
sequenceDiagram
    actor Employee
    participant UI as Leave Request UI
    participant API as Leave Request API
    participant Auth as Authentication
    participant Service as Leave Request Service
    participant DB as Application Database

    Employee->>UI: Enter start date, end date, reason
    UI->>API: POST leave request
    API->>Auth: Validate identity
    Auth-->>API: Authenticated employee ID or reject
    alt Not authenticated
        API-->>UI: Authentication error
        UI-->>Employee: Access denied
    else Authenticated
        API->>Service: Submit(employeeID, fields)
        Service->>Service: Validate required fields and dates
        alt Invalid request
            Service-->>API: Validation error
            API-->>UI: Validation error
            UI-->>Employee: Request not submitted
        else Valid request
            Service->>DB: Insert Pending request owned by employee ID
            DB-->>Service: Created request
            Service-->>API: Submission result
            API-->>UI: Submission result
            UI-->>Employee: Feedback
        end
    end
```

## Viewing Sequence

```mermaid
sequenceDiagram
    actor Employee
    participant UI as Leave Request UI
    participant API as Leave Request API
    participant Auth as Authentication
    participant DB as Application Database

    Employee->>UI: View my leave requests
    UI->>API: GET leave requests
    API->>Auth: Validate identity
    Auth-->>API: Authenticated employee ID or reject
    alt Not authenticated
        API-->>UI: Authentication error
    else Authenticated
        API->>DB: Query WHERE employee_id = authenticated employee ID
        DB-->>API: Matching own requests
        API-->>UI: Own requests and statuses
        UI-->>Employee: Display own requests
    end
```

## Validation and Error Handling

### Validation

- Start date and end date are mandatory.
- Reason is mandatory and must not be blank.
- Start date and end date must not be in the past; “today” is interpreted in the application's configured time zone. **Time zone policy is TBD.**
- End date must be on or after start date.
- Status can only be `Pending`, `Approved`, or `Rejected`.
- Validation should occur in the UI for feedback and again in the API/service before persistence.

### Error Handling

- Reject unauthenticated submission and viewing requests.
- Reject invalid fields before database writes.
- Use a stable, non-sensitive API error response.
- Do not expose whether another employee's record exists.
- Return database or unexpected failures without exposing implementation details.
- Preserve the submitted record unchanged after creation; employee edit/cancel endpoints or operations must not exist.

## Security and Privacy

- Require authentication for submission and viewing.
- Derive ownership from the authenticated employee identity; do not accept an employee/owner identifier supplied by the requester for ownership.
- Enforce employee scoping in both API logic and repository/database queries.
- Apply authorization server-side; UI hiding is not sufficient.
- Prefer parameterized queries and framework-provided data access protections.
- Protect requests in transit using HTTPS/TLS, subject to deployment configuration.
- Store only data needed for the feature, with no unsupported sensitive fields.
- Reason text should be treated as potentially sensitive and excluded from logs and analytics.
- Log security-relevant events without request content or sensitive identity detail, unless a later approved requirements level specifies otherwise.

## API Boundary (Conceptual)

No endpoint contract is approved because confirmation/error wording and platform details remain unresolved. The conceptual operations are:

| Operation | Authentication | Scope | Behavior |
|---|---|---|---|
| Submit leave request | Required | Authenticated employee | Accepts start date, end date, and reason; creates Pending request |
| List/view leave requests | Required | Authenticated employee | Returns only requests owned by the authenticated employee |

No employee edit or cancel operation is included.

## Architecture Decisions

| ADR ID | Decision | Status | Rationale | Consequences |
|---|---|---|---|---|
| ADR-001 | Use a modular monolith/API application with a relational database | Proposed | The approved scope is small and does not justify distributed microservices. | Simple deployment and ownership checks; platform/framework remains TBD. |
| ADR-002 | Associate each request with the authenticated employee ID | Proposed | Required by own-request privacy and traceability. | Authorization and query scoping must be implemented server-side. |
| ADR-003 | Store a constrained status enum | Proposed | Requirements allow only Pending, Approved, and Rejected. | Status-change authority remains unresolved and is not implemented. |
| ADR-004 | Validate in UI and server/service layers | Proposed | Browser validation alone is insufficient, but UI feedback is useful. | Duplicated rule declarations should be centralized where the stack allows. |
| ADR-005 | Initialize submitted requests as Pending | Proposed | Pending is the only behaviorally safe initial status supported by approved requirements. | No approved status-transition workflow exists. |
| ADR-006 | Use HTTPS and identity-based authentication | Proposed | Explicit authentication and privacy requirements require protection. | Provider, session, and deployment configuration remain TBD. |
| ADR-007 | Do not expose edit/cancel operations | Proposed | Submitted requests cannot be edited or cancelled by employees. | A later approved role/workflow could add separate protected operations. |

## Assumptions and Constraints

- The identity provider supplies a stable employee identifier.
- The application already has or will add a route for leave submission and own-request viewing.
- Current date/time validation uses the application's deployment/configured time zone; the time zone choice is unresolved.
- Reason text has no additional length or format constraints beyond being provided and non-blank.
- Status change behavior is outside the current scope.
- The database can enforce the allowed status values and required fields.
- No existing application stack constrains the proposed implementation.

## Open Questions

1. What reason text length or format limits should apply?
2. Which authentication and identity-provider technology should be used?
3. Which platform, UI framework, API framework, database, and hosting environment should be used?
4. What confirmation or feedback should appear after submission or validation failure?
5. What time zone should govern “not in the past” validation?
6. Who may change status and through what process?
7. Are response-time, retention, accessibility, or availability requirements applicable?

## Requirement Traceability

| Requirement / Criterion | Architecture Support |
|---|---|
| FR-1, AC-1, GWT-1 | Leave Request API and Leave Request Service submit authenticated requests. |
| FR-2, FR-3, AC-2, GWT-2 | Start/end date fields and date validation. |
| FR-4, AC-3, GWT-5, GWT-6 | Mandatory non-blank reason field and validation. |
| FR-5, AC-4, AC-10, GWT-8, GWT-12, GWT-13 | Employee-scoped repository query using authenticated employee ID. |
| FR-6, AC-5, AC-6, AC-7, GWT-3, GWT-4, GWT-9, GWT-10, GWT-11 | Required-field and date-range validation before persistence. |
| FR-7, AC-8, GWT-7 | LeaveRequest status constrained to Pending, Approved, or Rejected. |
| FR-8, AC-9, GWT-15 | No employee edit/cancel API or service operation; submitted records remain immutable. |
| AC-10, GWT-14 | Authentication check before submission and viewing. |

## Approval Status

**APPROVED** — explicitly approved by the user on 2026-12-03.

Implementation must not begin until the architecture is reviewed and explicitly approved by the user.
