# FR-004 Dashboard — Test Cases

This document defines comprehensive test coverage for **FR-004 Dashboard** in the Kemper Insurance portal. It validates personalization, the four policy summary tiles, the Total Annual Premium widget, recent claims activity, quick action navigation, the renewal alert banner, notifications, responsive layout (375px–1920px), graceful widget degradation, ARIA accessibility, and per-user data isolation across acceptance criteria AC-001..AC-008 and business rules BR-001..BR-003.

## Scope & Traceability

| Reference | Description | Test Case IDs |
|-----------|-------------|---------------|
| AC-001 | Redirect to `/dashboard` within 3s of login | TC-FR004-001 |
| AC-002 | Personalized welcome message with first name | TC-FR004-001 |
| AC-003 | Four real-time policy summary tiles (Active / Pending / Expired / Renewals Due) | TC-FR004-002, TC-FR004-009 |
| AC-004 | Total Annual Premium widget with dollar formatting | TC-FR004-003 |
| AC-005 | 5 most recently updated claims, date-desc, linked rows | TC-FR004-004, TC-FR004-011, TC-FR004-012 |
| AC-006 | Quick Action buttons navigate to correct routes | TC-FR004-005 |
| AC-007 | Renewal alert banner for policies expiring within 30 days | TC-FR004-006, TC-FR004-013, TC-FR004-014 |
| AC-008 | Notifications panel — 3 most recent unread, clickable | TC-FR004-007 |
| BR-001 | Dashboard data refreshes on navigation event | TC-FR004-008 |
| BR-002 | Widget failure shows graceful error and does not break dashboard | TC-FR004-010, TC-FR004-019 |
| BR-003 | Cached data not older than 5 minutes | TC-FR004-020 |
| NFR-002 | Responsive layout 375px–1920px | TC-FR004-015..018 |
| NFR-003 | ARIA labels and keyboard navigation | TC-FR004-023, TC-FR004-024 |
| Security | Per-user data isolation; auth-gated route | TC-FR004-021, TC-FR004-022 |

## Coverage Matrix

| Sub-area | Positive | Negative | Boundary | Exception | Security | Total |
|----------|---------|---------|---------|----------|---------|-------|
| Welcome & personalization | 1 | 0 | 0 | 0 | 0 | 1 |
| Policy summary tiles | 1 | 1 | 0 | 0 | 0 | 2 |
| Total annual premium | 1 | 0 | 0 | 0 | 0 | 1 |
| Recent claims | 1 | 0 | 2 | 0 | 0 | 3 |
| Quick actions | 1 | 0 | 0 | 0 | 0 | 1 |
| Renewal alert banner | 1 | 0 | 2 | 0 | 0 | 3 |
| Notifications panel | 1 | 0 | 0 | 0 | 0 | 1 |
| Refresh & caching | 1 | 0 | 0 | 1 | 0 | 2 |
| Widget resilience | 0 | 1 | 0 | 1 | 0 | 2 |
| Responsive layout | 0 | 0 | 4 | 0 | 0 | 4 |
| Authorization & access | 0 | 0 | 0 | 0 | 2 | 2 |
| Accessibility | 2 | 0 | 0 | 0 | 0 | 2 |
| **Totals** | **10** | **2** | **8** | **2** | **2** | **24** |

## BDD Scenarios

```gherkin
# =============================================================================
# Feature: FR-004 Dashboard — Comprehensive Test Coverage
# Source: test-automation/src/test/resources/requirements/FR-004-Dashboard.md
# =============================================================================

@dashboard @fr004
Feature: Kemper Portal Dashboard
  As an authenticated Kemper Insurance portal user
  I want a personalized, accurate, accessible dashboard
  So that I can quickly understand my policy and claim status

  Background:
    Given a Kemper customer "michael.chen@gmail.com" with seeded policies and claims
    And the user is logged in as "michael.chen@gmail.com"
    And the user navigates to "/dashboard"

  # ---------------------------------------------------------------------------
  # POSITIVE
  # ---------------------------------------------------------------------------

  # Validates: AC-001, AC-002
  @positive @smoke @critical @dashboard
  Scenario: TC-FR004-001 Welcome message uses logged-in user's first name
    Then the dashboard URL should be "/dashboard"
    And the dashboard should fully render within 3 seconds
    And the welcome banner should read exactly "Welcome back, Michael"

  # Validates: AC-003
  @positive @smoke @critical @dashboard
  Scenario: TC-FR004-002 Policy summary tile counts match seeded data
    Given the seeded data contains 5 Active, 2 Pending, 1 Expired, and 1 Renewal-Due policies for "michael.chen@gmail.com"
    Then the "Active Policies" tile should display "5"
    And the "Pending Policies" tile should display "2"
    And the "Expired Policies" tile should display "1"
    And the "Renewals Due" tile should display "1"
    And clicking the "Active Policies" tile should navigate to "/policies?status=ACTIVE"

  # Validates: AC-004
  @positive @smoke @dashboard
  Scenario: TC-FR004-003 Total annual premium displays correct sum with dollar formatting
    Given the user has Active policies whose annual premiums sum to 12432.00
    Then the "Total Annual Premium" widget should display "$12,432.00"

  # Validates: AC-005
  @positive @regression @critical @dashboard
  Scenario: TC-FR004-004 Recent claims show 5 most recently updated in date-desc order
    Given the user has claims updated on these dates:
      | claim_number          | updated_at  |
      | CLM-2024-AUTO-00441   | 2024-01-10  |
      | CLM-2024-HOME-00187   | 2024-01-09  |
      | CLM-2023-AUTO-00892   | 2024-01-08  |
      | CLM-2023-HOME-00112   | 2024-01-07  |
      | CLM-2023-AUTO-00501   | 2024-01-06  |
    Then the Recent Claims section should list exactly these 5 claims in date-desc order
    And each row should be a link to the claim detail page

  # Validates: AC-006
  @positive @regression @smoke @dashboard @quick-links
  Scenario Outline: TC-FR004-005 Quick Action buttons navigate to correct routes
    When the user clicks the quick action "<label>"
    Then the browser should navigate to "<route>"

    Examples:
      | label              | route               |
      | File a New Claim   | /claims/new         |
      | View All Policies  | /policies           |
      | View All Claims    | /claims             |
      | Make a Payment     | /payments           |
      | Request ID Card    | /documents/id-card  |

  # Validates: AC-007
  @positive @regression @dashboard
  Scenario: TC-FR004-006 Renewal alert banner displays when policies are due in 30 days
    Given the user has 2 Active policies expiring within the next 30 days
    Then a yellow renewal alert banner should appear at the top of the dashboard
    And the banner text should read "You have 2 policies expiring within the next 30 days. Renew Now"
    And clicking "Renew Now" should navigate to "/policies?status=RENEWAL_DUE"

  # Validates: AC-008
  @positive @regression @dashboard
  Scenario: TC-FR004-007 Notifications panel shows 3 most recent unread notifications
    Given the user has 5 unread notifications
    Then the Notifications panel should display the 3 most recently created unread notifications
    And clicking a notification should navigate to its referenced entity

  # Validates: BR-001
  @positive @regression @dashboard
  Scenario: TC-FR004-008 Dashboard refreshes when user navigates back to it
    Given the user is on "/dashboard"
    And a new claim "CLM-2024-AUTO-99999" is created in the backend
    When the user navigates to "/policies"
    And the user navigates back to "/dashboard"
    Then the Recent Claims section should include "CLM-2024-AUTO-99999"

  # Validates: NFR-003 — accessibility
  @positive @accessibility @regression @dashboard
  Scenario: TC-FR004-023 Policy summary tiles expose ARIA roles and labels
    Then each policy summary tile should have an ARIA role of "button" or "link"
    And each tile should have an aria-label that describes both the count and the category (e.g. "5 Active Policies")
    And the welcome banner should be inside an element with role "banner" or "region"

  # Validates: NFR-003 — keyboard navigation
  @positive @accessibility @regression @dashboard
  Scenario: TC-FR004-024 Quick action links are reachable and activatable via keyboard
    When the user presses Tab repeatedly from the page top
    Then focus should pass through each quick action link in DOM order
    And each focused link should display a visible focus indicator
    And pressing Enter on a focused quick action link should navigate to its route

  # ---------------------------------------------------------------------------
  # NEGATIVE
  # ---------------------------------------------------------------------------

  # Validates: AC-003 — empty-state messaging for customers
  @negative @regression @dashboard
  Scenario: TC-FR004-009 Customer with zero policies sees onboarding empty state
    Given a customer "newuser@kemper.com" with 0 policies
    When the user logs in as "newuser@kemper.com"
    And the user navigates to "/dashboard"
    Then all four policy summary tiles should display "0"
    And an onboarding prompt "Get started — get a free insurance quote today." should be displayed
    And the "Total Annual Premium" widget should display "$0.00"

  # Validates: BR-002
  @negative @regression @dashboard @error-handling
  Scenario: TC-FR004-010 Broken widget data source surfaces a graceful error
    Given the policy summary API returns HTTP 500
    When the user navigates to "/dashboard"
    Then the Policy Summary section should display "Unable to load policy summary. Retry"
    And clicking "Retry" should re-issue the request
    And other dashboard widgets should still render normally

  # ---------------------------------------------------------------------------
  # BOUNDARY
  # ---------------------------------------------------------------------------

  # Validates: AC-005 — boundary at exactly 5
  @boundary @regression @dashboard
  Scenario: TC-FR004-011 Recent claims with exactly 5 claims shows all 5
    Given the user has exactly 5 claims in total
    Then the Recent Claims section should display exactly 5 rows
    And no truncation indicator should be shown

  # Validates: AC-005 — boundary just above 5
  @boundary @regression @critical @dashboard
  Scenario: TC-FR004-012 Recent claims with 6 claims shows only 5 most recent
    Given the user has 6 claims in total with the oldest being "CLM-2022-AUTO-00001"
    Then the Recent Claims section should display exactly 5 rows
    And "CLM-2022-AUTO-00001" should NOT appear in the Recent Claims section
    And the rows should be ordered by updated date descending

  # Validates: AC-007 — boundary at zero renewals
  @boundary @regression @dashboard
  Scenario: TC-FR004-013 Zero policies expiring within 30 days hides renewal banner
    Given the user has 0 Active policies expiring within the next 30 days
    Then the renewal alert banner should NOT be displayed
    And the dashboard layout should reflow without leaving an empty banner row

  # Validates: AC-007 — boundary just above zero
  @boundary @regression @dashboard
  Scenario: TC-FR004-014 Exactly 1 policy expiring within 30 days shows singular banner text
    Given the user has 1 Active policy expiring within the next 30 days
    Then the renewal alert banner should be displayed
    And the banner text should read "You have 1 policy expiring within the next 30 days. Renew Now"

  # Validates: NFR-002
  @boundary @responsive @regression @dashboard
  Scenario: TC-FR004-015 Dashboard renders correctly at 375px (mobile)
    Given the viewport width is 375 pixels
    Then the dashboard should display in a single-column layout
    And no element should overflow horizontally
    And the navigation bar should collapse to a hamburger menu

  # Validates: NFR-002
  @boundary @responsive @regression @dashboard
  Scenario: TC-FR004-016 Dashboard renders correctly at 768px (tablet)
    Given the viewport width is 768 pixels
    Then the policy summary tiles should display in a 2x2 grid
    And no element should overflow horizontally

  # Validates: NFR-002
  @boundary @responsive @regression @dashboard
  Scenario: TC-FR004-017 Dashboard renders correctly at 1024px (laptop)
    Given the viewport width is 1024 pixels
    Then the policy summary tiles should display in a 4x1 row
    And the Recent Claims and Quick Actions panels should display side-by-side

  # Validates: NFR-002
  @boundary @responsive @regression @dashboard
  Scenario: TC-FR004-018 Dashboard renders correctly at 1920px (desktop)
    Given the viewport width is 1920 pixels
    Then the policy summary tiles should display in a 4x1 row
    And the dashboard content area should not exceed the configured max-width
    And no element should overflow horizontally

  # ---------------------------------------------------------------------------
  # EXCEPTION
  # ---------------------------------------------------------------------------

  # Validates: BR-002
  @exception @regression @critical @dashboard @error-handling
  Scenario: TC-FR004-019 Single tile widget timeout degrades gracefully without breaking the dashboard
    Given the "Total Annual Premium" service times out after 10 seconds
    When the user navigates to "/dashboard"
    Then the "Total Annual Premium" widget should display "Unable to load total premium. Retry"
    And the four policy summary tiles should still render with their counts
    And the Recent Claims section should still render
    And the Quick Actions panel should still render

  # Validates: BR-003
  @exception @regression @dashboard
  Scenario: TC-FR004-020 Stale cache older than 5 minutes is invalidated
    Given the dashboard policy counts were cached 6 minutes ago
    When the user navigates to "/dashboard"
    Then the dashboard should issue a fresh request to the policy summary API
    And the displayed counts should reflect the current backend values

  # ---------------------------------------------------------------------------
  # SECURITY
  # ---------------------------------------------------------------------------

  # Validates: per-user data isolation
  @security @regression @critical @dashboard
  Scenario: TC-FR004-021 Dashboard data is scoped to the logged-in user
    Given customer A "alice@example.com" owns policy "KP-100001" and claim "CL-100001"
    And customer B "bob@example.com" owns policy "KP-200001" and claim "CL-200001"
    When customer B logs in and navigates to "/dashboard"
    Then customer B's dashboard must NOT display "KP-100001" or "CL-100001"
    And customer B's tile counts must reflect only customer B's policies
    And direct API requests as customer B for "KP-100001" must return 403 or 404

  # Validates: route auth gate
  @security @regression @critical @dashboard
  Scenario: TC-FR004-022 Unauthenticated request to /dashboard redirects to /login
    Given no user is authenticated
    When an unauthenticated client requests "/dashboard"
    Then the response should redirect to "/login"
    And no dashboard data should be rendered or returned in HTML
```

## Traditional Test Cases

| Test Case ID | AC/Rule | Type | Title | Preconditions | Steps | Expected Result | Priority |
|--------------|---------|------|-------|---------------|-------|-----------------|----------|
| TC-FR004-001 | AC-001, AC-002 | Positive | Welcome message uses logged-in user's first name | Customer `michael.chen@gmail.com` exists; user logged in | 1. Navigate to `/dashboard`<br/>2. Observe URL, render time, and welcome banner | URL is `/dashboard`; dashboard renders within 3s; welcome banner reads exactly "Welcome back, Michael" | P1 |
| TC-FR004-002 | AC-003 | Positive | Policy summary tile counts match seeded data | Seeded data: 5 Active, 2 Pending, 1 Expired, 1 Renewal-Due policies | 1. Navigate to `/dashboard`<br/>2. Inspect the four tiles<br/>3. Click the Active Policies tile | Tile values: Active=5, Pending=2, Expired=1, Renewals Due=1; clicking Active tile navigates to `/policies?status=ACTIVE` | P1 |
| TC-FR004-003 | AC-004 | Positive | Total Annual Premium displays correct dollar-formatted sum | User has Active policies summing to 12432.00 | 1. Navigate to `/dashboard`<br/>2. Inspect Total Annual Premium widget | Widget displays `$12,432.00` (commas + 2 decimals) | P1 |
| TC-FR004-004 | AC-005 | Positive | Recent Claims shows 5 most recent in date-desc order | User has 5+ claims with distinct updated dates | 1. Navigate to `/dashboard`<br/>2. Inspect Recent Claims list order and links | Exactly 5 claims listed; ordered by `updated_at` descending; each row is a link to `/claims/{number}` | P1 |
| TC-FR004-005 | AC-006 | Positive | Quick Action buttons navigate to correct routes | User on `/dashboard` | 1. Click `File a New Claim`<br/>2. Back. Click `View All Policies`<br/>3. Back. Click `View All Claims`<br/>4. Back. Click `Make a Payment`<br/>5. Back. Click `Request ID Card` | Routes are `/claims/new`, `/policies`, `/claims`, `/payments`, `/documents/id-card` respectively | P1 |
| TC-FR004-006 | AC-007 | Positive | Renewal alert banner displays for plural renewals | User has 2 Active policies expiring within 30 days | 1. Navigate to `/dashboard`<br/>2. Inspect banner text and Renew Now link | Yellow banner at top reads "You have 2 policies expiring within the next 30 days. Renew Now"; link navigates to `/policies?status=RENEWAL_DUE` | P2 |
| TC-FR004-007 | AC-008 | Positive | Notifications panel shows 3 most recent unread | User has 5 unread notifications | 1. Navigate to `/dashboard`<br/>2. Inspect Notifications panel<br/>3. Click the top notification | Panel displays the 3 most recently created unread notifications; clicking one navigates to the referenced entity | P2 |
| TC-FR004-008 | BR-001 | Positive | Dashboard refreshes on navigation back | User on `/dashboard`; backend creates new claim `CLM-2024-AUTO-99999` after initial load | 1. Navigate to `/policies`<br/>2. Navigate back to `/dashboard` | Recent Claims section now includes `CLM-2024-AUTO-99999` | P2 |
| TC-FR004-009 | AC-003 | Negative | Customer with zero policies sees onboarding empty state | Customer `newuser@kemper.com` has 0 policies | 1. Log in as `newuser@kemper.com`<br/>2. Navigate to `/dashboard` | All four tiles display `0`; onboarding prompt "Get started — get a free insurance quote today." displayed; Total Annual Premium reads `$0.00` | P2 |
| TC-FR004-010 | BR-002 | Negative | Broken widget data source shows graceful error | Policy summary API returns HTTP 500 | 1. Navigate to `/dashboard`<br/>2. Inspect Policy Summary section<br/>3. Click Retry | Section shows "Unable to load policy summary. Retry"; Retry re-issues the request; other widgets render normally | P1 |
| TC-FR004-011 | AC-005 | Boundary | Recent claims with exactly 5 claims | User has exactly 5 claims | 1. Navigate to `/dashboard`<br/>2. Count rows in Recent Claims | Exactly 5 rows displayed; no truncation indicator | P2 |
| TC-FR004-012 | AC-005 | Boundary | Recent claims with 6 claims shows only 5 | User has 6 claims; oldest is `CLM-2022-AUTO-00001` | 1. Navigate to `/dashboard`<br/>2. Count rows; check for oldest | Exactly 5 rows; `CLM-2022-AUTO-00001` is NOT shown; rows ordered by `updated_at` desc | P1 |
| TC-FR004-013 | AC-007 | Boundary | Zero policies expiring within 30 days hides banner | User has 0 policies expiring within 30 days | 1. Navigate to `/dashboard` | Renewal alert banner is NOT rendered; layout reflows without empty banner row | P2 |
| TC-FR004-014 | AC-007 | Boundary | Exactly 1 policy expiring within 30 days shows singular text | User has 1 policy expiring within 30 days | 1. Navigate to `/dashboard`<br/>2. Inspect banner text | Banner reads "You have 1 policy expiring within the next 30 days. Renew Now" (singular form) | P2 |
| TC-FR004-015 | NFR-002 | Boundary | Responsive layout @ 375px (mobile) | Browser viewport set to 375px | 1. Navigate to `/dashboard`<br/>2. Observe layout, scrolling, nav | Single-column layout; no horizontal scroll; nav collapses to hamburger menu | P2 |
| TC-FR004-016 | NFR-002 | Boundary | Responsive layout @ 768px (tablet) | Browser viewport set to 768px | 1. Navigate to `/dashboard`<br/>2. Observe tile grid | Tiles render in 2x2 grid; no horizontal scroll | P2 |
| TC-FR004-017 | NFR-002 | Boundary | Responsive layout @ 1024px (laptop) | Browser viewport set to 1024px | 1. Navigate to `/dashboard`<br/>2. Observe tile grid and panel layout | Tiles render in 4x1 row; Recent Claims and Quick Actions side-by-side | P3 |
| TC-FR004-018 | NFR-002 | Boundary | Responsive layout @ 1920px (desktop) | Browser viewport set to 1920px | 1. Navigate to `/dashboard`<br/>2. Inspect content max-width | Tiles render in 4x1 row; content area capped at configured max-width; no horizontal overflow | P2 |
| TC-FR004-019 | BR-002 | Exception | Single tile widget timeout degrades gracefully | Total Annual Premium service times out after 10s | 1. Navigate to `/dashboard`<br/>2. Wait for widget timeout | Premium widget shows "Unable to load total premium. Retry"; other tiles, Recent Claims, and Quick Actions all render normally | P1 |
| TC-FR004-020 | BR-003 | Exception | Stale cache older than 5 minutes is invalidated | Dashboard counts were cached 6 minutes ago | 1. Navigate to `/dashboard`<br/>2. Inspect network requests | A fresh policy-summary API request is issued; counts reflect current backend state | P3 |
| TC-FR004-021 | Security | Security | Dashboard data scoped to logged-in user only | Customer A owns `KP-100001` / `CL-100001`; Customer B owns `KP-200001` / `CL-200001` | 1. Log in as Customer B<br/>2. Navigate to `/dashboard`<br/>3. Inspect rendered data<br/>4. Issue direct API request as B for `KP-100001` | Customer B never sees `KP-100001` or `CL-100001`; tile counts reflect only B's data; direct API request for A's policy returns 403 or 404 | P1 |
| TC-FR004-022 | Security | Security | Unauthenticated request to /dashboard redirects to /login | No active session | 1. Open browser with no session cookie<br/>2. Navigate to `/dashboard` | Response redirects to `/login`; no dashboard data is returned in HTML or JSON | P1 |
| TC-FR004-023 | NFR-003 | Positive | ARIA roles and labels on policy summary tiles | User on `/dashboard` | 1. Inspect each tile via accessibility tooling<br/>2. Verify welcome banner role | Each tile has role `button` or `link` and an aria-label like "5 Active Policies"; welcome banner is inside `role="banner"` or `role="region"` | P2 |
| TC-FR004-024 | NFR-003 | Positive | Keyboard navigation through quick action links | User on `/dashboard` | 1. Press Tab repeatedly from page top<br/>2. Verify visible focus indicator<br/>3. Press Enter on a focused quick action link | Focus traverses each quick action in DOM order with a visible focus ring; pressing Enter activates the link and navigates to its route | P2 |

## QA Review Checklist

### Step 1: Coverage Review
- [ ] All acceptance criteria (AC-001..AC-008) have at least one positive test case
- [ ] All required dashboard widgets (welcome, tiles, premium, claims, quick actions, banner, notifications) have a "missing data" or "broken data" negative case (TC-FR004-009, TC-FR004-010, TC-FR004-019)
- [ ] All policy status values (Active / Pending / Expired / Renewals Due) are exercised in TC-FR004-002 and TC-FR004-009
- [ ] Security scenarios cover authentication-gated route access and per-user data isolation (TC-FR004-021, TC-FR004-022)
- [ ] Known defects (BUG-NNN) are explicitly covered — N/A for this scope (no documented bugs)

### Step 2: Quality Review
- [ ] Each test case has a clear, single expected result
- [ ] Preconditions are specific and achievable (seeded counts, viewport width, cache age, API failure mode)
- [ ] Steps are action-oriented and not implementation-specific (no DOM selectors, no SQL)
- [ ] Test data is realistic and varied (different customer fixtures, different claim counts, both singular and plural renewal scenarios)

### Step 3: BDD Review
- [ ] Each scenario is independently runnable (re-seeds its own data preconditions)
- [ ] Background steps (login + navigate to `/dashboard`) apply to all scenarios in the file
- [ ] Step definitions can be reused across the existing `dashboard.feature` file
- [ ] Data tables / `Examples:` are used for multi-value inputs (TC-FR004-005 quick action routes, TC-FR004-004 claim ordering)

### Step 4: Refinement Prompts
Use prompts of the form:

```
Review the generated test cases in docs/test-cases/FR-004-Dashboard-test-cases.md. Identify gaps for AC-008 (notifications). Add 2 boundary tests around the unread-count threshold (e.g. 0 unread vs 1 unread, 3 unread vs 4 unread). Rewrite TC-FR004-019 to specify the exact retry-button text and ARIA attributes. Convert TC-FR004-015..018 to a single Scenario Outline with viewport widths in an Examples table. Verify all test case IDs follow the TC-FR004-NNN pattern.
```
