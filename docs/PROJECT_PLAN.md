# BIZORA — Project Plan

## 1. Project Overview

**Product:** BIZORA  
**Tagline:** Smart Business & Accounting Assistant  
**Initial platform:** Android application  
**Primary language:** Thai  
**Repository:** https://github.com/phukthaisongp1-collab/BIZORA

BIZORA is an easy-to-use business record assistant for shop owners. The first release focuses on recording income and expenses, reviewing transaction history, and viewing summaries for selected periods.

The initial product should minimize the work required from the user: the user records income and expenses; the application organizes the records and calculates summaries.

## 2. Product Goals

1. Make income and expense recording straightforward.
2. Preserve transaction history for later review.
3. Provide summaries for weekly, monthly, three-month, and yearly periods.
4. Present income and expense trends in clear charts.
5. Keep calculations consistent, traceable to recorded transactions, and honest about what the data can prove.

## 3. MVP Scope

### Included
- Android application.
- Home/dashboard with a concise overview.
- Create income records.
- Create expense records.
- View transaction history.
- View summaries for week, month, three-month period, and year.
- Charts for income and expenses.
- Calculate net recorded cash movement for a selected period as total recorded income minus total recorded expenses.
- Persist records locally using Room.

### Explicitly out of scope for the first MVP

Unless separately approved, do not add:
- Inventory, stock counts, SKU or product catalog.
- Cost-of-goods-sold accounting or claims of true gross/net profit.
- Tax filing or full double-entry accounting.
- Payroll, multiple branches, or multiple business entities.
- Bank, marketplace, or payment-provider integrations.
- OCR, receipt scanning, or automatic transaction capture.
- AI-generated financial calculations or AI write access.
- Cloud synchronization or multi-user accounts.

## 4. Financial Terminology and Calculation Rules

The MVP records general income and expense transactions. Its primary calculated figure is:

**Net recorded cash movement = Total recorded income - Total recorded expenses**

This figure is not automatically equivalent to accounting profit. It may include purchases of stock that have not yet been sold, owner contributions, loan proceeds, asset purchases, or other cash movements. The UI and documentation must not label this figure as true profit.

If a future version reports gross profit or net profit, the required cost and accounting rules must first be specified and approved.

All summaries and charts must be derived from persisted transaction records using deterministic application logic. The AI, if introduced in a later phase, must not invent or independently calculate financial figures.

## 5. Approved Technology Direction

- Kotlin
- Jetpack Compose
- Room Database

The exact Android Gradle Plugin, Kotlin, Compose, Room, SDK, and dependency versions will be selected and pinned during project setup. Do not silently introduce additional frameworks or services.

## 6. Initial User Workflow

1. Open the application.
2. View the current overview.
3. Choose to record income or expense.
4. Enter the transaction details and save.
5. Review the transaction in history.
6. Select a reporting period to view totals and charts.

The exact transaction fields and validation rules are to be defined in the data design/specification before implementation.

## 7. Quality Requirements

- Validate required inputs and reject invalid monetary values.
- Use safe decimal/money handling; do not use binary floating-point for persisted monetary amounts.
- Keep calculations centralized and testable.
- Handle empty states, invalid input, and database errors.
- Preserve data across application restarts.
- Make destructive actions explicit and prevent silent data loss.
- Keep the interface understandable for non-accountants.

## 8. Delivery Approach for Version 1

- All Version 1 development work is performed directly on the `main` branch.
- Do not create feature branches or use Pull Requests as the normal Version 1 workflow.
- Do not force-push, reset, or rewrite shared history.
- Keep commits focused and use descriptive English commit messages.
- Do not create official releases or modify signing/release configuration without explicit approval.

After every successful build, update the task table or roadmap on `main` to reflect the verified state. At the end of every Phase, record the completed work, affected files/areas, build and test evidence, remaining issues, and exact next steps so another developer can continue without relying on chat history.

## 9. Open Decisions

The following details remain open and must be decided before the affected implementation:
- Exact fields for income and expense entries.
- Date/time and reporting-period boundary rules.
- Whether users can edit/delete records and how changes are audited.
- Backup/export requirements.
- Currency configuration (THB is likely for the initial audience but is not locked here).
- Minimum Android version and target SDK policy.
- Whether the first build is for internal testing only or a wider distribution channel.
