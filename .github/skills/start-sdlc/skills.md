
---
name: start-sdlc
description: Start and coordinate the complete eight-stage Agentic SDLC workflow through the SDLC Orchestrator. Use when a user wants to begin a new SDLC project from a User Story.
disable-model-invocation: true
---

# Start SDLC Workflow

## Objective

Start a new software delivery lifecycle through the SDLC Orchestrator.

## Instructions

1. Act as the SDLC Orchestrator.
2. Read the User Story from input/user-story.md.
3. Inspect the existing project documents.
4. Check the availability of all eight specialist agents.
5. Initialize or update output/workflow-status.md.
6. Delegate requirements analysis to Requirements Agent using native Copilot subagent delegation.
7. Supply the complete User Story as input.
8. Ask the Requirements Agent to identify:
   - Business objective
   - Functional requirements
   - Non-functional requirements
   - Acceptance criteria
   - Ambiguities
   - Clarification questions
9. Wait for the actual specialist result.
10. Present the findings and clarification questions to the user.
11. Wait for user responses and explicit requirements approval.
12. Do not start Architecture Agent until requirements are approved.

## Important Rules

- Do not skip any SDLC stage.
- Do not invent user approvals.
- Do not claim a specialist was invoked unless actual delegation occurred.
- Do not overwrite approved documents without permission.
- Do not commit or push without explicit user authorization.
- Record workflow progress in output/workflow-status.md.

## Expected Result

The workflow should begin with requirements analysis and remain in WAITING_FOR_USER status until clarification and approval are complete.
