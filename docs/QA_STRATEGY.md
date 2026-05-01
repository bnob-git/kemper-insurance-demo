# Kemper Insurance Portal — QA Strategy & Standards

> This document defines the QA strategy, automation framework standards, and migration guidelines for the Kemper Insurance Portal test automation suite. It is designed to guide both human QA engineers and **Devin AI** when generating, extending, or migrating test scripts.

---

## Table of Contents

1. [Test Case Generation from Requirements](#1-test-case-generation-from-requirements)
2. [Automation Framework Standards](#2-automation-framework-standards)
3. [Selenium to Playwright Migration Checklist](#3-selenium-to-playwright-migration-checklist)

---

# 1. Test Case Generation from Requirements

## 1.1 Overview: Using Devin to Generate Test Cases

Devin AI can read functional requirements documents and generate comprehensive test case suites covering positive, negative, boundary, and exception scenarios. The process involves pointing Devin at a requirements document and asking it to produce structured test cases mapped back to each acceptance criterion.

**Standard Devin Prompt for Test Case Generation:**
```
Read the requirements document at docs/requirements/FR-002_ClaimsProcessing.md.

For each functional requirement and acceptance criterion:
1. Generate positive test cases (happy path)
2. Generate negative test cases (invalid inputs, unauthorized access)
3. Generate boundary test cases (min/max values, edge dates)
4. Generate exception test cases (network failure, DB timeout, concurrent access)
5. For each test case, provide: Test Case ID, Title, Preconditions, Steps, Expected Result, Priority

Output in markdown table format, organized by requirement ID.
Also generate BDD Gherkin scenarios for the top 5 highest-priority test cases.
```

---

## 1.2 Requirement to Test Case Mapping Template

### Template: Single Functional Requirement

```
Requirement ID:   FR-002
Requirement:      Claims Processing
Feature:          Submit and track insurance claims

Acceptance Criteria:
  AC-001: Agent can submit a new claim with policy number, incident date, and description
  AC-002: System validates policy is active before accepting claim
  AC-003: Claim ID is generated and displayed upon successful submission
  AC-004: Agent can view claim status: SUBMITTED, UNDER_REVIEW, APPROVED, DENIED
  AC-005: Claimant receives email notification within 5 minutes of submission
```

### Generated Test Case Table

| TC-ID | Requirement | Type | Title | Priority |
|---|---|---|---|---|
| TC-FR002-001 | AC-001 | Positive | Submit valid claim with all required fields | High |
| TC-FR002-002 | AC-001 | Negative | Submit claim with missing policy number | High |
| TC-FR002-003 | AC-001 | Negative | Submit claim with empty incident description | Medium |
| TC-FR002-004 | AC-001 | Boundary | Submit claim with incident date = today | Medium |
| TC-FR002-005 | AC-001 | Boundary | Submit claim with incident date = policy start date | Medium |
| TC-FR002-006 | AC-001 | Boundary | Submit claim with incident date before policy start date | High |
| TC-FR002-007 | AC-001 | Boundary | Submit claim with description at max character limit (2000 chars) | Low |
| TC-FR002-008 | AC-001 | Boundary | Submit claim with description exceeding max character limit | Medium |
| TC-FR002-009 | AC-002 | Positive | Submit claim for active policy - accepted | High |
| TC-FR002-010 | AC-002 | Negative | Submit claim for expired policy - rejected with message | High |
| TC-FR002-011 | AC-002 | Negative | Submit claim for cancelled policy - rejected with message | High |
| TC-FR002-012 | AC-002 | Negative | Submit claim for pending policy - rejected with message | Medium |
| TC-FR002-013 | AC-003 | Positive | Verify Claim ID generated on successful submission | High |
| TC-FR002-014 | AC-003 | Positive | Verify Claim ID format matches pattern CLM-YYYY-NNNNNN | Medium |
| TC-FR002-015 | AC-004 | Positive | View claim in SUBMITTED status immediately after creation | High |
| TC-FR002-016 | AC-004 | Positive | View claim status transitions: SUBMITTED → UNDER_REVIEW | High |
| TC-FR002-017 | AC-004 | Positive | View claim status transitions: UNDER_REVIEW → APPROVED | High |
| TC-FR002-018 | AC-004 | Positive | View claim status transitions: UNDER_REVIEW → DENIED | High |
| TC-FR002-019 | AC-004 | Negative | Agent cannot modify claim in APPROVED status | High |
| TC-FR002-020 | AC-005 | Positive | Email notification sent within 5 minutes of submission | Medium |
| TC-FR002-021 | AC-005 | Exception | System handles email service failure gracefully | Medium |
| TC-FR002-022 | General | Exception | Submit claim when backend service is unavailable | High |
| TC-FR002-023 | General | Exception | Submit claim during concurrent submissions (race condition) | Low |
| TC-FR002-024 | General | Security | Unauthorized agent cannot view another agent's claims | Critical |
| TC-FR002-025 | General | Security | Agent cannot submit claim without authentication | Critical |

---

## 1.3 Coverage Matrix

Every test suite should achieve coverage across all four scenario types:

```
                    POSITIVE    NEGATIVE    BOUNDARY    EXCEPTION
                    (Happy)     (Invalid)   (Edge)      (Failure)

Policy Management     ✓           ✓           ✓           ✓
Claims Processing     ✓           ✓           ✓           ✓
Quote Generation      ✓           ✓           ✓           ✓
User Management       ✓           ✓           ✓           ✓
```

### Coverage Definitions

| Scenario Type | Definition | Example (Claims) |
|---|---|---|
| **Positive** | Valid inputs, expected happy-path flow completes successfully | Submit valid claim, verify claim ID returned |
| **Negative** | Invalid inputs, unauthorized actions, business rule violations | Submit claim for expired policy |
| **Boundary** | Values at the edge of valid ranges (min, max, ±1) | Incident date = today, incident date = yesterday |
| **Exception** | System failures, network timeouts, concurrent access, service outages | Submit claim when DB is down |

---

## 1.4 BDD Scenario Generation Guidelines

When generating Gherkin scenarios, follow these rules:

### Rules for Devin When Writing BDD Scenarios

1. **Feature file naming:** Use snake_case, matching the functional requirement (e.g., `claims_processing.feature`)
2. **Scenario naming:** Use action-outcome format: `"[Actor] [action] when [condition] and [result]"`
3. **Step reuse:** Check existing step definition files before creating new steps
4. **Data isolation:** Each scenario must set up and tear down its own test data
5. **No shared state:** Scenarios must be independently executable in any order
6. **Background:** Use `Background` only for truly universal preconditions (e.g., login)
7. **Tags:** Apply `@smoke`, `@regression`, `@critical`, `@claims`, `@fr-002` as appropriate

### Sample BDD Scenarios (Generated from FR-002)

```gherkin
@claims @fr-002 @smoke @critical
Feature: Claims Processing
  As an insurance agent
  I want to submit and track claims on behalf of policyholders
  So that customers receive timely claim processing

  Background:
    Given the agent "agent@kemper.com" is logged in
    And the policy "KEM-2024-AUTO-001" exists with status "ACTIVE"

  @positive @tc-fr002-001
  Scenario: Successfully submit a valid claim
    Given the agent navigates to the claims submission page
    When the agent submits a claim with the following details:
      | Field          | Value                        |
      | Policy Number  | KEM-2024-AUTO-001            |
      | Incident Date  | 2024-03-15                   |
      | Description    | Rear-end collision on I-90   |
      | Claim Type     | AUTO_COLLISION               |
    Then a new claim is created with status "SUBMITTED"
    And the claim ID is displayed and matches pattern "CLM-2024-\d{6}"
    And the database record shows status "SUBMITTED" for the new claim

  @negative @tc-fr002-010
  Scenario: Reject claim submission for an expired policy
    Given the policy "KEM-2023-AUTO-999" exists with status "EXPIRED"
    When the agent attempts to submit a claim for policy "KEM-2023-AUTO-999"
    Then the submission is rejected
    And an error message "Policy KEM-2023-AUTO-999 is not active and cannot be used for new claims" is displayed
    And no claim record is created in the database

  @boundary @tc-fr002-005
  Scenario: Submit claim with incident date equal to policy start date
    Given the policy "KEM-2024-AUTO-001" has an effective date of "2024-01-01"
    When the agent submits a claim with incident date "2024-01-01"
    Then the claim is accepted
    And the claim is created with status "SUBMITTED"

  @boundary @tc-fr002-006
  Scenario: Reject claim with incident date before policy effective date
    Given the policy "KEM-2024-AUTO-001" has an effective date of "2024-01-01"
    When the agent submits a claim with incident date "2023-12-31"
    Then the submission is rejected
    And an error message "Incident date cannot be before policy effective date" is displayed

  @exception @tc-fr002-022
  Scenario: Handle graceful degradation when backend is unavailable
    Given the backend API is unavailable
    When the agent attempts to submit a claim
    Then a user-friendly error message "Service temporarily unavailable. Please try again in a few minutes." is displayed
    And the form data is preserved so the agent does not lose their input

  @security @tc-fr002-024
  Scenario: Agent cannot view claims belonging to another agent
    Given "agent-a@kemper.com" has submitted claim "CLM-2024-000001"
    When "agent-b@kemper.com" attempts to access claim "CLM-2024-000001"
    Then access is denied
    And a 403 Forbidden response is returned
```

---

## 1.5 Review and Refinement Process

After Devin generates test cases, follow this review process:

### Step 1: Coverage Review
- [ ] All acceptance criteria have at least one positive test case
- [ ] All required fields have a "missing required field" negative test case
- [ ] All status values are covered in boundary/state transition tests
- [ ] Security scenarios cover authentication and authorization

### Step 2: Quality Review
- [ ] Each test case has a clear, single expected result
- [ ] Preconditions are specific and achievable
- [ ] Steps are action-oriented (not implementation-specific)
- [ ] Test data is realistic and varied

### Step 3: BDD Review
- [ ] Each scenario is independently runnable
- [ ] Background steps apply to all scenarios in the file
- [ ] Step definitions can be reused across feature files
- [ ] Data tables are used for multi-value inputs

### Step 4: Refinement Prompts for Devin
```
Review the generated test cases in docs/test-cases/FR-002-test-cases.md.

1. Identify any gaps in coverage for acceptance criteria AC-005 (email notifications)
2. Add 3 additional boundary test cases for the incident date field
3. Rewrite TC-FR002-022 to be more specific about expected error message content
4. Convert TC-FR002-001 through TC-FR002-005 to BDD Gherkin format
5. Verify all test case IDs follow the pattern TC-FR002-NNN
```

---

# 2. Automation Framework Standards

## 2.1 Page Object Model Standards

The test automation framework follows the **Page Object Model (POM)** pattern. Every page or significant UI component has a corresponding Page Object class.

### Page Object Structure (Playwright TypeScript)

```typescript
// STANDARD STRUCTURE for all Page Objects

import { Page, Locator, expect } from '@playwright/test';

export class [PageName]Page {
  // 1. Page reference
  readonly page: Page;

  // 2. Locators (alphabetical order within each section)
  // Section: Form inputs
  readonly [fieldName]Input: Locator;

  // Section: Buttons
  readonly [actionName]Button: Locator;

  // Section: Display elements
  readonly [elementName]Text: Locator;
  readonly [elementName]Table: Locator;

  // Section: State indicators
  readonly loadingSpinner: Locator;
  readonly errorMessage: Locator;
  readonly successMessage: Locator;

  // 3. Constructor
  constructor(page: Page) {
    this.page = page;
    // Initialize all locators
  }

  // 4. Navigation methods
  async goto(): Promise<void> { }
  async waitForPageLoad(): Promise<void> { }

  // 5. Action methods (one action per method)
  async fill[FieldName](value: string): Promise<void> { }
  async click[ActionName](): Promise<void> { }
  async select[FieldName](option: string): Promise<void> { }

  // 6. Assertion methods (prefixed with "assert")
  async assert[ConditionName](expected: string | number | boolean): Promise<void> { }
  async assertErrorMessage(expected: string): Promise<void> { }
  async assertSuccessMessage(expected: string): Promise<void> { }

  // 7. Query methods (prefixed with "get" or "is")
  async get[DataName](): Promise<string> { }
  async is[ConditionName](): Promise<boolean> { }
}
```

### Example: ClaimsPage.ts

```typescript
import { Page, Locator, expect } from '@playwright/test';

export class ClaimsPage {
  readonly page: Page;

  // Form inputs
  readonly claimTypeSelect: Locator;
  readonly descriptionTextarea: Locator;
  readonly incidentDateInput: Locator;
  readonly policyNumberInput: Locator;

  // Buttons
  readonly cancelButton: Locator;
  readonly submitClaimButton: Locator;

  // Display elements
  readonly claimIdDisplay: Locator;
  readonly claimsTable: Locator;
  readonly claimsTableRows: Locator;

  // State indicators
  readonly errorMessage: Locator;
  readonly loadingSpinner: Locator;
  readonly successBanner: Locator;

  constructor(page: Page) {
    this.page = page;

    this.claimTypeSelect    = page.locator('#claim-type-select');
    this.descriptionTextarea = page.locator('#claim-description');
    this.incidentDateInput  = page.locator('#incident-date');
    this.policyNumberInput  = page.locator('#policy-number-input');

    this.cancelButton       = page.locator('[data-testid="cancel-claim-btn"]');
    this.submitClaimButton  = page.locator('[data-testid="submit-claim-btn"]');

    this.claimIdDisplay     = page.locator('[data-testid="claim-id-display"]');
    this.claimsTable        = page.locator('[data-testid="claims-table"]');
    this.claimsTableRows    = page.locator('[data-testid="claims-table"] tbody tr');

    this.errorMessage       = page.locator('[data-testid="error-message"]');
    this.loadingSpinner     = page.locator('[data-testid="loading-spinner"]');
    this.successBanner      = page.locator('[data-testid="success-banner"]');
  }

  async goto(): Promise<void> {
    await this.page.goto('/claims/new');
    await this.waitForPageLoad();
  }

  async waitForPageLoad(): Promise<void> {
    await this.loadingSpinner.waitFor({ state: 'hidden' });
    await this.submitClaimButton.waitFor({ state: 'visible' });
  }

  async fillClaimForm(data: {
    policyNumber: string;
    incidentDate: string;
    claimType: string;
    description: string;
  }): Promise<void> {
    await this.policyNumberInput.fill(data.policyNumber);
    await this.incidentDateInput.fill(data.incidentDate);
    await this.claimTypeSelect.selectOption({ label: data.claimType });
    await this.descriptionTextarea.fill(data.description);
  }

  async submitClaim(): Promise<void> {
    await this.submitClaimButton.click();
    await this.loadingSpinner.waitFor({ state: 'hidden' });
  }

  async assertClaimIdDisplayed(): Promise<void> {
    await expect(this.claimIdDisplay).toBeVisible();
    const claimId = await this.claimIdDisplay.textContent();
    expect(claimId).toMatch(/CLM-\d{4}-\d{6}/);
  }

  async assertErrorMessage(expected: string): Promise<void> {
    await expect(this.errorMessage).toBeVisible();
    await expect(this.errorMessage).toContainText(expected);
  }

  async assertSuccessMessage(expected: string): Promise<void> {
    await expect(this.successBanner).toBeVisible();
    await expect(this.successBanner).toContainText(expected);
  }

  async assertClaimCount(expected: number): Promise<void> {
    await expect(this.claimsTableRows).toHaveCount(expected);
  }

  async getClaimId(): Promise<string> {
    return (await this.claimIdDisplay.textContent()) || '';
  }
}
```

---

## 2.2 Naming Conventions

### Files and Classes

| Item | Convention | Example |
|---|---|---|
| Page Object file | PascalCase + `Page.ts` | `PolicyListPage.ts` |
| Page Object class | PascalCase + `Page` | `PolicyListPage` |
| Step definition file | camelCase + `.steps.ts` | `claims.steps.ts` |
| Feature file | snake_case + `.feature` | `claims_processing.feature` |
| Test fixture file | camelCase + `.fixture.ts` | `claims.fixture.ts` |
| Utility file | camelCase + `.util.ts` | `db.util.ts` |

### Methods

| Type | Convention | Example |
|---|---|---|
| Navigation | `goto()` | `goto()` |
| Wait | `waitFor[Condition]()` | `waitForPageLoad()` |
| Fill form field | `fill[FieldName](value)` | `fillDescription('Rear-end collision')` |
| Click action | `click[ActionName]()` | `clickSubmitClaim()` |
| Select dropdown | `select[FieldName](option)` | `selectClaimType('AUTO')` |
| Assert visible | `assert[Element]Visible()` | `assertErrorMessageVisible()` |
| Assert content | `assert[Element](expected)` | `assertErrorMessage('Policy expired')` |
| Get value | `get[FieldName]()` | `getClaimId()` |
| Boolean check | `is[Condition]()` | `isSubmitButtonEnabled()` |

### Variables

| Type | Convention | Example |
|---|---|---|
| Page Object instance | camelCase | `claimsPage`, `policyListPage` |
| Test data object | camelCase + `Data` | `validClaimData`, `expiredPolicyData` |
| Locators | camelCase + type suffix | `submitButton`, `claimIdText`, `policyTable` |

---

## 2.3 Reusability Guidelines

### When to Create a New Page Object

Create a new Page Object when:
- A new application page or distinct UI section is added
- A modal/dialog has 3+ interactive elements
- A reusable component appears on multiple pages (extract to a `components/` directory)

### When to Reuse an Existing Page Object

Reuse an existing Page Object when:
- The same UI elements are being tested in a different scenario
- A new step definition exercises the same page actions

### Component-Level Page Objects

For reusable UI components (headers, modals, navigation), create component objects:

```
src/
├── pages/
│   ├── LoginPage.ts
│   ├── PolicyListPage.ts
│   ├── PolicyDetailPage.ts
│   ├── ClaimsPage.ts
│   └── DashboardPage.ts
├── components/
│   ├── NavigationBar.ts      <- Top navigation component
│   ├── ConfirmModal.ts       <- Generic confirm/cancel dialog
│   ├── DataTable.ts          <- Reusable table with sort/filter
│   └── Toast.ts              <- Success/error toast notifications
├── utils/
│   ├── db.util.ts
│   ├── auth.util.ts          <- Login helper functions
│   ├── date.util.ts          <- Date formatting helpers
│   └── alm.reporter.ts
└── fixtures/
    ├── auth.fixture.ts       <- Playwright fixtures for auth state
    └── data.fixture.ts       <- Test data factories
```

### Playwright Fixtures (Avoid Code Duplication)

```typescript
// fixtures/auth.fixture.ts
import { test as base } from '@playwright/test';
import { LoginPage } from '../pages/LoginPage';

type AuthFixtures = {
  agentPage: Page;       // Pre-authenticated as agent
  adminPage: Page;       // Pre-authenticated as admin
  underwriterPage: Page; // Pre-authenticated as underwriter
};

export const test = base.extend<AuthFixtures>({
  agentPage: async ({ browser }, use) => {
    const context = await browser.newContext();
    const page = await context.newPage();
    const loginPage = new LoginPage(page);
    await loginPage.loginAs('agent@kemper.com', 'password123');
    await use(page);
    await context.close();
  },

  adminPage: async ({ browser }, use) => {
    const context = await browser.newContext();
    const page = await context.newPage();
    const loginPage = new LoginPage(page);
    await loginPage.loginAs('admin@kemper.com', 'admin123');
    await use(page);
    await context.close();
  },
});
```

---

## 2.4 Common Utilities Documentation

### db.util.ts — Database Validation

```typescript
// Usage in tests:
import { getPolicyStatus, cleanupTestPolicy, closeDatabasePool } from '../utils/db.util';

test.afterAll(async () => {
  await closeDatabasePool();
});

test('Claim creates DB record', async ({ page }) => {
  const claimsPage = new ClaimsPage(page);
  await claimsPage.goto();
  await claimsPage.fillClaimForm({
    policyNumber: 'KEM-2024-001',
    incidentDate: '2024-03-15',
    claimType: 'AUTO_COLLISION',
    description: 'Test claim for automation',
  });
  await claimsPage.submitClaim();

  const claimId = await claimsPage.getClaimId();
  const dbStatus = await getClaimStatus(claimId);  // Direct DB validation
  expect(dbStatus).toBe('SUBMITTED');
});
```

### auth.util.ts — Authentication Helpers

```typescript
// auth.util.ts
export async function loginAs(page: Page, email: string, password: string): Promise<void> {
  await page.goto('/login');
  await page.locator('#email-input').fill(email);
  await page.locator('#password-input').fill(password);
  await page.locator('[data-testid="login-button"]').click();
  await page.waitForURL('/dashboard');
}

export async function getAuthToken(email: string, password: string): Promise<string> {
  const response = await fetch(`${process.env.API_BASE_URL}/api/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email, password }),
  });
  const data = await response.json();
  return data.token;
}
```

### data.util.ts — Test Data Factories

```typescript
// data.util.ts - Factory functions for test data
export function createValidClaimData(overrides: Partial<ClaimData> = {}): ClaimData {
  return {
    policyNumber: 'KEM-2024-AUTO-001',
    incidentDate: new Date().toISOString().split('T')[0],  // Today
    claimType: 'AUTO_COLLISION',
    description: 'Test claim generated by automation suite',
    ...overrides,
  };
}

export function createExpiredPolicyNumber(): string {
  return 'KEM-2023-EXP-999';
}

export function createBoundaryDescription(length: number): string {
  return 'A'.repeat(length);
}
```

---

## 2.5 How Devin Should Analyze Existing Framework Before Generating New Scripts

When asked to generate new automation scripts, Devin should always follow this analysis sequence:

### Pre-Generation Checklist for Devin

```
Before generating any new test code:

1. READ the BasePage equivalent (if it exists):
   - What common methods are available? (wait, scroll, screenshot, etc.)
   - What constants are defined? (timeouts, URLs)
   - What is the inheritance/composition pattern?

2. READ existing Page Objects:
   - What locator naming patterns are used?
   - What method signatures exist for similar pages?
   - Are there DataTable or form-filling helper patterns?

3. READ existing step definitions:
   - What steps are already implemented and reusable?
   - What step naming conventions are used?
   - How is World/context shared between steps?

4. READ existing feature files:
   - What Background setup patterns are used?
   - What tag conventions are applied?
   - What data table formats are used?

5. READ utility files:
   - What DB query methods exist?
   - What auth/login helpers are available?
   - What data factory methods exist?

Only AFTER this analysis, generate new code that:
- Extends existing base classes (do not duplicate)
- Reuses existing step definitions (do not duplicate)
- Follows the established locator naming pattern
- Uses the same data factory patterns
- Applies the correct tags
```

**Example Devin Prompt:**
```
Analyze the existing test automation framework in test-automation/src/ directory.

Then generate a new Page Object for the QuoteGenerationPage that:
1. Follows the same patterns as the existing PolicyListPage.ts and ClaimsPage.ts
2. Reuses any applicable locators or methods from DataTable.ts component
3. Includes locators for: policy type dropdown, coverage amount input, driver age input,
   vehicle year input, submit button, quote result display
4. Include methods for filling the form, submitting, and asserting the quote result
5. Include 3 test scenarios in a new quote_generation.feature file

Do NOT recreate any existing step definitions. Reference the existing
login steps and navigation steps from their current files.
```

---

## 2.6 Anti-Patterns to Avoid

### Anti-Pattern 1: Thread.sleep / Fixed Waits

```typescript
// BAD - Fixed wait ignores actual app state
await page.waitForTimeout(3000);  // Never do this

// GOOD - Wait for specific element state
await page.locator('[data-testid="loading-spinner"]').waitFor({ state: 'hidden' });
await page.locator('[data-testid="results-table"]').waitFor({ state: 'visible' });
```

### Anti-Pattern 2: Duplicate Locators

```typescript
// BAD - Same locator defined in multiple places
// In ClaimsPage.ts:
this.submitButton = page.locator('#submit-btn');
// In PolicyPage.ts:
this.submitBtn = page.locator('#submit-btn');  // Duplicate!

// GOOD - Extract shared locators to a base component or use consistent locator strategy
// In components/FormActions.ts:
export class FormActions {
  readonly submitButton: Locator;
  readonly cancelButton: Locator;
  constructor(page: Page) {
    this.submitButton = page.locator('[data-testid="submit-btn"]');
    this.cancelButton = page.locator('[data-testid="cancel-btn"]');
  }
}
```

### Anti-Pattern 3: Test Logic in Page Objects

```typescript
// BAD - Assertions inside Page Object methods
async submitForm(): Promise<void> {
  await this.submitButton.click();
  await expect(this.successMessage).toBeVisible();  // WRONG - assertion in POM
}

// GOOD - Page Object returns state; test does assertion
async submitForm(): Promise<void> {
  await this.submitButton.click();
  await this.loadingSpinner.waitFor({ state: 'hidden' });
}

// In the test:
await claimsPage.submitForm();
await claimsPage.assertSuccessMessage('Claim submitted successfully');
```

### Anti-Pattern 4: Shared Mutable State Between Tests

```typescript
// BAD - Tests share state through class-level variables
let sharedClaimId: string;  // Can cause test interference

test('Create claim', async ({ page }) => {
  sharedClaimId = await submitClaim(page);  // Sets shared state
});

test('View claim', async ({ page }) => {
  await viewClaim(page, sharedClaimId);  // Depends on previous test
});

// GOOD - Each test creates its own data
test('View a previously created claim', async ({ page }) => {
  // Set up its own data
  const claimId = await createClaimViaAPI();
  await viewClaim(page, claimId);
  // Clean up its own data
  await deleteClaimViaAPI(claimId);
});
```

### Anti-Pattern 5: XPath Over Semantic Selectors

```typescript
// BAD - Fragile XPath selector
page.locator('//div[@class="container"]//table/tbody/tr[1]/td[3]/button');

// GOOD - Semantic, resilient selectors (in order of preference)
page.getByRole('button', { name: 'Submit Claim' });        // 1st choice: Role
page.getByTestId('submit-claim-btn');                      // 2nd choice: Test ID
page.locator('[data-testid="submit-claim-btn"]');           // 2nd choice (explicit)
page.locator('.submit-claim-button');                      // 3rd choice: CSS class
```

### Anti-Pattern 6: Hardcoded Test Data

```typescript
// BAD - Hardcoded data that breaks if data changes
test('Verify first policy in list', async ({ page }) => {
  await expect(page.locator('.policy-row:first-child .policy-number'))
    .toHaveText('KEM-2024-001');  // Breaks if data changes
});

// GOOD - Dynamic data or seeded predictable test data
test('Verify submitted policy appears in list', async ({ page }) => {
  const policyNumber = await createTestPolicyViaAPI();  // Dynamic
  await policyListPage.searchForPolicy(policyNumber);
  await policyListPage.assertPolicyVisible(policyNumber);
  await deleteTestPolicyViaAPI(policyNumber);  // Cleanup
});
```

---

# 3. Selenium to Playwright Migration Checklist

## 3.1 Pre-Migration Checklist

Complete all items before beginning migration:

- [ ] **Inventory** — List all Page Object files, step definition files, feature files, and utility files
- [ ] **Dependencies** — Document all external dependencies (DBUtil, ALMClient, ReportUtil, TestConfig)
- [ ] **Configuration** — Document all test configuration properties (URLs, credentials, timeouts, browser settings)
- [ ] **CI/CD** — Document the current CI/CD pipeline for test execution (Maven commands, TestNG XML, environment variables)
- [ ] **ALM Integration** — Document ALM API endpoint, authentication, and test result payload format
- [ ] **DB Validation** — Document all DB queries used in test validation
- [ ] **Test Suite Size** — Record current pass/fail counts to compare post-migration
- [ ] **Baseline Screenshots** — Capture baseline UI screenshots for visual regression reference

---

## 3.2 Component-by-Component Migration Tracker

| Component | Type | Status | Owner | Notes |
|---|---|---|---|---|
| `DriverManager.java` | Utility | ⬜ Not Started | - | Replace with Playwright browser/context management |
| `BasePage.java` | Base Class | ⬜ Not Started | - | Replace with shared Playwright fixtures |
| `LoginPage.java` | Page Object | ⬜ Not Started | - | Map to `LoginPage.ts` |
| `PolicyListPage.java` | Page Object | ⬜ Not Started | - | Map to `PolicyListPage.ts` |
| `PolicyDetailPage.java` | Page Object | ⬜ Not Started | - | Map to `PolicyDetailPage.ts` |
| `ClaimsPage.java` | Page Object | ⬜ Not Started | - | Map to `ClaimsPage.ts` |
| `DBUtil.java` | Utility | ⬜ Not Started | - | Map to `db.util.ts` (node-postgres) |
| `ReportUtil.java` | Utility | ⬜ Not Started | - | Replace with Allure + playwright reporter config |
| `ALMClient.java` | Utility | ⬜ Not Started | - | Map to `alm.reporter.ts` |
| `TestConfig.java` | Config | ⬜ Not Started | - | Map to `.env` file + `process.env.*` |
| `PolicyStepDefs.java` | Step Defs | ⬜ Not Started | - | Map to `policy.steps.ts` |
| `ClaimsStepDefs.java` | Step Defs | ⬜ Not Started | - | Map to `claims.steps.ts` |
| `LoginStepDefs.java` | Step Defs | ⬜ Not Started | - | Map to `login.steps.ts` |
| `testng.xml` | Config | ⬜ Not Started | - | Map to `playwright.config.ts` projects |
| `policy_management.feature` | Feature | ⬜ Not Started | - | Reuse Gherkin (minimal changes) |
| `claims_processing.feature` | Feature | ⬜ Not Started | - | Reuse Gherkin (minimal changes) |
| `quote_generation.feature` | Feature | ⬜ Not Started | - | Reuse Gherkin (minimal changes) |

**Status Key:** ⬜ Not Started | 🔄 In Progress | ✅ Complete | ❌ Blocked

---

## 3.3 Integration Preservation Checklist

### Database Integration
- [ ] PostgreSQL connection pool configured in `db.util.ts`
- [ ] All existing DBUtil query methods replicated in TypeScript
- [ ] Connection credentials externalized to `.env` file
- [ ] `closeDatabasePool()` called in `test.afterAll()` to prevent connection leaks
- [ ] DB cleanup methods implemented for all test data created during tests

### ALM Integration
- [ ] ALM API endpoint and token configured as environment variables
- [ ] `ALMReporter` implements Playwright `Reporter` interface
- [ ] Test-to-ALM test case ID mapping via `test.info().annotations`
- [ ] Pass/Fail status mapped correctly (Playwright status → ALM status)
- [ ] ALM reporter registered in `playwright.config.ts`

### Reporting Integration
- [ ] Allure reporter configured in `playwright.config.ts`
- [ ] Screenshots attached on test failure (automatic via `screenshot: 'only-on-failure'`)
- [ ] Traces attached on retry (automatic via `trace: 'on-first-retry'`)
- [ ] Videos attached on retry (automatic via `video: 'on-first-retry'`)
- [ ] Allure report generation script added to `package.json`
- [ ] CI/CD pipeline generates and archives Allure report

---

## 3.4 Post-Migration Validation Steps

After completing the migration, run the following validation sequence:

### Step 1: Smoke Test
```bash
# Run smoke tests only - validates core framework setup
npx playwright test --grep @smoke --project=chromium

# Expected: All @smoke tests pass
```

### Step 2: Full Regression Run
```bash
# Run full suite on all browsers
npx playwright test

# Compare results against Selenium baseline
# Expected: Same or better pass rate
```

### Step 3: DB Validation Check
```bash
# Run tests that include DB validation assertions
npx playwright test --grep @db-validation

# Expected: DB assertions match UI-displayed values
```

### Step 4: ALM Sync Check
```bash
# Run tests with ALM IDs and verify results appear in ALM
npx playwright test --grep @alm-sync

# Then check ALM portal for updated test results
```

### Step 5: Report Validation
```bash
# Generate Allure report
npx allure generate reports/allure-results -o reports/allure-report --clean

# Open and verify:
# - All tests show correct pass/fail status
# - Screenshots are attached to failed tests
# - Test history is tracked
npx allure open reports/allure-report
```

### Step 6: Parallel Execution Validation
```bash
# Run with maximum workers to check for race conditions
npx playwright test --workers=4

# Expected: No flaky tests due to shared state
# If failures occur: check for test isolation issues
```

### Step 7: CI Pipeline Validation
```bash
# Run the full CI pipeline locally to verify
# (mirrors what will run in GitHub Actions)
CI=true npx playwright test --shard=1/2
CI=true npx playwright test --shard=2/2
```

---

*Document maintained by the Kemper Insurance QA Team. For questions or updates, contact qa-team@kemper.com.*
