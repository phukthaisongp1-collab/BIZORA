# BIZORA — Product Roadmap

This roadmap describes the planned sequence for the first Android MVP. A milestone is not complete until its acceptance criteria are met and verified. Scope changes require approval.

## Version 1 Repository Workflow

- All Version 1 development is performed directly on `main`.
- Do not create feature branches or use Pull Requests as the normal workflow.
- Project documentation and progress records are maintained on `main` only.
- Do not force-push, reset, or rewrite shared history.

## Progress and Handover Policy

- After every successful build, update this roadmap or the task-status table on `main` with the verified progress.
- Record completed, in-progress, and pending work separately, and identify the next concrete task.
- Record the build result and link or identify its verifiable evidence; do not mark work complete based only on an assumption.
- At the close of every Phase, record the work completed, changed files/locations, decisions, build/test evidence, remaining defects or blockers, and ordered next steps.
- The handover record must allow another developer to continue without depending on previous chat history.
- A Phase is not closed until required verification and its handover record are complete.

## Verification Policy for Every Phase

- During implementation, use targeted lightweight checks for changed areas; do not run a full build and full emulator suite after every small edit.
- At the end of each Phase, run and record the full applicable Android build, automated test suite, CI checks, and Android Emulator verification.
- Emulator verification must include installation, launch, and the Phase's critical user flows.
- Do not skip or weaken required tests to make a Phase pass. Fix the cause or report the check as BLOCKED.
- Phase 6 additionally requires full-system verification and manual checks on agreed real Android devices.
- Testing requirements are a protected minimum standard. They may not be reduced without explicit CEO approval.

## Phase Status

| Phase | Name | Status | Next action |
|---|---|---|---|
| 0 | Project Foundation and Governance | Deliverables complete; acceptance BLOCKED | Required Android build, automated tests, CI, and emulator evidence cannot run until the Android project/build configuration exists; see `docs/PHASE_0_HANDOVER.md` |
| 1 | Requirements and Technical Design | Design deliverables complete; acceptance BLOCKED | Required Android build, automated tests, CI, and Emulator verification cannot run until the Android project exists; see `docs/PHASE_1_SPECIFICATION.md` and `docs/PHASE_1_HANDOVER.md` |
| 2 | Android Application Foundation | Foundation implementation committed; acceptance BLOCKED pending full verification | Review the Phase 2 CI run and complete any required fixes; see `docs/PHASE_2_HANDOVER.md` |
| 3 | Income and Expense Recording | Planned | Implement approved income and expense flows |
| 4 | Transaction History | Planned | Implement history based on approved transaction specification |
| 5 | Dashboard, Summaries, and Charts | Planned | Implement period summaries and charts |
| 6 | Verification and Trial Build | Planned | Execute full-system verification and prepare an approved trial build |

## Phase 0 — Project Foundation and Governance

**Status:** Deliverables complete; phase acceptance BLOCKED pending mandatory verification.

### Work
- Establish project overview, development rules, and roadmap.
- Confirm Android as the first platform.
- Confirm Kotlin, Jetpack Compose, and Room as the approved technology direction.
- Establish the Version 1 main-only workflow.
- Establish documentation governance and the minimum testing / verification policy.
- Establish mandatory build-progress updates and phase handover records.

### Acceptance criteria
- Project purpose and MVP boundaries are documented.
- Development authority and repository rules are documented.
- Canonical project documents are stored on `main` only.
- Roadmap and open decisions are visible to the team.
- Build, CI, automated testing, emulator, and phase-completion verification expectations are documented.
- Every successful build has a corresponding progress update.
- Every closed Phase has a durable handover record on `main`.

### Phase 0 Verification Result
- Documentation and governance deliverables are present on `main`.
- The repository currently has no Android project files or Gradle wrapper; checks for `settings.gradle.kts`, `build.gradle.kts`, `gradlew`, and `app/build.gradle.kts` returned GitHub 404 Not Found.
- No CI workflow file was found at `.github/workflows/ci.yml`, and no push-triggered workflow run was returned for the latest documentation commit.
- Full Android build, automated application tests, CI validation, and Emulator installation/launch checks therefore remain **BLOCKED / NOT RUN**. They are not marked PASS and have not been waived.
- See `docs/PHASE_0_HANDOVER.md` for evidence and the exact continuation steps.

## Phase 1 — Requirements and Technical Design

**Status:** Design deliverables complete; formal acceptance BLOCKED pending mandatory verification.

### Work
- Define income and expense transaction fields.
- Define input validation and edit/delete behavior.
- Define date, timezone, and reporting-period boundaries.
- Define money representation, rounding, and calculation rules.
- Define local database entities and data access.
- Define dashboard and transaction screen flows.
- Confirm Android SDK and dependency versions.
- See `docs/PHASE_1_SPECIFICATION.md` for the complete approved baseline.

### Verification result
- Specification and handover records are present on `main`.
- Android build, automated tests, CI, and Emulator verification remain BLOCKED / NOT RUN because no Android project or CI workflow exists. No verification requirement has been waived.
- See `docs/PHASE_1_HANDOVER.md` for details and ordered next steps.

### Acceptance criteria
- Approved transaction specification exists.
- Approved data model and calculation specification exist.
- Key UI flows and empty/error states are documented.
- No unresolved decision blocks implementation.
- Phase-end full verification is completed and recorded.
- Phase handover record is complete.

## Phase 2 — Android Application Foundation

**Status:** Foundation implementation committed; formal acceptance BLOCKED pending full Build, automated tests, and Emulator verification.

### Work
- Create the Android project and Gradle configuration.
- Configure Kotlin and Jetpack Compose.
- Configure Room.
- Establish package structure and app navigation.
- Add baseline build and test configuration.

### Implementation and verification status
- Android application foundation, Gradle Wrapper, Compose entry screen, Room v1 schema model, DAO, application database provider, unit-test setup, and instrumentation tests have been committed to `main`.
- The toolchain baseline uses AGP 9.4.1, Kotlin 2.5.0, Gradle 9.6.0, JDK 17, compileSdk 37.2 (minorApiLevel 2), targetSdk 36, minSdk 26, Compose BOM 2026.12.00, Room 2.8.5, and KSP 2.3.10.
- Workflow run #1 (`49289625866`) failed because setup-android requested the obsolete `tools` package. Workflow run #2 (`49289824319`) failed because the SDK package identifier was incorrect; `platforms;android-37.0` fixed SDK setup. Workflow run #3 (`49290054766`) reached Gradle but failed AAR metadata validation because Compose 1.13.1 requires API 37.1 or later while the project compiled against 37.0. The project and workflow now target API 37.2 (`minorApiLevel = 2`); targetSdk remains 36. A follow-up run is required. No automated test or Emulator PASS has been recorded.
- Full Build, automated tests, and Emulator verification must be confirmed from the follow-up workflow run. Do not treat the committed implementation as accepted before those results are verified.
- See `docs/PHASE_2_HANDOVER.md` for changed files, exact commands, environment constraints, and next steps.

### Acceptance criteria
- Project builds successfully.
- App installs and launches on the agreed Android Emulator configuration.
- Room database can be initialized.
- Baseline tests pass.
- Phase-end full verification is completed and recorded.
- Phase handover record is complete.

## Phase 3 — Income and Expense Recording

**Status:** Planned

### Work
- Build income entry.
- Build expense entry.
- Validate and persist records.
- Show save success and actionable error states.

### Acceptance criteria
- Valid income and expense records can be saved.
- Invalid values are rejected safely.
- Saved records remain available after app restart.
- Automated tests cover validation and persistence.
- Phase-end full verification is completed and recorded.
- Phase handover record is complete.

## Phase 4 — Transaction History

**Status:** Planned

### Work
- List saved transactions.
- Show transaction type, date, amount, and approved description fields.
- Add filtering or sorting only as defined in the approved specification.

### Acceptance criteria
- All saved records can be reviewed.
- Displayed records match persisted data.
- Empty and error states are handled.
- Phase-end full verification is completed and recorded.
- Phase handover record is complete.

## Phase 5 — Dashboard, Summaries, and Charts

**Status:** Planned

### Work
- Build a concise dashboard.
- Calculate income and expense totals.
- Support weekly, monthly, three-month, and yearly reporting periods.
- Display income and expense charts.
- Label net recorded cash movement accurately; do not misrepresent it as accounting profit.

### Acceptance criteria
- Totals reconcile with the transactions included in each period.
- Period boundaries are covered by tests.
- Charts use the same calculation source as summary totals.
- Empty periods display correctly.
- Phase-end full verification is completed and recorded.
- Phase handover record is complete.

## Phase 6 — Verification and Trial Build

**Status:** Planned

### Work
- Run full unit, database, integration, and UI/instrumentation test suites as applicable.
- Perform Android Emulator verification.
- Perform manual checks on agreed real Android devices.
- Fix release-blocking defects.
- Prepare an internal trial APK and usage notes, subject to approved distribution settings.

### Acceptance criteria
- Full build and all required tests complete with recorded evidence.
- Emulator installation, launch, and critical flows pass.
- Critical flows work on the agreed Android versions/devices.
- Known limitations are documented.
- Trial build is identified as a test build, not an official release.
- Final handover record is complete.

## Later — Only After MVP Feedback and Approval

Potential future work may be evaluated after real usage:
- Backup/export and restore.
- Better transaction categorization.
- Inventory and cost-of-goods-sold workflows.
- Accounting-grade profit reporting.
- AI explanations based on verified records.

These are not part of the current MVP and must not be implemented without a separate approved specification.
