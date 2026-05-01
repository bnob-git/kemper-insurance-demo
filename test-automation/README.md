# Kemper Insurance — Test Automation Framework

> **Note for Devin AI Demo**: This is a **legacy Selenium/TestNG/Cucumber BDD** framework intended as the **migration source** in a Selenium → Playwright migration demonstration.

---

## Overview

This repository contains the test automation framework for the **Kemper Insurance web portal**. The framework follows the **Page Object Model (POM)** design pattern and uses **Cucumber BDD** (Gherkin feature files) to express business-readable test scenarios.

**Technology Stack (legacy — pre-migration):**

| Component              | Technology                     | Version     |
|------------------------|--------------------------------|-------------|
| Language               | Java                           | 11          |
| Browser automation     | Selenium WebDriver             | 4.18.x      |
| Test framework         | TestNG                         | 7.9.x       |
| BDD / Feature files    | Cucumber (cucumber-java)       | 7.15.x      |
| Build tool             | Maven                          | 3.9.x       |
| Reporting              | ExtentReports                  | 5.1.x       |
| Driver management      | WebDriverManager (Bonigarcia)  | 5.7.x       |
| Database               | PostgreSQL (JDBC) / H2 (local) | 42.7.x      |
| Test data              | Apache POI (Excel)             | 5.2.x       |
| Logging                | Log4j                          | 1.2.17      |
| ALM integration        | HP ALM REST Client (stub)      | 12.60.1     |

---

## Project Structure

```
test-automation/
├── pom.xml                           # Maven build descriptor
├── testng.xml                        # Full test suite
├── testng-smoke.xml                  # Smoke test suite (fast, ~5 min)
├── testng-regression.xml             # Full regression suite
├── README.md
└── src/
    └── test/
        ├── java/
        │   └── com/kemper/insurance/automation/
        │       ├── CucumberTestRunner.java      # Cucumber + TestNG runner
        │       ├── config/
        │       │   ├── ConfigManager.java       # Config property loader
        │       │   ├── DriverFactory.java       # WebDriver factory (thread-local)
        │       │   └── BrowserConfig.java       # Browser options builder
        │       ├── base/
        │       │   ├── BaseTest.java            # TestNG @Before/@After lifecycle
        │       │   └── BasePage.java            # Reusable Selenium interactions
        │       ├── pages/
        │       │   ├── LoginPage.java
        │       │   ├── DashboardPage.java
        │       │   ├── PolicyListPage.java
        │       │   ├── PolicyDetailPage.java
        │       │   ├── ClaimSubmitPage.java
        │       │   ├── ClaimListPage.java
        │       │   ├── ClaimDetailPage.java
        │       │   ├── NavigationBar.java
        │       │   └── CommonElements.java
        │       ├── stepDefinitions/             # Cucumber step implementations
        │       │   ├── LoginSteps.java
        │       │   ├── PolicySteps.java
        │       │   ├── ClaimSteps.java
        │       │   └── CommonSteps.java
        │       ├── tests/
        │       │   ├── smoke/
        │       │   │   ├── LoginSmokeTest.java
        │       │   │   └── DashboardSmokeTest.java
        │       │   ├── regression/
        │       │   │   ├── AuthRegressionTest.java
        │       │   │   ├── PolicyRegressionTest.java
        │       │   │   └── ClaimRegressionTest.java
        │       │   └── integration/
        │       │       └── PolicyClaimIntegrationTest.java
        │       ├── utils/
        │       │   ├── WaitUtils.java
        │       │   ├── ElementUtils.java
        │       │   ├── ScreenshotUtils.java
        │       │   ├── ReportUtils.java         # ExtentReports integration
        │       │   ├── DatabaseUtils.java       # PostgreSQL / H2 JDBC
        │       │   ├── ExcelUtils.java          # Apache POI Excel reader
        │       │   ├── ALMIntegrationUtils.java # HP ALM stub
        │       │   └── DateUtils.java
        │       ├── listeners/
        │       │   ├── TestListener.java        # TestNG ITestListener
        │       │   └── RetryAnalyzer.java       # Flaky test retry
        │       └── models/
        │           ├── PolicyTestData.java
        │           ├── ClaimTestData.java
        │           └── UserTestData.java
        └── resources/
            ├── config/
            │   ├── config.properties            # Default (local) config
            │   ├── config-staging.properties    # Staging overrides
            │   └── config-prod.properties       # Production overrides
            ├── features/
            │   ├── login/
            │   │   ├── login.feature
            │   │   └── login_negative.feature
            │   ├── policies/
            │   │   ├── policy_management.feature
            │   │   └── policy_detail.feature
            │   ├── claims/
            │   │   ├── claim_submission.feature
            │   │   └── claim_tracking.feature
            │   └── dashboard/
            │       └── dashboard.feature
            ├── testdata/
            │   ├── policies_testdata.xlsx
            │   └── claims_testdata.xlsx
            ├── requirements/
            │   ├── FR-001-Authentication.md
            │   ├── FR-002-PolicyManagement.md
            │   ├── FR-003-ClaimSubmission.md
            │   └── FR-004-Dashboard.md
            ├── reports/                         # Generated HTML reports
            └── screenshots/                     # Failure screenshots
```

---

## Running the Tests

### Prerequisites

- **Java 11** (JDK, not JRE)
- **Maven 3.9+**
- **Google Chrome** (latest stable) — auto-managed by WebDriverManager
- A running instance of the Kemper Insurance portal at `http://localhost:4200`

### Run the full test suite

```bash
mvn clean test
```

### Run only smoke tests

```bash
mvn clean test -P smoke
```

### Run only regression tests

```bash
mvn clean test -P regression
```

### Run against a specific environment

```bash
# Staging
mvn clean test -P staging

# Custom environment + browser
mvn clean test -Denv=staging -Dbrowser=firefox
```

### Run headless (CI/CD)

```bash
mvn clean test -P ci -Dheadless=true
```

### Run Cucumber BDD tests only

```bash
mvn clean test -Dcucumber.filter.tags="@smoke"
mvn clean test -Dcucumber.filter.tags="@regression and not @skip"
```

---

## Configuration

Edit `src/test/resources/config/config.properties` for local settings.

Key configuration parameters:

| Property              | Default                                | Description                        |
|-----------------------|----------------------------------------|------------------------------------|
| `app.url`             | `http://localhost:4200`                | Application base URL               |
| `browser`             | `chrome`                               | Browser to run (chrome/firefox/edge)|
| `headless`            | `false`                                | Enable headless mode               |
| `explicit.wait`       | `20`                                   | WebDriverWait timeout (seconds)    |
| `screenshot.on.failure`| `true`                               | Capture screenshot on test failure |
| `db.url`              | `jdbc:postgresql://localhost:5432/...` | PostgreSQL connection string       |

---

## Test Reports

After test execution, HTML reports are generated at:

```
src/test/resources/reports/KemperInsurance_TestReport_<timestamp>.html
```

Cucumber HTML report:
```
target/cucumber-reports/cucumber-report.html
```

---

## Test Data

Excel-based test data files are in `src/test/resources/testdata/`:

| File                    | Contents                                |
|-------------------------|-----------------------------------------|
| `policies_testdata.xlsx`| Policy creation and validation test data|
| `claims_testdata.xlsx`  | Claim submission and tracking test data |

---

## Architecture Notes

### Why Thread-Local WebDriver?

`DriverFactory` uses `ThreadLocal<WebDriver>` to support **parallel test execution**. Each test thread gets its own isolated browser session, preventing interference between concurrently running tests.

### Explicit Waits Over Implicit

All waiting in `BasePage` uses `WebDriverWait` (explicit waits). Implicit waits are set to a minimal value (10s) as a fallback only. This ensures tests fail fast and predictably rather than masking timing issues.

### Page Object Pattern

Every page in the portal has a corresponding Page Object class that:
1. Declares `@FindBy` element locators
2. Exposes high-level business methods (`loginAs()`, `submitClaim()`, `filterByStatus()`)
3. Never contains assertion logic (assertions belong in test classes or step definitions)

---

## Known Issues / Technical Debt

- Log4j 1.x is used for backward compatibility — **should be migrated to SLF4J/Logback**
- The HP ALM REST client (`ALMIntegrationUtils`) is a stub — full integration requires the MicroFocus ALM SDK JAR
- Thread.sleep() appears in `ElementUtils.highlightElement()` only for visual debugging purposes — **should be removed before production use**
- `config-prod.properties` uses `${ENV_VAR}` placeholder syntax — requires CI pipeline environment variable injection

---

## Migration Target

This framework is the **source** for a planned migration to **Playwright (TypeScript)**. Key migration pain points identified:

1. `Thread.sleep()` usage (even limited) → replaced by Playwright's auto-wait
2. `WebDriverManager` dependency → Playwright bundles its own browser binaries
3. `PageFactory` / `@FindBy` annotations → Playwright uses `page.locator()` pattern
4. Separate `@BeforeMethod`/`@AfterMethod` lifecycle → Playwright fixtures (`test.beforeEach`)
5. `ExtentReports` configuration → Playwright's built-in HTML reporter
6. Log4j 1.x → Standard Playwright logging + console output
