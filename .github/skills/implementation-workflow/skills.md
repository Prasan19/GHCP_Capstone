
---
name: implementation-workflow
description: Coordinate implementation planning and software development using the Implementation Planning Agent and Implementation Agent. Use after requirements, architecture and design review are approved.
disable-model-invocation: true
---

# Implementation Planning and Implementation Skill

## Objective

Coordinate implementation planning and implementation through the SDLC Orchestrator.

## Prerequisites

Before starting:

1. Read output/requirements.md.
2. Read output/architecture.md.
3. Read output/design-review.md.
4. Confirm that requirements, architecture and design review have human approval.
5. Check output/workflow-status.md.
6. If any prerequisite or approval is missing, stop and inform the user.

## Step 1 – Implementation Planning

Delegate to Implementation Planning Agent using native Copilot subagent delegation.

Provide:
- Approved requirements
- Approved architecture
- Design review findings
- Project constraints

Ask the agent to create:

output/impl-plan.md

The implementation plan must contain:

- Task ID
- Task description
- Priority
- Dependencies
- Execution order
- Expected files or components
- Acceptance criteria
- Blocked tasks
- Parallelizable tasks

Wait for the actual subagent result.

Inspect output/impl-plan.md.

## Step 2 – Human Approval

Present the implementation plan to the user.

Explain:
- Planned development tasks
- Task dependencies
- Execution order
- Blocked tasks
- Expected changes

Wait for explicit user approval.

Do not start implementation without approval.

## Step 3 – Implementation

After approval, delegate to Implementation Agent.

Provide:
- output/requirements.md
- output/architecture.md
- output/design-review.md
- output/impl-plan.md
- Approved implementation scope

Ask the Implementation Agent to:

1. Inspect the existing project.
2. Understand the current code structure.
3. Implement tasks in dependency order.
4. Follow the approved architecture.
5. Handle invalid inputs and error scenarios.
6. Add or update relevant tests.
7. Avoid unnecessary dependencies.
8. Follow project coding conventions.
9. Run relevant tests when possible.
10. Record completed and pending tasks.

Expected output:

output/implementation-summary.md

Wait for the actual subagent result.

## Step 4 – Validate Implementation

Inspect:
- Actual source code changes
- Modified and newly created files
- Test files
- Test execution results
- Implementation summary

Compare the implementation against the approved requirements and architecture.

Do not rely only on the specialist's summary.

## Step 5 – Handle Issues

If implementation is incomplete or blocked:

1. Record the issue.
2. Explain it to the user.
3. Identify the affected tasks.
4. Request authorization for additional or changed scope when needed.
5. Delegate corrective work to Implementation Agent.
6. Inspect the updated changes.

Do not silently change the approved architecture.

## Step 6 – Update Workflow Status

Update output/workflow-status.md with:

- Planning status
- Implementation status
- Approved task list
- Completed tasks
- Pending tasks
- Blocked tasks
- Changed files
- Test results
- Approval status

## Restrictions

- Do not implement before plan approval.
- Do not invent test results.
- Do not claim code changes without inspecting them.
- Do not commit or push without explicit permission.
- Do not overwrite user changes without permission.
- Do not skip blocked tasks silently.
- Do not start Code Review Agent automatically without the required workflow approval.

## Expected Result

The workflow produces:

- output/impl-plan.md
- output/implementation-summary.md
- Actual application source code
- Relevant test code
