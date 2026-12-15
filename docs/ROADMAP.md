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
| 2 | Android Application Foundation | **ACCEPTED** — Debug Build, JVM Unit Tests, and API 36 Android Emulator instrumentation all PASS on run #6 | Proceed to Phase 3 — Income and Expense Recording; see `docs/PHASE_2_HANDOVER.md` |
| 3 | Income and Expense Recording | **ACCEPTED** — Run #8 full Build, JVM tests, and Android Emulator instrumentation PASS | Proceed to Phase 4 — Transaction History; see `docs/PHASE_3_HANDOVER.md` |
| 4 | Transaction History | **ACCEPTED** — final commit passed Build, JVM tests, and API 36 Android Emulator instrumentation in run #14 | Proceed to Phase 5 — Dashboard, Summaries, and Charts; see `docs/PHASE_4_HANDOVER.md` |
| 5 | Dashboard, Summaries, and Charts | **ACCEPTED** — final implementation commit passed full Build, JVM tests, and Android Emulator instrumentation in run #22; handover recorded | Proceed to Phase 6 — Verification and Trial Build; see `docs/PHASE_5_HANDOVER.md` |
| 6 | Verification and Trial Build | **ACCEPTED WITH CEO-APPROVED MANUAL-TEST SCOPE EXCEPTION** — automated Build/JVM/API 36 Emulator evidence passed; owner-reported TECNO LK7 / TECNO POVA 8 Pro 5G (Android 16) checks passed for install/launch, income/expense save, history/order, edit, delete, and Dashboard. Remaining physical-device period/chart/empty-state/restart checks were explicitly waived for this closeout and are not marked passed | Phase 6 closed; see `docs/PHASE_6_HANDOVER.md` for evidence, exception, and residual risk |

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
- Workflow runs #1–#3 exposed and fixed SDK setup and compile SDK configuration issues; no Build or test results were claimed from those failed preflight attempts.
- Workflow run #4 (`49290444905`, commit `e62ba97d57cee70f2a136c41f10c7c2431e42753`): SDK setup, API 37.2 installation, Debug Build, and JVM Unit Tests passed; Emulator startup failed because Linux hardware acceleration was unavailable and the emulator rejected software CPU emulation without `ANDROID_I_WANT_MY_TCG=yes`.
- Workflow correction commit `b18ad2c675504a766688d9b030cf747de34b746d` enabled `ANDROID_I_WANT_MY_TCG=yes`. Run #5 showed that software emulation allowed the emulator process to start, but ADB shell property queries remained unresponsive and Gradle reported `Unknown API Level` / `ShellCommandUnresponsiveException`; instrumentation did not pass.
- Workflow correction commit `e75646a4ca97dfcef7f9207eb9fb117b330ce059` enables KVM device permissions on the Linux runner, verifies `/dev/kvm`, and explicitly allows hardware acceleration for the Emulator. No tests, API levels, or acceptance requirements were reduced.
- Workflow run #6 (`49297569077`, tested commit `e75646a4ca97dfcef7f9207eb9fb117b330ce059`): **SUCCESS**. Debug Build and JVM Unit Tests passed; `/dev/kvm` was available; API 36 Google APIs x86_64 Pixel 6 Emulator booted successfully; `connectedDebugAndroidTest` completed with `BUILD SUCCESSFUL` and tests ran on `test(AVD) - 16`. Evidence artifact ID `16756925607` contains the APK and test evidence. Phase 2 acceptance is **ACCEPTED**.
- Phase 2 is closed. The next action is Phase 3 — Income and Expense Recording — under the approved Phase 1 specification.
- See `docs/PHASE_2_HANDOVER.md` for changed files, exact commands, environment constraints, and next steps.

### Acceptance criteria
- Project builds successfully.
- App installs and launches on the agreed Android Emulator configuration.
- Room database can be initialized.
- Baseline tests pass.
- Phase-end full verification is completed and recorded.
- Phase handover record is complete.

## Phase 3 — Income and Expense Recording

**Status:** **ACCEPTED** — implementation and full phase-end verification completed on the latest commit.

### Work
- Build income entry.
- Build expense entry.
- Validate and persist records.
- Show save success and actionable error states.

### Implementation and verification status
- Commit 9b34e498a5ae3653ec7ff6f3813b130f34e656b1 adds the income/expense entry screens, exact THB-to-satang validation, Bangkok-date default and date selection, Room repository persistence, save-in-progress guarding, and success/error feedback.
- Added unit tests for exact decimal parsing, malformed/negative/zero/overflow values, description validation, and note normalization.
- Added Room instrumentation coverage for repository persistence and normalized transaction fields; expanded UI instrumentation to save income, save expense, and reject invalid input without inserting a row.
- Updated the Phase Verification workflow push paths so app, Gradle, and workflow changes trigger the same full verification suite. Test scope and emulator configuration were not reduced.
- GitHub Actions run #7 (49404916971, tested commit 9b34e498a5ae3653ec7ff6f3813b130f34e656b1): **SUCCESS**. Debug Build, JVM Unit Tests, SDK setup, KVM setup, Android Emulator instrumentation, and evidence artifact upload all completed successfully.
- Follow-up commit `5df893a198dfb7924bc533bf698de7a573d2fc52` extracts the `Asia/Bangkok` business-date provider and adds a test for the Bangkok midnight boundary.
- GitHub Actions run #8 (`49405496827`, tested commit `5df893a198dfb7924bc533bf698de7a573d2fc52`): **SUCCESS**. Debug Build, JVM Unit Tests, Android SDK setup, KVM setup, Android Emulator instrumentation, and evidence artifact upload all completed successfully.
- The emulator instrumentation suite verified app launch and income/expense entry flows, valid income and expense persistence, and rejection of invalid amount without creating a database row. Room instrumentation verified CRUD DAO behavior, ordering, date-range query, normalized repository persistence, and persistence after database reopen.
- Evidence artifact ID `16816325525` (`13,111,554` bytes), expires `2026-12-28T22:15:47Z`; SHA-256 `ebd1dd43033e4006a50dc27dd5a85fffe79be496940946988ff5bf2bbed218d1`.
- Run URL: https://github.com/phukthaisongp1-collab/BIZORA/actions/runs/49405496827
- Phase 3 acceptance: **ACCEPTED**. See `docs/PHASE_3_HANDOVER.md` for exact files, verification commands, evidence, limitations, and Phase 4 handoff.

### Acceptance criteria
- Valid income and expense records can be saved.
- Invalid values are rejected safely.
- Saved records remain available after app restart.
- Automated tests cover validation and persistence.
- Phase-end full verification is completed and recorded.
- Phase handover record is complete.

## Phase 4 — Transaction History

**Status:** **ACCEPTED** — approved history, edit, and permanent-delete scope implemented and verified.

### Work
- Add a newest-first transaction history backed by the existing Room Flow.
- Display transaction type, amount, date, and description; handle empty and error states.
- Open existing records in a prefilled edit form and validate edits using the approved input rules.
- Preserve `createdAt` and advance `updatedAt` when editing.
- Permanently delete only after explicit user confirmation; cancellation leaves the record unchanged.
- Add UI/instrumentation and Room/repository tests for history, ordering, editing, timestamp behavior, confirmation, deletion, and empty state.

### Implementation and verification status
- Changes were committed directly to `main`; no branch or PR was created.
- Final implementation commit: `ecc14ba39e0192eddb8318428babac8c7a50f580`.
- GitHub Actions run #14 (`49409056767`, tested commit `ecc14ba39e0192eddb8318428babac8c7a50f580`): **SUCCESS**.
- Debug Build and JVM Unit Tests passed; KVM setup and Android Emulator instrumentation passed; evidence upload completed successfully.
- Evidence artifact ID `16817317885`, SHA-256 `202f62f92bd7066b8fc21f91096b1e1ff599b779c7af0ca19c9d6ce2f09c0abc`; expires `2026-12-28T22:38:15Z`.
- Run URL: https://github.com/phukthaisongp1-collab/BIZORA/actions/runs/49409056767
- Phase 4 handover: `docs/PHASE_4_HANDOVER.md`.
- No manual physical Android-device test is claimed; that remains part of Phase 6.
- Phase 4 acceptance: **ACCEPTED**. Next: Phase 5 — Dashboard, Summaries, and Charts.

## Phase 5 — Dashboard, Summaries, and Charts

**Status:** **IMPLEMENTATION AND FULL CI VERIFICATION PASSED; PHASE CLOSEOUT PENDING HANDOVER.**

### Work
- Build a concise dashboard.
- Calculate income and expense totals.
- Support daily, weekly, monthly, three-month, and yearly reporting periods.
- Display income and expense charts.
- Label net recorded cash movement accurately; do not misrepresent it as accounting profit.

### Implementation and verification progress
- Added deterministic summary calculation in `app/src/main/java/com/bizora/app/domain/summary/TransactionSummary.kt`, using `Long` satang totals and checked arithmetic (`Math.addExact` / `Math.subtractExact`).
- Added daily, ISO Monday–Sunday weekly, monthly, selected month plus two preceding months, and yearly ranges, all using inclusive-start / exclusive-end Epoch Day boundaries.
- Added unit coverage for aggregation, empty periods, negative net movement, date boundaries, year/month transitions, leap years, chart-bucket reconciliation, and overflow.
- Added the Dashboard with today's income, expense, net recorded cash movement, and latest five transactions; added selectable period summaries and income/expense chart bars.
- Added UI/instrumentation coverage for daily dashboard totals, three-month totals/chart, and empty summary state.
- Improved period navigation to avoid date drift and arranged period selectors in multiple rows so all choices remain visible on narrow screens.
- GitHub Actions run #15 (`49429584190`, tested commit `b80a3f09ab03e4b7d56de2ef6355a5cdfa5f8229`): **SUCCESS**. Build, JVM Unit Tests, KVM setup, Android Emulator instrumentation, and evidence upload all passed. This run tested an earlier Phase 5 implementation snapshot.
- Final Phase 5 implementation commit: `409c9c1ee0befa18b9f38657d98022213a7773f3`.
- GitHub Actions run #22 (`49429983382`, tested exact final implementation commit above): **SUCCESS**. Debug Build, JVM Unit Tests, Android SDK setup, KVM setup, Android Emulator instrumentation, and evidence artifact upload all completed successfully.
- Final verification artifact ID `16830080001`, SHA-256 `9a6db6b197ae29649214b315b9bd223a4a1f7b1ae5f9ea07380fd7b5bf2a5c03`; expires `2026-12-29T00:38:21Z`.
- Run URL: https://github.com/phukthaisongp1-collab/BIZORA/actions/runs/49429983382
- Phase 5 handover has not yet been created; formal Phase 5 closure remains pending the handover record. No physical-device testing is claimed; that is part of Phase 6.

### Acceptance criteria
- Totals reconcile with the transactions included in each period.
- Period boundaries are covered by tests.
- Charts use the same calculation source as summary totals.
- Empty periods display correctly.
- Phase-end full verification is completed and recorded.
- Phase handover record is complete.

## Phase 6 — Verification and Trial Build

**Status:** **ACCEPTED WITH CEO-APPROVED MANUAL-TEST SCOPE EXCEPTION** — automated verification passed and owner-reported critical-flow checks passed on TECNO LK7 / TECNO POVA 8 Pro 5G (Android 16). Remaining physical-device checks for reporting-period selectors, charts/empty states, and manual restart persistence were explicitly waived for this closeout and remain unverified. See `docs/PHASE_6_HANDOVER.md`.

### Phase 6 evaluation and progress

- This phase is verification and trial-build work only; it does not authorize new MVP features.
- Candidate implementation revision: `409c9c1ee0befa18b9f38657d98022213a7773f3`.
- GitHub Actions run #22 (`49429983382`) tested that exact candidate revision and completed **SUCCESS**: Debug Build, JVM Unit Tests, KVM setup, Android Emulator instrumentation, and evidence artifact upload all passed.
- The run #22 evidence archive (artifact ID `16830080001`) was downloaded and inspected. The archived JVM XML reports **17 tests, 0 failures, 0 errors, 0 skipped**: amount/input validation (7), transaction type (1), and summary calculation/period logic (9).
- The archived Android Emulator XML reports **17 instrumentation tests, 0 failures, 0 errors, 0 skipped**: MainActivity UI flows (11) and Room/Repository tests (6), on the API 36 Emulator.
- Verified critical automated flows include app launch, valid income/expense save, invalid amount rejection, newest-first history, edit and timestamp behavior, confirmed delete/cancel, database reopen persistence, dashboard totals, three-month summary/chart, and empty summary state.
- Reviewed the app manifest and Gradle configuration: package `com.bizora.app`, versionName `1.0.0`, versionCode `1`, minSdk `26`, targetSdk `36`, debug build type in the delivered APK. Manifest sets `allowBackup=false` and declares no Internet permission.
- Candidate debug APK was extracted from the successful CI evidence archive and prepared as `BIZORA-1.0.0-debug-trial.apk` for internal manual trial only. Size: `13,398,194` bytes. SHA-256: `f257f7a1713834f6dfccc40e53f10864ffa52b1b70614b03c3deb30dd6d487f2`.
- This is a **debug/test APK**, not a release-signed or official APK. No keystore, signing, release workflow, or Play distribution settings were changed.
- Reviewed the existing Room v1 schema export and database tests; database reopen persistence, CRUD, ordering, and date-range behavior are covered. No schema change was made in Phase 5.
- The repository owner has not yet specified or confirmed a physical Android device model or Android version. No manual physical-device test is claimed. Emulator evidence does not substitute for this required step.

### Closeout result

- Phase 6 handover recorded in `docs/PHASE_6_HANDOVER.md`.
- Automated Build, 17 JVM tests, and 17 API 36 Emulator instrumentation tests passed on candidate commit `409c9c1ee0befa18b9f38657d98022213a7773f3` (run #22, `49429983382`).
- Owner-reported physical-device checks passed for install/launch, income/expense save, history ordering, edit, delete, and Dashboard totals on TECNO LK7 / TECNO POVA 8 Pro 5G, Android 16.
- The owner explicitly approved closing the phase without manually testing every reporting-period selector, all charts/empty states, or manual persistence after app restart. These checks remain unverified on the physical device; they are not recorded as PASS.
- This is a phase-specific approved exception and does not reduce the testing minimum for future phases.

### Acceptance criteria

- Full build and all required automated tests complete with recorded evidence.
- Emulator installation, launch, and critical flows pass.
- Critical flows work on the owner-approved real Android device(s), with device model and Android version recorded.
- Known limitations are documented, including local-only storage and no backup/export/restore.
- Trial build is identified as a test build, not an official release.
- Distribution and signing remain within explicitly approved settings.
- Final handover record is complete.

## Post-Phase 6 — Launcher App Icon Update

**Status: IMPLEMENTED AND VERIFIED — CI SUCCESS**

- Added the BIZORA launcher icon asset and connected it through the Android application manifest.
- Commit: `17853bace3309df8baef6010120318b3f63ead80`.
- GitHub Actions run #23 (`49466052187`), tested exact commit above: **SUCCESS**.
- Debug Build, JVM Unit Tests, Android Emulator instrumentation, and evidence artifact upload all passed.
- Evidence artifact ID: `16845057155`; SHA-256: `b0fc8630aca2bf959ef9eed63e65df00272832f1e7e200dfd4b917e1ef70bede`; expires `2026-12-29T04:55:27Z`.
- CI run: https://github.com/phukthaisongp1-collab/BIZORA/actions/runs/49466052187
- Physical-device appearance of the new launcher icon has not yet been verified. Install the newly built debug APK on a device to confirm launcher rendering.
- No application feature logic, signing, keystore, release workflow, or official distribution settings were changed.

## Post-MVP — UI Redesign Follow-up (2026-12-16)

**Status: IN PROGRESS — Build and JVM Unit Tests PASS; Android Emulator instrumentation FAILS. Not accepted or closed.**

- Approved scope: redesign existing BIZORA screens while preserving business functions, Room data, calculations, and validation; no new business features.
- UI commits on `main`: `8656df5619c0ea105a7f4c1ba1db70705e4cf640` (Dashboard), `5ad89557643f8fa7b5334d748dfd27fce45d4806` (Summaries and History), `497fb4d6af9cf535afe7f58570c28a0ca83dd0a6` (transaction forms), and `af9acfb54a00952584cbda9d652efdebaa0006b6` (hide keyboard before validation/save).
- CI run #30 (`49543206710`) tested exact commit `af9acfb54a00952584cbda9d652efdebaa0006b6`: project validation, SDK setup, Debug Build, and JVM Unit Tests passed; KVM setup and Emulator boot passed; instrumentation ran but failed. Evidence artifact ID: `16881131897`.
- Emulator report: 17 instrumentation tests, 4 failures, 0 errors, 0 skipped. Failures: `savesExpenseTransactionFromEntryScreen` (Compose timeout), `invalidAmountDoesNotCreateTransaction` (expected validation text not displayed), `editingRecordPreservesCreatedAtAndRefreshesHistory` (Compose timeout), and `savesIncomeTransactionFromEntryScreen` (Compose timeout). The other 13 tests passed, including all 6 database tests.
- The keyboard-dismissal change did not resolve these failures. Root cause is not yet established; do not attribute them to the keyboard or weaken tests without further evidence.
- Next action: inspect the four failing test flows and their corresponding logcat/test source, identify the actual UI interaction/state issue, fix it, then rerun full verification. Physical-device status/navigation-bar separation and overall UI appearance on TECNO Android 16 also remain unverified.
- Run URL: https://github.com/phukthaisongp1-collab/BIZORA/actions/runs/49543206710

## Later — Only After MVP Feedback and Approval

Potential future work may be evaluated after real usage:
- Backup/export and restore.
- Better transaction categorization.
- Inventory and cost-of-goods-sold workflows.
- Accounting-grade profit reporting.
- AI explanations based on verified records.

These are not part of the current MVP and must not be implemented without a separate approved specification.

## UI Redesign — Transaction Form Keyboard Handling (2026-12-15)

**Status:** Code and CI verification **PASSED**; physical-device visual verification remains pending.

- Fixed the transaction form layout in `app/src/main/java/com/bizora/app/MainActivity.kt`: the input/date section scrolls independently, while validation feedback and primary actions remain in the bottom area; `imePadding()` adjusts the form for the software keyboard. Existing save validation and persistence behavior were retained.
- Commit: `ec633b8635f39289e694207c1ed0612e007da2f2`.
- GitHub Actions run #31 tested that exact commit: **SUCCESS**. Debug Build, JVM Unit Tests, KVM setup, Android Emulator instrumentation, and evidence upload all completed successfully.
- JVM test evidence: **17 tests, 0 failures, 0 errors, 0 skipped**.
- API 36 Android Emulator evidence: **17 instrumentation tests, 0 failures, 0 errors, 0 skipped**; includes income save, expense save, invalid amount rejection, edit/history, dashboard, summary, and six database/repository tests.
- Run: https://github.com/phukthaisongp1-collab/BIZORA/actions/runs/49622493679
- Evidence artifact ID: `16920565914`; SHA-256 `ff55e6114dd7e196d0fa093d1334ed541798d4fac55a0ebd42209b24f6871d4f`; expires 2026-12-29.
- Remaining: install this verified debug build on the owner's TECNO Android 16 device and inspect the transaction form with the keyboard open, the status/navigation bar separation, and the redesigned screens. Emulator success does not establish physical-device visual acceptance.


## Post-MVP — Net Profit Calculation and Dashboard Line Chart (2026-12-16)

**Status: IMPLEMENTED AND VERIFIED BY CI; physical-device review remains pending.**

- Added a distinct `COST_OF_GOODS` transaction type. Existing historical `EXPENSE` records remain operating expenses and are not automatically reclassified.
- Net profit is calculated as revenue (`INCOME`) minus cost of goods sold (`COST_OF_GOODS`) minus operating expenses (`EXPENSE`). Dashboard total expenses combine cost of goods and operating expenses. Money calculations continue to use integer satang (`Long`).
- Replaced the Dashboard summary-card presentation with a date-based line chart. Revenue, total expenses, and net profit are shown together by default, with legend controls to toggle each series. The chart supports negative values, preset ranges (1 day, 1 week, 1 month, 6 months, 1 year, all), and custom date ranges.
- Updated transaction entry, history/summary calculations, and persistence coverage for the separate cost-of-goods transaction type.
- Final code/test commit: `95998ee76170e733fce625328119bc9aecbe43b7`.
- GitHub Actions run #36 (`49649597714`), tested exact commit above: **SUCCESS**. Debug Build, JVM Unit Tests, KVM setup, API 36 Android Emulator instrumentation, and evidence artifact upload all completed successfully.
- JVM test evidence: **23 tests, 0 failures, 0 errors, 0 skipped** (7 input validation, 1 transaction type, 6 profit chart calculation, 9 summary calculation).
- Android Emulator evidence: **18 instrumentation tests, 0 failures, 0 errors, 0 skipped** (12 MainActivity UI tests and 6 Room/database tests). Coverage includes chart/range controls, COGS entry, persistence across database reopen, history/edit/delete, and summaries.
- Run URL: https://github.com/phukthaisongp1-collab/BIZORA/actions/runs/49649597714
- Evidence artifact ID: `16932385364`; SHA-256 `640ceadd63d15f2aed7beb96e896aeb089cbded45d8d6d8d2aa2f500a544353f`.
- Debug APK extracted and ZIP integrity checked: `BIZORA-profit-chart-verified-debug.apk`, 13,474,473 bytes; SHA-256 `ee03397e1c337a4e78e19a56151a60f56ae2c152d4cc8e29ddbf22b8fb4eb453`. This is an internal debug/test APK, not an official release.
- Physical-device review of the new chart, range menu, and redesigned screens remains pending. No official signing, keystore, release workflow, or Play distribution settings were changed.


## Post-MVP — Dashboard Latest Transactions Section Removal (2026-12-16)

**Status: IMPLEMENTED AND VERIFIED BY CI; physical-device review remains pending.**

- Removed the “รายการล่าสุด” (latest transactions) section from the Dashboard only.
- The change removes the Dashboard's latest-five-record presentation and its now-unused UI parameter. It does not delete or modify transaction records, Room persistence, transaction entry/edit/delete behavior, history screen, chart, or summary calculations.
- Commit: `d7b089da6262050de470d293f4a975a017713af5`.
- GitHub Actions run #37 (`49655794522`), tested exact commit above: **SUCCESS**. Debug Build, JVM Unit Tests, KVM setup, Android Emulator instrumentation, and evidence artifact upload all completed successfully.
- Run URL: https://github.com/phukthaisongp1-collab/BIZORA/actions/runs/49655794522
- Physical-device visual confirmation that the section is absent remains pending.


## Post-MVP — Android System Back Navigation (2026-12-16)

**Status: IMPLEMENTED AND VERIFIED BY CI; physical-device interaction review remains pending.**

- Added Android system Back handling between app screens: ENTRY, HISTORY, and SUMMARY return to Dashboard; EDIT returns to HISTORY. Dashboard leaves the system Back action unhandled so Android exits the app normally.
- Navigation is suppressed while a save or delete operation is in progress. Existing screen buttons and transaction behavior remain unchanged.
- Commit: `6e2234c424733753b6e14a71da3c93492bef55ae`.
- GitHub Actions run #38 (`49658878109`), tested the exact commit: **SUCCESS**. Project validation, Debug Build, JVM Unit Tests, KVM setup, Android Emulator instrumentation, and evidence artifact upload all completed successfully.
- Run URL: https://github.com/phukthaisongp1-collab/BIZORA/actions/runs/49658878109
- Physical-device confirmation of Back behavior, including dialog/date-picker dismissal, remains pending.



## Post-MVP — Simplified Income Entry and Expense Catalog (2026-12-16)

**Status: IMPLEMENTED ON MAIN; Debug Build and JVM Unit Tests passed in run #51; Android Emulator verification remains pending. Physical-device review remains pending.**

- New income entry now accepts only the amount. The app supplies the description `รายรับ` and the current business date; the note and date controls are hidden for new income entries. The existing edit screen remains available.
- Added an expense-item catalog to the existing Room database. Frequently used active items are shown first, with a control to view all active items and text filtering for suggestions.
- First-time expense-item creation requires choosing either quantity in whole kilograms plus total amount, or amount only. The selected mode is remembered for later entries.
- Quantity is stored as an integer kilogram value. Fractional quantities cannot be saved; invalid values show a validation message. The per-kilogram price is calculated from the total amount and quantity using integer satang arithmetic.
- New names are checked against existing active names. Similar-name warnings let the user select an existing item or explicitly confirm a new item; the app does not auto-merge.
- Catalog management supports rename (including linked historical descriptions), mode changes, deactivation without deleting history, and explicit merge into a user-selected target. Merge operations update linked transactions in a Room transaction and preserve transaction amounts and quantity data.
- Room database schema advanced from version 1 to version 2 with an explicit migration. Existing EXPENSE descriptions are imported into the catalog as amount-only entries because historical quantity data is unavailable; existing transaction rows and amounts are retained.
- The catalog uses the existing single `bizora.db` Room database. No second database or network storage was introduced. COST_OF_GOODS remains a separate transaction type and is not automatically reclassified.
- Removed visible in-app Back buttons. Android system Back remains the navigation control: entry/history/summary return to Dashboard, edit returns to History, and Dashboard leaves Back to the Android system.
- Main implementation commit: `e176814fd65f8f73522943ea7e7b88a168c3eecf`. Instrumentation-test import correction: `6640e26fe4fa7474f5af570c2aa6360f689e8e43`.
- GitHub Actions run #51 (`49670125366`) tested the implementation commit: Debug Build and JVM Unit Tests passed; Android Emulator instrumentation was still in progress at this update. The final test-import commit is queued for verification.
- Physical-device confirmation of the new entry flows, catalog management, and system Back behavior remains pending.
