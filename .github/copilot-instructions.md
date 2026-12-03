
# SDLC Agent Project – Global Instructions

## 1. Project Objective
Build an Agentic SDLC Pipeline for Automated Documentation Sync using GitHub Copilot capabilities.

The complete SDLC workflow must be coordinated by one central agent named SDLC Orchestrator.

## 2. Orchestration Rules
- The SDLC Orchestrator is the single entry point for the complete workflow.
- Specialist agents must perform only their assigned responsibilities.
- The Orchestrator must delegate tasks to the appropriate specialist agents.
- Pass relevant outputs from one agent to the next.
- Maintain the correct execution order.
- Never silently skip a workflow stage.
- Track the status of every stage.
- If an agent fails, report the issue and stop dependent stages.
- Do not claim a task is completed without checking its output.

## 3. SDLC Workflow

Follow these eight stages in order:

1. Requirements Analysis
2. Architecture Design
3. Design Review
4. Implementation Planning
5. Implementation
6. Code Review
7. Verification
8. Pull Request Creation

## 4. Human-in-the-Loop Rules
- Ask the user clarification questions when requirements are incomplete.
- Obtain user approval before finalizing requirements.
- Obtain approval before accepting the architecture.
- Obtain approval before starting implementation.
- Present code review findings for human review.
- Obtain approval before creating or publishing a Pull Request.
- Never perform irreversible GitHub operations without explicit user approval.

## 5. Documentation Rules

Store generated documentation in the output directory.

Use these filenames:

- requirements.md
- architecture.md
- design-review.md
- impl-plan.md

Additional documentation:
- CHANGELOG.md
- README.md
- PR description

Documentation must be clear, structured and consistent with the approved requirements.

Do not invent missing requirements or acceptance criteria.

Clearly identify assumptions, unresolved questions and out-of-scope items.

## 6. Implementation Rules
- Follow the approved architecture and implementation plan.
- Implement tasks in dependency order.
- Write clean, readable and maintainable code.
- Avoid unnecessary complexity.
- Handle errors gracefully.
- Validate user inputs.
- Never expose API keys, passwords or sensitive information.
- Add tests for implemented functionality.

## 7. Code Review Rules

Review the implementation for:

- Correctness
- Security
- Error handling
- Test coverage
- Code clarity
- DRY principles
- Dependency safety

Report issues with severity and recommended corrections.

## 8. Verification Rules
- Run relevant unit tests.
- Run integration tests where applicable.
- Verify expected output files.
- Check document completeness and quality.
- Report actual test results.
- Do not claim tests passed unless they were executed successfully.

## 9. Git and Pull Request Rules
- Use meaningful branch names.
- Use clear commit messages.
- Never overwrite user changes without permission.
- Generate a changelog entry.
- Generate a complete Pull Request description.
- Include test evidence and known limitations.
- Include a reviewer checklist.
- Ask for approval before publishing the PR.

## 10. Communication Rules
- Explain each stage clearly.
- Report the current stage and its status.
- Ask only necessary clarification questions.
- Do not move forward when a blocking issue exists.
- Keep the user informed about important decisions.

## 11. Final Objective

Deliver a complete, verified and review-ready SDLC implementation through GitHub Copilot.

The SDLC Orchestrator must coordinate all specialist agents and maintain control over the complete lifecycle.
