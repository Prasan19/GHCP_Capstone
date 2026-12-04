
---
name: code-review-verification
description: Coordinate independent code review and comprehensive verification using the Code Review Agent and Verification Agent. Use after implementation is complete.
disable-model-invocation: true
---

# Code Review and Verification Skill

## Objective

Coordinate code review and verification through the SDLC Orchestrator.

## Prerequisites

Before starting:

1. Read output/requirements.md.
2. Read output/architecture.md.
3. Read output/impl-plan.md.
4. Read output/implementation-summary.md.
5. Inspect the actual application source code.
6. Confirm implementation authorization and completion.
7. Check output/workflow-status.md.

If required documents are missing or implementation is incomplete, stop and report the issue.

## Step 1 – Code Review

Delegate to Code Review Agent using native Copilot subagent delegation.

Provide:
- Approved requirements
- Approved architecture
- Implementation plan
- Implementation summary
- Actual source code and test files

Ask the agent to review all seven areas:

1. Correctness
2. Security
3. Error Handling
4. Test Coverage
5. Code Clarity
6. DRY Principle
7. Dependency Safety

Expected output:

output/code-review.md

Wait for the actual subagent result.

Inspect the generated review report.

## Step 2 – Handle Review Findings

If Critical or Major findings exist:

1. Present the findings to the user.
2. Stop verification until blocking issues are addressed.
3. Delegate corrections to Implementation Agent after authorization.
4. Inspect the updated source code.
5. Delegate a fresh independent review to Code Review Agent.

Repeat until blocking findings are resolved.

Do not hide or downgrade serious findings.

## Step 3 – Human Review Approval

Present:
- Review status
- Findings by severity
- Files affected
- Recommended corrections
- Remaining risks

Wait for explicit human acceptance before verification.

## Step 4 – Verification

Delegate to Verification Agent using native Copilot subagent delegation.

Provide:
- Approved requirements
- Approved architecture
- Implementation summary
- Code review report
- Actual source code
- Existing tests

Ask the agent to generate and execute relevant tests.

Verify these categories:

### Unit Tests
Check individual functions and components.

### Integration Tests
Check interactions between application components.

### Positive Scenarios
Verify valid inputs and expected successful behavior.

### Negative Scenarios
Verify invalid inputs and expected error handling.

### Not Found Scenarios
Verify missing resources and appropriate responses.

### Missing-Field Scenarios
Verify required fields and validation behavior.

### Boundary Scenarios
Verify minimum, maximum and edge-case values.

### Documentation Quality
Verify the required output documents are complete, consistent and understandable.

Expected output:

output/verification-report.md

Wait for the actual subagent result.

## Step 5 – Inspect Verification Evidence

Check:

- Test files created or updated
- Actual test execution results
- Passed test count
- Failed test count
- Skipped test count
- Error messages
- Unexecuted tests
- Documentation quality findings

Never report a test as passed without execution evidence.

## Step 6 – Handle Verification Failures

If verification fails:

1. Identify the failing tests.
2. Report the failure to the user.
3. Delegate the relevant corrections to Implementation Agent after authorization.
4. Request a fresh code review if the source code changed.
5. Repeat affected tests.
6. Run regression tests where appropriate.
7. Update the verification report.

Do not proceed to PR preparation while unresolved blocking failures remain.

## Step 7 – Update Workflow Status

Update output/workflow-status.md with:

- Code review status
- Review findings
- Review approval
- Verification status
- Passed tests
- Failed tests
- Skipped tests
- Remaining limitations
- Deliverable paths
- Pending approvals

## Restrictions

- Do not modify application code as the Code Review Agent.
- Do not fabricate test results.
- Do not skip Critical or Major findings.
- Do not claim verification passed without evidence.
- Do not commit or push without explicit permission.
- Do not start Pull Request Agent until verification is accepted.

## Expected Result

The workflow produces:

- output/code-review.md
- output/verification-report.md
- Verified implementation with documented test evidence
