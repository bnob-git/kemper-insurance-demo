# FR-004: Dashboard

| Field          | Value                              |
|----------------|------------------------------------|
| **Requirement ID** | FR-004                         |
| **Title**      | Customer & Agent Dashboard          |
| **Module**     | Dashboard & Home Screen             |
| **Priority**   | High                                |
| **Status**     | Approved                            |
| **Version**    | 1.8                                 |
| **Author**     | Kemper Insurance UX & BA Team       |
| **Last Updated** | 2024-01-10                        |

---

## Description

The Kemper Insurance portal dashboard is the primary landing page for all authenticated users. It provides at-a-glance visibility into the user's insurance portfolio, recent claims activity, premium payment status, and quick access to the most common portal actions. The dashboard must be personalized to the logged-in user's context (agent vs. customer vs. admin).

---

## Dashboard Layout

```
┌─────────────────────────────────────────────────────────────────────┐
│  Navigation Bar (Logo | Dashboard | Policies | Claims | ...)        │
├─────────────────────────────────────────────────────────────────────┤
│  Welcome Back, [First Name]              Last login: [timestamp]    │
├──────────────┬──────────────┬──────────────┬───────────────────────┤
│ Active       │ Pending      │ Expired       │ Renewal Due           │
│ Policies: N  │ Policies: N  │ Policies: N   │ Within 30 Days: N     │
├──────────────┴──────────────┴──────────────┴───────────────────────┤
│ Total Annual Premium: $X,XXX.00                                     │
├─────────────────────────────────────────────────────────────────────┤
│  Recent Claims Activity       │  Quick Actions                      │
│  [CLM-2024-AUTO-00441] Open   │  [ File a New Claim ]               │
│  [CLM-2024-HOME-00187] Closed │  [ View All Policies ]              │
│  [CLM-2023-AUTO-00892] Denied │  [ View All Claims ]                │
│                               │  [ Make a Payment ]                 │
│                               │  [ Request ID Card ]                │
├─────────────────────────────────────────────────────────────────────┤
│  Notifications Panel          │  Payment Due Alerts                 │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Acceptance Criteria

1. **AC-001** — Upon successful login, the authenticated user shall be redirected to the dashboard page (URL: `/dashboard`) within 3 seconds.

2. **AC-002** — The dashboard shall display a personalized welcome message in the format: *"Welcome back, [First Name]"*. The first name must reflect the logged-in user's profile, not a generic greeting.

3. **AC-003** — The Policy Summary section shall display four real-time count tiles:
   - **Active Policies** — count of policies with status = Active
   - **Pending Policies** — count of policies with status = Pending
   - **Expired Policies** — count of policies with status = Expired
   - **Renewals Due** — count of Active policies expiring within the next 30 days
   Each count tile shall link to the filtered policy list when clicked.

4. **AC-004** — The Total Annual Premium widget shall display the sum of annual premiums for all Active policies belonging to the user, formatted as a dollar amount (e.g., `$12,432.00`).

5. **AC-005** — The Recent Claims Activity section shall display the 5 most recently updated claims, showing: claim number (linked), claim type, and current status badge. Each row shall link to the claim detail page.

6. **AC-006** — The Quick Actions panel shall display the following action buttons, each navigating to the correct portal page:
   - **File a New Claim** → `/claims/new`
   - **View All Policies** → `/policies`
   - **View All Claims** → `/claims`
   - **Make a Payment** → `/payments`
   - **Request ID Card** → `/documents/id-card`

7. **AC-007** — If any of the logged-in user's policies are due for renewal within 30 days, a yellow renewal alert banner shall appear at the top of the dashboard with the text: *"You have [N] polic(y/ies) expiring within the next 30 days. [Renew Now]"*

8. **AC-008** — The Notifications panel shall display the 3 most recent unread portal notifications (e.g., claim status updates, payment confirmations). Clicking a notification shall navigate to the relevant page.

---

## Agent-Specific Dashboard Behavior

- Agents see aggregated counts across all policies they manage (not limited to personal policies).
- Agents see a "Clients requiring attention" widget showing customers with overdue payments or denied claims.
- The Quick Actions panel includes an additional "View Client Portfolio" button.

## Customer-Specific Dashboard Behavior

- Customers see only their own policies and claims.
- If the customer has no policies, the dashboard shows an onboarding prompt: *"Get started — get a free insurance quote today."*

---

## Business Rules

- **BR-001**: Dashboard data must refresh automatically when the user returns to the dashboard page (navigation event), not just on initial load.
- **BR-002**: If the system cannot load a dashboard widget (e.g., API timeout), that widget must display a graceful error state (e.g., "Unable to load policy summary. [Retry]") rather than causing the full dashboard to fail.
- **BR-003**: Dashboard data (counts, premiums) must reflect the state as of the last API response — data caching must not cause stale counts older than 5 minutes.

---

## Non-Functional Requirements

- **NFR-001 Performance**: The complete dashboard shall render within 3 seconds on a standard broadband connection.
- **NFR-002 Responsiveness**: The dashboard must be fully functional and legible on viewport widths from 375px (mobile) to 1920px (desktop).
- **NFR-003 Accessibility**: All dashboard widgets must have appropriate ARIA labels and be navigable via keyboard. Charts and count tiles must include text alternatives.
- **NFR-004 Real-time**: Policy counts and claim statuses shown on the dashboard must be accurate within 5 minutes of any underlying data change.

---

## Test Coverage

| Test ID              | Test Type   | Covered AC        |
|----------------------|-------------|-------------------|
| DashboardSmokeTest   | Smoke       | AC-001 through AC-006 |
| dashboard.feature    | BDD         | AC-001 through AC-008 |
