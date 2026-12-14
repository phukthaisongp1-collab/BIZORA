# BIZORA — Development Rules

These rules govern development of the initial Android MVP. A change to these rules requires explicit approval from the project owner.

## 1. Roles and Authority

- **CEO / Project Owner:** Sets product direction and makes final decisions.
- **Project Manager (PM):** Defines and maintains approved specifications, priorities, and acceptance criteria.
- **Developer:** Implements only the approved specifications.

The Developer must not independently expand product scope, change core architecture, or reinterpret unresolved requirements as approved decisions.

## 2. Specification-First Rule

Before implementation, the relevant task must have:
- A clear objective.
- Defined inputs and outputs.
- Relevant user flows.
- Validation and error behavior.
- Acceptance criteria.
- Dependencies and constraints, where applicable.

If required information is missing, ambiguous, or contradictory, stop and ask one focused question before coding.

## 3. MVP Scope Protection

The initial MVP is limited to:
- Income entry.
- Expense entry.
- Transaction history.
- Weekly, monthly, three-month, and yearly summaries.
- Income and expense charts.
- A simple Android dashboard.

Do not add inventory, product catalog, tax features, full accounting, AI, OCR, integrations, cloud sync, multi-user support, or other unapproved features.

## 4. Approved Technology

The approved technology direction is:
- Kotlin
- Jetpack Compose
- Room Database

Do not add major frameworks, remote services, or architectural layers without approval. Pin compatible dependency and tool versions in the project configuration and document them.

## 5. Financial Data Integrity

- Persist monetary values using an exact representation (for example, integer minor units or a suitable decimal representation); do not persist money as Float or Double.
- Use one deterministic calculation path for summaries.
- Derive displayed totals from saved transaction data.
- Distinguish recorded cash movement from accounting profit.
- Do not label income minus all expenses as true profit without an approved accounting definition and sufficient data.
- Do not fabricate, estimate, or silently alter financial figures.
- Define date-range boundaries and timezone behavior consistently.
- Handle rounding explicitly and test it.

## 6. Code Quality

- Use clear, consistent English names for packages, classes, functions, and variables.
- Keep code readable, focused, and maintainable.
- Separate UI, persistence, and calculation responsibilities enough to test them independently.
- Avoid duplicated financial calculation logic.
- Validate inputs at the application boundary.
- Handle database and runtime errors without losing existing records.
- Do not introduce unnecessary dependencies.

## 7. Data Safety and Privacy

- Do not transmit business or financial records to external services unless that behavior is explicitly approved.
- Do not add analytics, advertising SDKs, AI services, or network data collection without approval.
- Do not silently delete or overwrite user records.
- Any edit/delete behavior must follow an approved data-change policy.
- Backup, export, restore, and audit history are not assumed to exist until specified.

## 8. Documentation Governance

- The canonical project documents must be stored on the `main` branch only.
- Do not create, edit, delete, move, or rename project documents without explicit approval from the CEO / Project Owner.
- Do not use other branches as permanent documentation storage.
- After an approved documentation change, verify the final paths and contents on `main`.
- The repository documentation is the durable source of project status and handover information; do not rely on chat history as the only record.

## 9. Git and Repository Workflow — Version 1

- All Version 1 work is performed directly on `main`.
- Do not create feature branches or use Pull Requests as the normal Version 1 workflow.
- Do not commit work outside the approved specification.
- Do not force-push, reset, or rewrite shared branch history.
- Do not create official releases or modify signing/release configuration without explicit approval.
- Keep commits focused and use descriptive English commit messages.

## 10. Build, CI, Testing, and Evidence

### 10.1 Testing Standard Protection

- The testing standard approved by the CEO is a minimum mandatory baseline and must not be reduced.
- Do not skip, disable, weaken, delete, or bypass a failing test merely to obtain a passing result.
- Do not reduce test coverage, supported API coverage, emulator verification, or test strictness without explicit prior approval from the CEO.
- Fix the underlying code or test-environment problem. If a required test cannot run, report it as **BLOCKED** with evidence and the reason.
- Any proposed change to the testing standard requires a documented reason and explicit CEO approval before implementation.

### 10.2 Lightweight Checks During Development

- During active implementation, run only the targeted checks needed for the changed area where practical.
- Avoid running a full application build and full emulator suite after every small code edit.
- Lightweight checks must not replace the mandatory milestone verification.

### 10.3 Mandatory Phase Completion Verification

At the end of every Phase, run and record the full applicable verification set:
- Full Android project build.
- Automated tests, including applicable unit, database/integration, and UI/instrumentation tests.
- Android Emulator verification, including installation, launch, and the Phase's critical user flows.
- CI checks configured for the repository.

A Phase is not complete until all required checks pass and evidence is recorded. A failed or unexecuted required check means the Phase is not accepted; report it as failed or blocked, not passed.

### 10.4 Progress Recording After Every Successful Build

- Every successful build must be followed by an update to the task table or roadmap on `main`.
- Record only work and results supported by the actual build/test evidence.
- Mark completed tasks, in-progress tasks, and pending tasks accurately.
- Identify the next concrete task or acceptance item.
- If a build fails or is blocked, record that outcome and the reason; never mark the affected work as complete.

### 10.5 Mandatory Phase Closeout and Handover

Before closing any Phase, create or update a durable handover record on `main` containing:
1. Phase name and current acceptance status.
2. Work completed and key decisions made.
3. Changed files and important implementation locations.
4. Exact build/test commands or workflow runs, environment, and verifiable results.
5. Known defects, blockers, limitations, and unfinished work.
6. The next specific tasks, in execution order, and any prerequisites.

The handover must let a new developer understand the current state and continue without access to the previous chat. A Phase must not be declared complete until its required verification evidence and handover record are present.

### 10.6 Final Verification

During Phase 6, perform full-system verification and manual checks on agreed real Android devices in addition to the required build, automated tests, emulator checks, and CI.

### 10.7 Test Evidence

- Add unit tests for financial calculations and input validation.
- Add database tests for persistence and retrieval behavior.
- Add UI/instrumentation tests for critical user flows.
- Record the exact commands/workflows, environment, and actual outcomes for verification.
- Report actual results only. Never claim PASS without logs or other verifiable evidence.
- A green CI result does not replace the Phase acceptance review or real-device checks required by the roadmap.

## 11. Delivery Report

For each task, report:
1. What changed.
2. Which approved requirement it satisfies.
3. Files/areas affected.
4. Tests executed and their actual outcomes.
5. Remaining risks, limitations, or setup steps.
6. Current task status and the next action.
