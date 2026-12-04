
---
name: architecture-review
description: Coordinate architecture design and independent design review using the Architecture Agent and Design Review Agent. Use after requirements have been approved.
disable-model-invocation: true
---

# Architecture and Design Review Skill

## Objective

Coordinate architecture design and design review through the SDLC Orchestrator.

## Prerequisites

Before starting:

1. Read output/requirements.md.
2. Confirm that requirements have explicit human approval.
3. Confirm that the Requirements stage is COMPLETED in output/workflow-status.md.
4. If approval is missing, stop and ask the user.

## Step 1 – Architecture Design

Delegate to Architecture Agent using native Copilot subagent delegation.

Provide:
- output/requirements.md
- Approved requirements and decisions
- Project constraints

Ask the agent to create:

output/architecture.md

The architecture should cover:
- System overview
- Components and responsibilities
- Technology choices
- Data flow
- API interactions, if applicable
- Security considerations
- Error handling
- Architecture diagrams
- Important design decisions

Wait for the actual subagent result.

Inspect the generated architecture document.

## Step 2 – Human Approval

Present the architecture to the user.

Ask for explicit approval or requested changes.

Do not proceed to design review until the architecture is approved for review.

## Step 3 – Independent Design Review

Delegate to Design Review Agent.

Provide:
- output/requirements.md
- output/architecture.md

Ask the agent to evaluate:
- Requirements coverage
- Architecture consistency
- Component responsibilities
- Security risks
- Scalability
- Reliability
- Error handling
- Missing design decisions

Ask it to create:

output/design-review.md

Wait for the actual subagent result.

## Step 4 – Handle Findings

If Critical or Major findings exist:

1. Report the findings to the user.
2. Delegate necessary architecture corrections to Architecture Agent.
3. Inspect the revised architecture.
4. Request another independent design review.
5. Repeat until blocking findings are resolved.

Do not silently ignore findings.

## Step 5 – Final Approval

Present:
- Final architecture
- Design review report
- Resolved findings
- Remaining limitations

Wait for explicit user approval.

Update output/workflow-status.md with:
- Architecture status
- Design review status
- Approval status
- Deliverable paths
- Remaining issues

## Restrictions

- Do not implement application code.
- Do not invent user approval.
- Do not claim delegation without actual subagent execution.
- Do not overwrite approved architecture without permission.
- Do not proceed to implementation planning until the required approvals are complete.

## Expected Result

A reviewed and human-approved architecture documented in:

- output/architecture.md
- output/design-review.md
