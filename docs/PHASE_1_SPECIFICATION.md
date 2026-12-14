# BIZORA — Phase 1 Requirements and Technical Specification

- **Phase:** 1 — Requirements and Technical Design
- **Specification status:** Baseline defined for Version 1 MVP
- **Canonical branch:** `main`
- **Prepared:** 2026-12-14
- **Platform:** Android
- **Product language:** Thai
- **Repository:** https://github.com/phukthaisongp1-collab/BIZORA

This document is the implementation baseline for the first BIZORA MVP. Any change to this baseline must be reviewed against the project scope and recorded through the project's approval process.

## 1. Product Objective

BIZORA helps a small shop owner record money received and money spent with minimal effort, then review reliable totals and trends.

The MVP must answer:
- How much income was recorded today?
- How much expense was recorded today?
- What is the net recorded cash movement?
- How do recorded totals compare over a week, month, three-month period, or year?

The interface must be understandable to a non-accountant and prioritize fast entry over complex bookkeeping.

## 2. MVP Scope

### Included
1. Home dashboard.
2. Create income transactions.
3. Create expense transactions.
4. Transaction history.
5. Edit and confirmed delete of a transaction.
6. Daily, weekly, monthly, three-month, and yearly summaries.
7. Income and expense charts.
8. Local persistence using Room.

### Excluded
Inventory, stock counts, SKU/product catalog, cost of goods sold, accounting-grade profit, tax filing, double-entry accounting, payroll, multiple branches/businesses, bank or marketplace integrations, OCR/receipt scanning, AI, cloud synchronization, multi-user accounts, analytics, advertising SDKs, and external transmission of financial records.

No excluded feature may be introduced as an implementation convenience.

## 3. Transaction Specification

Income and expense use one shared transaction model. The type determines how the amount contributes to totals.

| Field | Type | Required | Rule |
|---|---|---:|---|
| id | Long | System | Auto-generated primary key |
| type | TransactionType | Yes | INCOME or EXPENSE |
| amountSatang | Long | Yes | Positive integer; THB minor units |
| transactionDate | Long | Yes | LocalDate represented as Epoch Day |
| description | String | Yes | Trimmed; must not be blank |
| note | String? | No | Optional; blank input normalized to null |
| createdAt | Long | System | UTC epoch milliseconds |
| updatedAt | Long | System | UTC epoch milliseconds |

### Input rules
- Amount must be greater than zero.
- UI accepts up to two decimal places.
- Reject malformed, negative, zero, or out-of-range values.
- Parse decimal input exactly; do not use Float or Double for money.
- Description is required after trimming whitespace.
- Note is optional.
- Date defaults to the current date in the business timezone; user may select another date.
- Save must not create duplicate records from repeated taps; disable or guard the save action while a write is in progress.

### Edit and delete
- Existing records can be edited.
- Updating a record changes `updatedAt`; `createdAt` remains unchanged.
- Delete is a permanent local delete in the MVP and requires an explicit confirmation step.
- No audit log, recycle bin, or undo system is included in this MVP.
- A failed write must preserve the existing persisted record and show an actionable error.

## 4. Currency and Money Representation

- Version 1 uses Thai Baht (THB) only.
- No multi-currency conversion or exchange-rate service.
- Persist amounts as integer satang in a signed 64-bit integer (`Long`).
- 1 THB = 100 satang.
- Example: THB 125.50 is stored as 12550.
- Do not persist or calculate financial amounts using binary floating-point types.
- Format values for display as THB with two decimal places where appropriate.
- Reject values that overflow the supported integer range.

## 5. Financial Definitions and Calculations

All totals are calculated from persisted transactions through one shared, deterministic calculation path.

- Total income = sum of amounts where type is INCOME.
- Total expenses = sum of amounts where type is EXPENSE.
- Net recorded cash movement = total income - total expenses.

The result must be labelled **ยอดสุทธิจากรายการที่บันทึก** (net recorded cash movement), not profit or accounting profit.

Dashboard totals, period summaries, and chart data must use the same inclusion rules and source records. Editing or deleting a transaction must be reflected in subsequent observations and calculations.

Empty periods return zero totals and an empty chart series; they must not fabricate data. Negative net movement is valid and must be displayed accurately.

## 6. Date, Timezone, and Reporting Periods

- Business timezone: `Asia/Bangkok`.
- Transaction date is a calendar date, stored as `LocalDate.toEpochDay()`; it is not a UTC timestamp.
- Creation and update instants are stored as UTC epoch milliseconds.
- The current date default and period boundaries are evaluated in `Asia/Bangkok`, not the device's currently selected timezone.
- Date intervals use inclusive start and exclusive end boundaries internally to avoid overlap.

Reporting definitions:
- Daily: one Bangkok calendar day.
- Weekly: Monday through Sunday, using the ISO week convention.
- Monthly: first day of the selected month through the first day of the next month.
- Three-month: selected month and the two immediately preceding calendar months. The selected month is the ending month.
- Yearly: January 1 through January 1 of the following year.

All boundary behavior, including month/year transitions, leap years, and transactions exactly at a boundary, must be covered by tests.

## 7. Local Data Model

One Room entity is sufficient for the MVP.

### TransactionEntity
- `id: Long` — primary key, auto-generated.
- `type: TransactionType` — persisted with an explicit stable converter (for example, enum name).
- `amountSatang: Long`.
- `transactionDate: Long` — Epoch Day.
- `description: String`.
- `note: String?`.
- `createdAt: Long` — UTC epoch milliseconds.
- `updatedAt: Long` — UTC epoch milliseconds.

### DAO responsibilities
- Insert a transaction.
- Update a transaction.
- Delete a transaction by ID/entity.
- Observe a transaction by ID.
- Observe history ordered by transaction date descending, then ID descending.
- Query transactions for a date range.
- Query or expose the records needed for income/expense summaries.

Use Room migrations and schema export from the first database version. Do not use destructive migration fallback. A migration failure must not silently erase user data.

### Responsibility boundaries
- **Data:** Room database, DAO, entity, type converters, repository implementation.
- **Domain:** transaction rules, validation, date-range construction, and money calculations.
- **UI:** Compose screens, input state, navigation, and presentation.
- UI must not contain SQL or duplicate financial formulas.

## 8. Screens and User Flows

### Main screens
1. **Dashboard:** current-day income, expenses, net recorded cash movement, quick actions, and latest transactions.
2. **Transaction history:** newest records first; display type, amount, date, and description; open a record for edit/delete.
3. **Summary:** select daily, weekly, monthly, three-month, or yearly period; show income, expenses, net recorded cash movement, and charts.

### Entry flow
- Select Add Income or Add Expense.
- Enter amount, date, description, and optional note.
- Validate before save.
- Show success only after persistence succeeds.
- Return to the relevant screen with refreshed totals/history.

### Edit/delete flow
- Open a history record.
- Edit and save, or request delete.
- Delete requires a confirmation dialog that identifies the action.
- Refresh summaries and charts after a successful mutation.

### UI states
Every screen must define loading, content, empty, and recoverable error states where applicable. Empty states should explain the next useful action. Database errors must not be represented as zero-value financial data.

## 9. Technical Baseline for Phase 2

The following stable toolchain is selected as the starting baseline. Pin exact versions in Gradle files and verify compatibility during Phase 2 before implementation proceeds.

| Component | Selected version / setting |
|---|---|
| Language | Kotlin 2.5.0 |
| Android Gradle Plugin | 9.4.1 |
| Gradle Wrapper | 9.6.0 |
| JDK | 17 |
| compileSdk | 37 (minor API level 2 when required by stable Compose libraries) |
| targetSdk | 36 |
| minSdk | 26 |
| Jetpack Compose BOM | 2026.12.00 |
| Room | 2.8.5 |
| KSP | 2.3.10 |

Use the stable Compose BOM rather than pinning individual Compose artifacts independently. Use KSP for Room compiler processing. Do not add dependency-injection, networking, analytics, crash-reporting, advertising, or other major frameworks in the MVP unless a separate approved need is established.

Compatibility corrections recorded during Phase 2 (2026-12-14): Android Gradle Plugin is pinned to 9.4.1 rather than the initially listed 9.5.0. Kotlin 2.5.0's official compatibility matrix supports AGP through 9.4.1, while AGP 9.4.1 supports Gradle 9.6.0, JDK 17, and API level 37. The Compose BOM 2026.12.00 resolves Compose 1.13.1 artifacts that require Android API 37.1 or later, so the implementation compiles against API 37.2 using the AGP minor API level setting while keeping the base compile API at 37. The targetSdk remains 36. This keeps the selected Kotlin, Gradle, JDK, Compose, and compile SDK requirements compatible without changing the product or device support targets.

The selected minimum SDK is API 26 to establish a practical baseline for the first release. Revisit only if device-compatibility evidence in Phase 2 or trial testing demonstrates a material need.

The target SDK is set to API 36 as the initial distribution baseline; re-check current Play policy before any Play distribution. compileSdk 37 is selected to allow compiling against the current stable Android API supported by the chosen toolchain.

### Official version references checked on 2026-12-14
- Android Gradle Plugin release and compatibility: https://developer.android.com/build/releases/about-agp
- AGP 9.5.0 release notes: https://developer.android.com/build/releases/agp-9-5-0-release-notes
- Gradle compatibility: https://docs.gradle.org/current/userguide/compatibility.html
- Kotlin releases: https://kotlinlang.org/docs/releases.html
- Compose BOM: https://developer.android.com/develop/ui/compose/bom
- Room releases: https://developer.android.com/jetpack/androidx/releases/room
- KSP releases: https://github.com/google/ksp/releases

## 10. Privacy and Data Safety

- Business and financial records remain on the device in Version 1.
- No network transmission, cloud sync, analytics, advertising SDK, or AI service is included.
- Do not log transaction amounts, descriptions, or notes.
- Do not silently delete or overwrite records.
- No backup/export/restore feature is included in this MVP; this limitation must be made clear in trial documentation.

## 11. Required Test Coverage

The following are minimum required test areas, not optional examples.

### Unit tests
- Exact money parsing and formatting.
- Positive amount validation, malformed input, decimal precision, and overflow.
- Required description validation.
- Income, expense, and net movement calculations.
- Empty period and negative net movement.
- Bangkok date defaults and every reporting-period boundary.
- Week/month/year transitions and leap years.

### Database tests
- Insert, read, update, and delete.
- Ordering and date-range queries.
- Persistence after database reopen.
- Schema export and migration behavior.
- No destructive data loss on migration failure.

### UI/instrumentation tests
- Save valid income and expense.
- Reject invalid entry.
- Show persisted history.
- Edit a record and refresh totals.
- Confirm and delete a record.
- Show correct empty state.
- Change report period and display matching totals/chart data.
- Recoverable database error presentation where testable.

### Phase-end verification
Follow `docs/DEVELOPMENT_RULES.md`: full Android build, all applicable automated tests, CI checks, and Android Emulator installation/launch/critical-flow verification. Do not skip or weaken checks. A check that cannot run is BLOCKED, not PASS.

## 12. Phase 1 Acceptance Criteria

Design deliverables are considered prepared when:
- MVP scope and exclusions are explicit.
- Transaction fields and validation are defined.
- Currency, money representation, and calculation terminology are defined.
- Timezone and period boundaries are defined.
- Room model and responsibility boundaries are defined.
- Main screens and key flows are defined.
- Toolchain baseline and test requirements are documented.

Formal Phase acceptance additionally requires the mandatory phase-end verification evidence and handover record under the project rules. Because the repository currently has no Android project, build/test/emulator verification cannot be executed at this stage. This is a recorded blocker, not a waiver of the verification standard.

## 13. Next Phase

Phase 2 — Android Application Foundation:
1. Create the Android project directly on `main`.
2. Pin and verify the selected toolchain and dependencies.
3. Configure Compose and Room.
4. Establish the package structure and navigation shell.
5. Configure unit, database, and instrumentation test infrastructure.
6. Establish CI workflow only under an explicitly approved implementation scope.
7. Run the required verification and record evidence.

No feature implementation beyond the foundation should begin until the Phase 2 baseline builds and the test infrastructure is usable.
