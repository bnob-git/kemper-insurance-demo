# FR-001: Authentication

| Field          | Value                            |
|----------------|----------------------------------|
| **Requirement ID** | FR-001                       |
| **Title**      | User Authentication               |
| **Module**     | Authentication & Session Management |
| **Priority**   | Critical                          |
| **Status**     | Approved                          |
| **Version**    | 2.1                               |
| **Author**     | Kemper Insurance Business Analyst Team |
| **Last Updated** | 2024-01-08                      |

---

## Description

The Kemper Insurance web portal must provide a secure, role-aware authentication system that allows authorized users — including insurance agents, customers, and administrators — to log in and access their respective portal features. The system must enforce strong password policies, implement account lockout protection, and maintain persistent authenticated sessions.

---

## User Roles

| Role       | Description                                                            |
|------------|------------------------------------------------------------------------|
| **Agent**  | Licensed Kemper insurance agent who manages policies and clients        |
| **Customer** | Policyholder who can view their own policies and claims              |
| **Admin**  | Internal Kemper staff with full portal access and user management       |
| **Adjuster** | Claims adjuster with access to claim review and settlement tools     |

---

## Acceptance Criteria

1. **AC-001** — A user with a valid email address and matching password shall be successfully authenticated and redirected to the dashboard page within 5 seconds.

2. **AC-002** — Upon successful login, the portal shall display a personalized welcome message containing the user's first name (e.g., "Welcome back, Sarah").

3. **AC-003** — The system shall differentiate between user roles. Each role shall only have access to features appropriate for that role as defined in the authorization matrix.

4. **AC-004** — When a user enters an incorrect password for an existing account, the system shall display a generic error message: *"Invalid email or password. Please try again."* — without disclosing which field is incorrect (to prevent user enumeration).

5. **AC-005** — When a user enters an email address that does not exist in the system, the system shall display the same generic error message as AC-004.

6. **AC-006** — When a user submits the login form with an empty email field, the email input shall display an inline validation error: *"Email address is required."*

7. **AC-007** — When a user submits the login form with an empty password field, the password input shall display an inline validation error: *"Password is required."*

8. **AC-008** — After **5 consecutive failed login attempts** for the same account within a 15-minute window, the account shall be temporarily locked. A lockout notification shall be displayed: *"Your account has been temporarily locked. Please contact support or try again in 30 minutes."*

9. **AC-009** — An authenticated session shall persist across page refreshes without requiring the user to re-authenticate, for a maximum inactive session period of **60 minutes**.

10. **AC-010** — The session shall be invalidated upon clicking the "Log Out" button. After logout, the user shall be redirected to the login page and prevented from using the browser back button to access the dashboard.

---

## Business Rules

- **BR-001**: Passwords must be a minimum of 12 characters and contain at least one uppercase letter, one lowercase letter, one digit, and one special character.
- **BR-002**: The login page must not log or expose password values in browser console, network traffic, or application logs.
- **BR-003**: All authentication events (successful login, failed attempt, lockout) must be written to the security audit log.
- **BR-004**: The system must support Single Sign-On (SSO) via Kemper's corporate identity provider (Okta) for agent and admin users.
- **BR-005**: Remember Me functionality, when checked, shall extend session persistence to 7 days using a secure, HttpOnly cookie.

---

## Non-Functional Requirements

- **NFR-001 Performance**: The login endpoint shall respond within 2 seconds under normal load (< 100 concurrent users).
- **NFR-002 Security**: All communication between client and server must use TLS 1.2 or higher. Passwords must be hashed using bcrypt with a work factor of ≥ 12.
- **NFR-003 Availability**: The authentication service shall maintain 99.9% uptime per the SLA.
- **NFR-004 Accessibility**: The login form must comply with WCAG 2.1 AA standards, including keyboard navigation and screen reader compatibility.

---

## Test Coverage

| Test ID               | Test Type   | Covered AC    |
|-----------------------|-------------|---------------|
| LoginSmokeTest        | Smoke       | AC-001, AC-002 |
| AuthRegressionTest    | Regression  | AC-003 through AC-010 |
| login.feature         | BDD         | AC-001 through AC-003, AC-009 |
| login_negative.feature| BDD         | AC-004 through AC-008 |
