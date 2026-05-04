# FR-001 Authentication — Test Cases

This document defines comprehensive test coverage for **FR-001 User Authentication** in the Kemper Insurance portal. It validates the role-aware login flow (Agent, Customer, Admin), input validation, account lockout protection, session persistence, logout, and security controls covering acceptance criteria AC-001..AC-010 and business rules BR-001..BR-005.

## Scope & Traceability

| Reference | Description | Test Case IDs |
|-----------|-------------|---------------|
| AC-001 | Valid credentials authenticate and redirect to dashboard within 5s | TC-FR001-001, TC-FR001-002, TC-FR001-003 |
| AC-002 | Personalized welcome message with first name | TC-FR001-001, TC-FR001-002 |
| AC-003 | Role-based access differentiation (Agent / Customer / Admin) | TC-FR001-001, TC-FR001-002, TC-FR001-003 |
| AC-004 | Generic error for invalid password (no field disclosure) | TC-FR001-006 |
| AC-005 | Generic error for unknown email (no enumeration) | TC-FR001-007 |
| AC-006 | Inline validation on empty email field | TC-FR001-008, TC-FR001-010 |
| AC-007 | Inline validation on empty password field | TC-FR001-009, TC-FR001-010 |
| AC-008 | Account lockout after 5 consecutive failures within 15 min | TC-FR001-011, TC-FR001-012 |
| AC-009 | Session persists across refresh; max 60 min inactivity | TC-FR001-004, TC-FR001-013, TC-FR001-014 |
| AC-010 | Logout invalidates session and blocks back-button access | TC-FR001-005, TC-FR001-021 |
| BR-002 | Passwords never logged or echoed in URLs/logs | TC-FR001-016, TC-FR001-017, TC-FR001-019 |
| BR-003 | Authentication events written to audit log | TC-FR001-012, TC-FR001-020 |
| NFR-002 | Auth resilience — service-unavailable handling | TC-FR001-015 |

## Coverage Matrix

| Sub-area | Positive | Negative | Boundary | Exception | Security | Total |
|----------|---------|---------|---------|----------|---------|-------|
| Role-based login | 3 | 0 | 0 | 0 | 0 | 3 |
| Field validation | 0 | 5 | 0 | 0 | 0 | 5 |
| Account lockout | 0 | 0 | 2 | 0 | 0 | 2 |
| Session management | 2 | 0 | 2 | 0 | 2 | 6 |
| Service availability | 0 | 0 | 0 | 1 | 0 | 1 |
| Input security | 0 | 0 | 0 | 0 | 4 | 4 |
| **Totals** | **5** | **5** | **4** | **1** | **6** | **21** |

## BDD Scenarios

```gherkin
# =============================================================================
# Feature: FR-001 Authentication — Comprehensive Test Coverage
# Source: test-automation/src/test/resources/requirements/FR-001-Authentication.md
# =============================================================================

@auth @authentication @fr001
Feature: Kemper Portal Authentication
  As the Kemper Insurance portal security system
  I want to authenticate users by role with strong protections
  So that authorized agents, customers, and admins can safely access the portal

  Background:
    Given the user is on the Kemper Insurance login page
    And the authentication service is healthy

  # ---------------------------------------------------------------------------
  # POSITIVE
  # ---------------------------------------------------------------------------

  # Validates: AC-001, AC-002, AC-003
  @positive @smoke @critical @auth @agent
  Scenario: TC-FR001-001 Successful login as Agent
    Given a valid agent account exists with email "sarah.johnson@kemper-agent.com"
    When the user enters email "sarah.johnson@kemper-agent.com" and password "Agent@Secure2024!"
    And the user clicks the Sign In button
    Then the user should be redirected to the dashboard within 5 seconds
    And the dashboard should display a welcome message "Welcome back, Sarah"
    And the navigation bar should show the role "Agent"

  # Validates: AC-001, AC-002, AC-003
  @positive @smoke @critical @auth @customer
  Scenario: TC-FR001-002 Successful login as Customer
    Given a valid customer account exists with email "michael.chen@gmail.com"
    When the user enters email "michael.chen@gmail.com" and password "Customer@Pass2024#"
    And the user clicks the Sign In button
    Then the user should be redirected to the dashboard within 5 seconds
    And the dashboard should display a welcome message "Welcome back, Michael"
    And the navigation bar should show the role "Customer"

  # Validates: AC-001, AC-003
  @positive @regression @auth @admin
  Scenario: TC-FR001-003 Successful login as Admin
    Given a valid admin account exists with email "admin@kemper.com"
    When the user enters email "admin@kemper.com" and password "Admin@KemperIT2024$"
    And the user clicks the Sign In button
    Then the user should be redirected to the dashboard within 5 seconds
    And the navigation bar should show the role "Admin"
    And admin-only navigation items should be visible

  # Validates: AC-009
  @positive @regression @auth @session
  Scenario: TC-FR001-004 Session persists after page refresh within timeout window
    Given the user is logged in as "sarah.johnson@kemper-agent.com"
    And the user is on the dashboard
    When the user refreshes the page
    Then the user should remain authenticated
    And the dashboard should reload without prompting for credentials

  # Validates: AC-010
  @positive @regression @critical @auth @logout
  Scenario: TC-FR001-005 Logout returns user to login page and invalidates session
    Given the user is logged in as "sarah.johnson@kemper-agent.com"
    And the user is on the dashboard
    When the user clicks the "Log Out" button
    Then the user should be redirected to the login page
    And subsequent navigation to "/dashboard" should redirect to "/login"
    And the browser back button should not restore the dashboard view

  # ---------------------------------------------------------------------------
  # NEGATIVE
  # ---------------------------------------------------------------------------

  # Validates: AC-004
  @negative @regression @auth @invalid-credentials
  Scenario: TC-FR001-006 Invalid password shows generic error
    Given a valid agent account exists with email "sarah.johnson@kemper-agent.com"
    When the user enters email "sarah.johnson@kemper-agent.com" and password "WrongPassword@999"
    And the user clicks the Sign In button
    Then the error message "Invalid email or password. Please try again." should be displayed
    And the user should remain on the login page
    And the response should not indicate which field is incorrect

  # Validates: AC-005
  @negative @regression @auth @invalid-credentials
  Scenario: TC-FR001-007 Unknown email address shows generic error
    When the user enters email "notauser@doesnotexist.com" and password "AnyPassword123!"
    And the user clicks the Sign In button
    Then the error message "Invalid email or password. Please try again." should be displayed
    And the user should remain on the login page

  # Validates: AC-006
  @negative @regression @auth @field-validation
  Scenario: TC-FR001-008 Empty email field shows inline validation error
    When the user leaves the email field empty
    And the user enters password "AnyPassword123!"
    And the user clicks the Sign In button
    Then an inline validation error "Email address is required." should appear under the email field
    And the user should remain on the login page

  # Validates: AC-007
  @negative @regression @auth @field-validation
  Scenario: TC-FR001-009 Empty password field shows inline validation error
    When the user enters email "sarah.johnson@kemper-agent.com"
    And the user leaves the password field empty
    And the user clicks the Sign In button
    Then an inline validation error "Password is required." should appear under the password field
    And the user should remain on the login page

  # Validates: AC-006, AC-007
  @negative @regression @auth @field-validation
  Scenario: TC-FR001-010 Both fields empty shows both validation errors
    When the user leaves the email field empty
    And the user leaves the password field empty
    And the user clicks the Sign In button
    Then an inline validation error "Email address is required." should appear under the email field
    And an inline validation error "Password is required." should appear under the password field
    And no authentication request should be sent to the server

  # ---------------------------------------------------------------------------
  # BOUNDARY
  # ---------------------------------------------------------------------------

  # Validates: AC-008 — boundary just below threshold
  @boundary @regression @critical @auth @lockout
  Scenario: TC-FR001-011 4 consecutive failures still allow another attempt
    Given the account "lockout.test@kemper.com" has 0 failed attempts in the last 15 minutes
    When the user fails to log in 4 times in a row with email "lockout.test@kemper.com"
    Then the account should NOT be locked
    And the user should be allowed to submit a 5th attempt
    And a remaining-attempts warning "1 attempt remaining" should be displayed

  # Validates: AC-008 — boundary at threshold
  @boundary @regression @critical @auth @lockout @security
  Scenario: TC-FR001-012 5th consecutive failure locks the account
    Given the account "lockout.test@kemper.com" already has 4 failed attempts in the last 15 minutes
    When the user submits one more incorrect password for "lockout.test@kemper.com"
    Then the lockout message "Your account has been temporarily locked. Please contact support or try again in 30 minutes." should be displayed
    And subsequent valid-credential attempts should also be rejected during the lockout window
    And a "lockout" event should be written to the security audit log

  # Validates: AC-009 — boundary just below timeout
  @boundary @regression @auth @session
  Scenario: TC-FR001-013 Session is still active at 59 minutes of inactivity
    Given the user is logged in as "sarah.johnson@kemper-agent.com"
    And the user has been inactive for 59 minutes
    When the user navigates to "/dashboard"
    Then the user should remain authenticated
    And the dashboard should load without redirecting to login

  # Validates: AC-009 — boundary at timeout
  @boundary @regression @auth @session
  Scenario: TC-FR001-014 Session expires at 60 minutes of inactivity
    Given the user is logged in as "sarah.johnson@kemper-agent.com"
    And the user has been inactive for 60 minutes
    When the user navigates to "/dashboard"
    Then the user should be redirected to the login page
    And a "Session expired. Please sign in again." notification should be displayed

  # ---------------------------------------------------------------------------
  # EXCEPTION
  # ---------------------------------------------------------------------------

  # Validates: NFR-002 / BR-002 graceful degradation
  @exception @regression @auth @error-handling
  Scenario: TC-FR001-015 Authentication service is unavailable
    Given the authentication service is unavailable
    When the user enters email "sarah.johnson@kemper-agent.com" and password "Agent@Secure2024!"
    And the user clicks the Sign In button
    Then a user-friendly error "Service temporarily unavailable. Please try again in a few minutes." should be displayed
    And the email field value should be preserved on the form
    And the password field should be cleared
    And no partially authenticated session should be created

  # ---------------------------------------------------------------------------
  # SECURITY
  # ---------------------------------------------------------------------------

  # Validates: BR-002, AC-004 (no enumeration)
  @security @regression @critical @auth
  Scenario Outline: TC-FR001-016 SQL injection in email field is safely rejected
    When the user enters email "<email_payload>" and password "anything"
    And the user clicks the Sign In button
    Then the error message "Invalid email or password. Please try again." should be displayed
    And no SQL error should be returned to the client
    And the database "users" table should remain intact

    Examples:
      | email_payload         |
      | admin'--              |
      | ' OR '1'='1           |
      | '; DROP TABLE users;--|

  # Validates: BR-002, AC-004
  @security @regression @critical @auth
  Scenario: TC-FR001-017 SQL injection in password field is safely rejected
    When the user enters email "sarah.johnson@kemper-agent.com" and password "' OR '1'='1"
    And the user clicks the Sign In button
    Then the error message "Invalid email or password. Please try again." should be displayed
    And no SQL error should be returned to the client
    And the user should remain on the login page

  # Validates: input sanitization
  @security @regression @auth
  Scenario: TC-FR001-018 XSS payload in email field is escaped
    When the user enters email "<script>alert('xss')</script>" and password "AnyPassword123!"
    And the user clicks the Sign In button
    Then no script alert should execute in the browser
    And the error message "Invalid email or password. Please try again." should be displayed
    And the page should escape the payload as plain text in any echoed location

  # Validates: BR-002
  @security @regression @critical @auth
  Scenario: TC-FR001-019 Password is never echoed in URL, network logs, or browser history
    When the user enters email "sarah.johnson@kemper-agent.com" and password "Agent@Secure2024!"
    And the user clicks the Sign In button
    Then the request must use POST (not GET) to "/api/auth/login"
    And the password value must not appear in the URL or query string
    And the password value must not appear in the application access logs
    And the password value must not appear in the browser console

  # Validates: session-fixation defence
  @security @regression @auth @session
  Scenario: TC-FR001-020 Session token is rotated on successful login
    Given the user has an unauthenticated session token "S1"
    When the user successfully logs in as "sarah.johnson@kemper-agent.com"
    Then the new authenticated session token must differ from "S1"
    And subsequent requests using "S1" should be rejected as unauthenticated
    And a "login_success" event should be written to the security audit log

  # Validates: AC-010
  @security @regression @critical @auth @logout
  Scenario: TC-FR001-021 Logout invalidates session token server-side
    Given the user is logged in as "sarah.johnson@kemper-agent.com" with session token "S2"
    When the user clicks the "Log Out" button
    Then a request to any protected API using token "S2" must return 401 Unauthorized
    And no protected page should render its data via that token after logout
```

## Traditional Test Cases

| Test Case ID | AC/Rule | Type | Title | Preconditions | Steps | Expected Result | Priority |
|--------------|---------|------|-------|---------------|-------|-----------------|----------|
| TC-FR001-001 | AC-001, AC-002, AC-003 | Positive | Successful login as Agent | Agent account `sarah.johnson@kemper-agent.com` exists and is active | 1. Open `/login`<br/>2. Enter email `sarah.johnson@kemper-agent.com`<br/>3. Enter password `Agent@Secure2024!`<br/>4. Click Sign In | Redirected to `/dashboard` within 5s; welcome message "Welcome back, Sarah"; nav bar shows role `Agent` | P1 |
| TC-FR001-002 | AC-001, AC-002, AC-003 | Positive | Successful login as Customer | Customer account `michael.chen@gmail.com` exists and is active | 1. Open `/login`<br/>2. Enter email `michael.chen@gmail.com`<br/>3. Enter password `Customer@Pass2024#`<br/>4. Click Sign In | Redirected to `/dashboard` within 5s; welcome message "Welcome back, Michael"; nav bar shows role `Customer` | P1 |
| TC-FR001-003 | AC-001, AC-003 | Positive | Successful login as Admin | Admin account `admin@kemper.com` exists | 1. Open `/login`<br/>2. Enter email `admin@kemper.com`<br/>3. Enter password `Admin@KemperIT2024$`<br/>4. Click Sign In | Redirected to `/dashboard` within 5s; nav bar shows role `Admin`; admin-only menu items visible | P1 |
| TC-FR001-004 | AC-009 | Positive | Session persists after page refresh | User logged in as agent and on `/dashboard` | 1. Press F5 to refresh<br/>2. Observe page state | User remains authenticated; dashboard reloads without prompting for credentials | P2 |
| TC-FR001-005 | AC-010 | Positive | Logout returns to login page and invalidates session | User logged in and on `/dashboard` | 1. Click `Log Out` button<br/>2. After redirect, click browser Back button<br/>3. Manually navigate to `/dashboard` | Redirected to `/login`; back button does not restore dashboard view; manual `/dashboard` redirects to `/login` | P1 |
| TC-FR001-006 | AC-004 | Negative | Invalid password shows generic error | Account `sarah.johnson@kemper-agent.com` exists | 1. Enter email `sarah.johnson@kemper-agent.com`<br/>2. Enter password `WrongPassword@999`<br/>3. Click Sign In | Error "Invalid email or password. Please try again." displayed; user stays on `/login`; response does not indicate which field was wrong | P1 |
| TC-FR001-007 | AC-005 | Negative | Unknown email shows generic error | Email `notauser@doesnotexist.com` does NOT exist in users table | 1. Enter email `notauser@doesnotexist.com`<br/>2. Enter password `AnyPassword123!`<br/>3. Click Sign In | Same generic error "Invalid email or password. Please try again." displayed; user stays on `/login` | P1 |
| TC-FR001-008 | AC-006 | Negative | Empty email shows inline validation | On `/login` page | 1. Leave email field empty<br/>2. Enter password `AnyPassword123!`<br/>3. Click Sign In | Inline validation "Email address is required." shown under email field; no auth request sent | P2 |
| TC-FR001-009 | AC-007 | Negative | Empty password shows inline validation | On `/login` page | 1. Enter email `sarah.johnson@kemper-agent.com`<br/>2. Leave password field empty<br/>3. Click Sign In | Inline validation "Password is required." shown under password field; no auth request sent | P2 |
| TC-FR001-010 | AC-006, AC-007 | Negative | Both fields empty shows both validation errors | On `/login` page | 1. Leave both fields empty<br/>2. Click Sign In | Both inline validation errors shown; no network request issued | P2 |
| TC-FR001-011 | AC-008 | Boundary | Lockout threshold — 4 failures still allowed | Account `lockout.test@kemper.com` exists; 0 failed attempts in window | 1. Submit incorrect password 4 times within 15 min | Account NOT locked; user can attempt a 5th time; warning "1 attempt remaining" displayed | P1 |
| TC-FR001-012 | AC-008, BR-003 | Boundary | Lockout threshold — 5th failure locks account | Account `lockout.test@kemper.com` has 4 failed attempts in window | 1. Submit incorrect password one more time | Lockout message "Your account has been temporarily locked. Please contact support or try again in 30 minutes." displayed; even valid credentials rejected during 30-min window; `lockout` event written to audit log | P1 |
| TC-FR001-013 | AC-009 | Boundary | Session active at 59 minutes of inactivity | User logged in; clock advanced to 59 min idle | 1. Navigate to `/dashboard` | User remains authenticated; dashboard renders without redirect | P2 |
| TC-FR001-014 | AC-009 | Boundary | Session expires at 60 minutes of inactivity | User logged in; clock advanced to 60 min idle | 1. Navigate to `/dashboard` | Redirected to `/login`; "Session expired. Please sign in again." notification shown | P2 |
| TC-FR001-015 | NFR-002 | Exception | Auth service unavailable shows graceful error | Backend `/api/auth/login` returns 503 / connection error | 1. Enter valid agent credentials<br/>2. Click Sign In | "Service temporarily unavailable. Please try again in a few minutes." displayed; email value preserved; password cleared; no partially-authenticated session created | P1 |
| TC-FR001-016 | BR-002, AC-004 | Security | SQL injection in email field is rejected | Standard login page available | 1. Enter email `' OR '1'='1`<br/>2. Enter password `anything`<br/>3. Click Sign In<br/>4. Repeat with `admin'--` and `'; DROP TABLE users;--` | Generic invalid-credentials error displayed for all payloads; no SQL error leaked; `users` table remains intact | P1 |
| TC-FR001-017 | BR-002, AC-004 | Security | SQL injection in password field is rejected | Account exists | 1. Enter email `sarah.johnson@kemper-agent.com`<br/>2. Enter password `' OR '1'='1`<br/>3. Click Sign In | Generic invalid-credentials error displayed; no SQL error leaked; user remains on `/login` | P1 |
| TC-FR001-018 | BR-002 | Security | XSS payload in email is escaped | Standard login page available | 1. Enter email `<script>alert('xss')</script>`<br/>2. Enter password `AnyPassword123!`<br/>3. Click Sign In | No script alert executes; payload rendered as escaped text wherever echoed; generic invalid-credentials error displayed | P1 |
| TC-FR001-019 | BR-002 | Security | Password is never echoed in URL, network, or logs | Network/console capture enabled | 1. Submit valid login while capturing network and console traffic<br/>2. Inspect URL bar, request line, application logs, and DevTools console | Login uses POST to `/api/auth/login`; password value absent from URL, query string, access logs, and browser console | P1 |
| TC-FR001-020 | BR-003 | Security | Session token is rotated on successful login | Pre-auth session token `S1` recorded | 1. Successfully log in as agent<br/>2. Capture new session token `S2`<br/>3. Replay an API request using `S1` | `S2` differs from `S1`; replayed request with `S1` returns 401; `login_success` event written to audit log | P1 |
| TC-FR001-021 | AC-010 | Security | Logout invalidates session token server-side | User logged in with token `S2` | 1. Click `Log Out`<br/>2. Replay any protected API request using token `S2` | Replayed request returns 401 Unauthorized; no protected page renders data using token `S2` after logout | P1 |

## QA Review Checklist

### Step 1: Coverage Review
- [ ] All acceptance criteria (AC-001..AC-010) have at least one positive test case
- [ ] All required login fields (email, password) have a "missing required field" negative test case (TC-FR001-008, TC-FR001-009, TC-FR001-010)
- [ ] All authentication state values (authenticated / unauthenticated / locked / expired) are covered in boundary or state-transition tests (TC-FR001-011..014, TC-FR001-021)
- [ ] Security scenarios cover authentication and authorization (SQL injection, XSS, password leakage, session rotation, logout invalidation)
- [ ] Known defects (BUG-NNN) are explicitly covered — N/A for this scope (no documented bugs)

### Step 2: Quality Review
- [ ] Each test case has a clear, single expected result
- [ ] Preconditions are specific and achievable (account exists, attempt counter state, session timer state)
- [ ] Steps are action-oriented (open page, enter value, click button) and not implementation-specific
- [ ] Test data is realistic and varied (agent / customer / admin / lockout / SQL / XSS personas)

### Step 3: BDD Review
- [ ] Each scenario is independently runnable (no test-to-test dependency)
- [ ] Background steps (`on the login page`, `auth service healthy`) apply to all scenarios in the file
- [ ] Step definitions can be reused across the existing `login.feature` and `login_negative.feature` files
- [ ] Data tables (`Examples:`) are used for multi-value SQL-injection inputs (TC-FR001-016)

### Step 4: Refinement Prompts
Use prompts of the form:

```
Review the generated test cases in docs/test-cases/FR-001-Authentication-test-cases.md. Identify gaps for AC-008. Add 2 boundary tests for the 15-minute attempt window (e.g. attempt at 14 min vs 16 min). Rewrite TC-FR001-015 to specify the exact 5xx status code and retry-after header expected. Convert TC-FR001-019..021 to BDD format if not already. Verify all test case IDs follow the TC-FR001-NNN pattern.
```
