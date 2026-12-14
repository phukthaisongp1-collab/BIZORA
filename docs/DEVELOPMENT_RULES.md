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

## 8. Git and Repository Workflow

- main is the stable integration branch.
- Create a feature branch for each coherent task or milestone.
- Do not commit unfinished work directly to main.
- Use Pull Requests for review and integration.
- Do not force-push, reset, or rewrite shared branch history.
- Do not merge Pull Requests without explicit approval.
- Do not create official releases or modify signing/release configuration without explicit approval.
- Keep commits focused and use descriptive English commit messages.

## 9. Testing and Evidence

- Add unit tests for financial calculations and input validation.
- Add database tests for persistence and retrieval behavior.
- Add UI/instrumentation tests for critical user flows where practical.
- Run the relevant build and tests before reporting completion.
- Report actual results only. Never claim PASS without logs or other verifiable evidence.
- If a test cannot run, report it as BLOCKED and state why.

## 10. Delivery Report

For each task, report:
1. What changed.
2. Which approved requirement it satisfies.
3. Files/areas affected.
4. Tests executed and their actual outcomes.
5. Remaining risks, limitations, or setup steps.

Provide complete code for changed/new implementation areas when handing code to the project owner.
