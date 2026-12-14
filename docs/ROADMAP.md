# BIZORA — Product Roadmap

This roadmap describes the planned sequence for the first Android MVP. A milestone is not complete until its acceptance criteria are met and verified. Scope changes require approval.

## Phase 0 — Project Foundation and Governance

**Status:** In progress

### Work
- Establish project overview, development rules, and roadmap.
- Confirm Android as the first platform.
- Confirm Kotlin, Jetpack Compose, and Room as the approved technology direction.
- Establish branch and Pull Request workflow.

### Acceptance criteria
- Project purpose and MVP boundaries are documented.
- Development authority and repository rules are documented.
- Roadmap and open decisions are visible to the team.

## Phase 1 — Requirements and Technical Design

**Status:** Planned

### Work
- Define income and expense transaction fields.
- Define input validation and edit/delete behavior.
- Define date, timezone, and reporting-period boundaries.
- Define money representation, rounding, and calculation rules.
- Define local database entities and data access.
- Define dashboard and transaction screen flows.
- Confirm Android SDK and dependency versions.

### Acceptance criteria
- Approved transaction specification exists.
- Approved data model and calculation specification exist.
- Key UI flows and empty/error states are documented.
- No unresolved decision blocks implementation.

## Phase 2 — Android Application Foundation

**Status:** Planned

### Work
- Create the Android project and Gradle configuration.
- Configure Kotlin and Jetpack Compose.
- Configure Room.
- Establish package structure and app navigation.
- Add baseline build and test configuration.

### Acceptance criteria
- Project builds successfully.
- App launches on an Android emulator or device.
- Room database can be initialized.
- Baseline tests pass.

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

## Phase 6 — Verification and Trial Build

**Status:** Planned

### Work
- Run unit, database, and UI tests.
- Perform manual checks on real Android devices.
- Fix release-blocking defects.
- Prepare an internal trial APK and usage notes, subject to approved distribution settings.

### Acceptance criteria
- Build and relevant tests complete with recorded evidence.
- Critical flows work on the agreed Android versions/devices.
- Known limitations are documented.
- Trial build is identified as a test build, not an official release.

## Later — Only After MVP Feedback and Approval

Potential future work may be evaluated after real usage:
- Backup/export and restore.
- Better transaction categorization.
- Inventory and cost-of-goods-sold workflows.
- Accounting-grade profit reporting.
- AI explanations based on verified records.

These are not part of the current MVP and must not be implemented without a separate approved specification.
