
---
name: pr-preparation
description: Prepare a complete Pull Request, changelog entry, test evidence and reviewer checklist using the Pull Request Agent after successful SDLC verification.
disable-model-invocation: true
---

# Pull Request Preparation Skill

## Objective

Coordinate Pull Request preparation through the SDLC Orchestrator.

## Prerequisites

Before starting:

1. Read output/requirements.md.
2. Read output/architecture.md.
3. Read output/design-review.md.
4. Read output/impl-plan.md.
5. Read output/implementation-summary.md.
6. Read output/code-review.md.
7. Read output/verification-report.md.
8. Inspect output/workflow-status.md.
9. Inspect the actual Git repository status and changes.

Confirm:
- Requirements are approved.
- Architecture is approved.
- Design review is accepted.
- Implementation is complete.
- Code review is accepted.
- Verification has PASSED or has explicitly accepted limitations.
- No unresolved blocking issues remain.

If any prerequisite is missing, stop and report it.

## Step 1 – Delegate Pull Request Preparation

Delegate to Pull Request Agent using native Copilot subagent delegation.

Provide:
- Approved SDLC documents
- Implementation summary
- Code review report
- Verification report
- Actual Git status
- Actual Git diff
- Existing changelog, if available

Ask the agent to prepare:

1. CHANGELOG.md
2. output/pr-description.md

Wait for the actual subagent result.

## Step 2 – Validate Changelog

Inspect CHANGELOG.md.

Check:
- Changes reflect actual implementation.
- New features are documented.
- Bug fixes are documented.
- Relevant modifications are included.
- No unsupported claims are included.

Do not invent release versions or dates.

## Step 3 – Validate Pull Request Description

Inspect output/pr-description.md.

It must contain all five required sections:

### Summary
A two-to-three-sentence overview of what was built and why.

### Changes Made
A bulleted list of added and modified files with reasons.

### Test Evidence
Actual test execution output or verified CI results.

### Known Limitations
Known limitations, unresolved issues and out-of-scope items.

### Reviewer Checklist
A checklist reviewers can complete before approving.

Do not fabricate test evidence, file changes or CI links.

## Step 4 – Human Review

Present the following to the user:

- Proposed changelog
- Pull Request description
- Files included in the changes
- Test evidence
- Known limitations
- Reviewer checklist

Ask the user to review the proposed PR.

Wait for explicit approval before publication.

## Step 5 – Pull Request Publication

After explicit publication approval:

1. Check the current Git branch.
2. Check the configured remote.
3. Confirm that the intended repository is correct.
4. Check the available GitHub integration or GitHub CLI.
5. Confirm the intended target branch.
6. Publish the PR only if the required integration and permissions are available.
7. Capture the actual Pull Request URL and publication result.

If publication is unavailable:
- Do not claim that the PR was created.
- Explain the missing integration or permission.
- Keep the PR description ready for manual publication.

Expected output after an attempted publication:

output/pr-publication-report.md

## Step 6 – Update Workflow Status

Update output/workflow-status.md with:

- PR preparation status
- Changelog status
- PR description status
- Publication status
- Actual PR URL, if created
- Publication errors, if any
- Final workflow status

## Restrictions

- Never publish without explicit user approval.
- Never merge automatically.
- Never push or commit without explicit authorization.
- Never invent GitHub URLs.
- Never fabricate CI results.
- Never include secrets in PR descriptions.
- Do not modify unrelated files.
- Do not claim successful publication without actual confirmation.

## Expected Result

The workflow produces:

- CHANGELOG.md
- output/pr-description.md
- output/pr-publication-report.md, when publication is attempted

The Pull Request must contain all five required sections.
