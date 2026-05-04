# Kemper Insurance — Playwright Test Automation

End-to-end test automation suite for the Kemper Insurance portal, written in
TypeScript on top of [Playwright](https://playwright.dev/) and
[Cucumber.js](https://github.com/cucumber/cucumber-js). This framework replaces
the legacy Java/Selenium/TestNG/Cucumber suite at `test-automation/`. The Java
suite is preserved for reference; new test development should happen here.

## Quick start

```bash
cd test-automation-playwright

# 1. Install dependencies
npm ci

# 2. Install browsers (chromium, firefox, webkit)
npm run install:browsers

# 3. Configure environment (copy .env.example → .env and edit)
cp .env.example .env

# 4. Run the smoke suite
npm run test:smoke
```

## Common commands

| Command                  | Purpose                                                 |
|--------------------------|---------------------------------------------------------|
| `npm test`               | Run every Playwright spec on all configured projects    |
| `npm run test:smoke`     | Run `@smoke` tests on chromium only (~5 min)            |
| `npm run test:regression`| Run `@regression` tests across all browsers             |
| `npm run test:integration`| Run `@integration` (serial) tests                      |
| `npm run test:db`        | Run `@db-validation` tests                              |
| `npm run test:bdd`       | Run the Cucumber.js / BDD feature suite                 |
| `npm run test:parallel`  | Force 4-worker parallel execution                       |
| `npm run report`         | Generate and open the Allure report                     |
| `npm run report:html`    | Open the Playwright HTML report                         |
| `npm run typecheck`      | Run `tsc --noEmit` against the project                  |

## Project structure

```
test-automation-playwright/
├── src/
│   ├── components/            # Shared component locators (NavigationBar, …)
│   ├── features/              # Gherkin feature files (reused as-is)
│   ├── fixtures/              # Playwright fixtures (auth, data)
│   ├── models/                # TypeScript interfaces for test data
│   ├── pages/                 # Page Objects (one file per page)
│   ├── step-definitions/      # Cucumber.js step definitions
│   ├── tests/
│   │   ├── smoke/             # Tagged @smoke
│   │   ├── regression/        # Tagged @regression
│   │   └── integration/       # Tagged @integration (serial)
│   └── utils/                 # db, alm.reporter, date, data factories
├── playwright.config.ts       # Project + reporter configuration
├── cucumber.config.ts         # BDD configuration
├── tsconfig.json              # TypeScript strict mode
└── .env / .env.staging / .env.prod
```

## Environment configuration

Configuration lives in `.env`, `.env.staging`, and `.env.prod` files. Selecting
the environment:

```bash
TEST_ENV=staging npm run test:smoke
TEST_ENV=prod    npm run test:smoke
```

Variables consumed:

| Variable        | Used by              | Notes                                      |
|-----------------|----------------------|--------------------------------------------|
| `BASE_URL`      | `playwright.config`  | Default: `http://localhost:4200`           |
| `API_URL`       | helpers              | Default: `http://localhost:8080/api`       |
| `HEADLESS`      | `playwright.config`  | `true` in CI, `false` locally              |
| `DB_*`          | `src/utils/db.util`  | `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD` |
| `ALM_*`         | `src/utils/alm.reporter` | `ALM_BASE_URL`, `ALM_USERNAME`, `ALM_API_TOKEN`, `ALM_DOMAIN`, `ALM_PROJECT` |

Secrets (`DB_PASSWORD`, `ALM_API_TOKEN`, …) are NEVER committed; CI injects
them from the org secret store.

## Reporters

Three reporters run on every Playwright invocation:

1. **Playwright HTML** — `reports/html-report/index.html`
2. **Allure** — `reports/allure-results` → `reports/allure-report` after `npm run report`
3. **ALM Reporter** (`src/utils/alm.reporter.ts`) — POSTs run results to the
   HP ALM REST API for each test annotated with `alm-id`. Set `ALM_API_TOKEN`
   to enable; without a token the reporter logs in dry-run mode.

## ALM mapping

To map a test to its ALM Test Case ID, add an annotation:

```ts
test('FR-001-AC-001: agent login', async ({ page }) => {
  test.info().annotations.push({ type: 'alm-id', description: 'FR-001-AC-001' });
  // ...
});
```

The ALM Reporter reads `alm-id` annotations in `onTestEnd` and POSTs the run
to `/qcbin/rest/domains/${ALM_DOMAIN}/projects/${ALM_PROJECT}/test-runs`.

## Database validation

`src/utils/db.util.ts` exposes a `node-postgres` pool plus typed helpers
(`getPolicyByNumber`, `getClaimStatus`, …) ported from `DatabaseUtils.java`.
Use parameterized queries (`$1`, `$2`) and call `closeDatabasePool()` from a
global `test.afterAll()` hook to release connections.

## Migration notes

This framework was migrated from `test-automation/` (Java/Selenium/TestNG/
Cucumber). Key changes:

- Page objects → `*.page.ts` with `page.locator()` instead of `@FindBy`.
- `Thread.sleep` / `WebDriverWait` removed — Playwright auto-waits.
- ExtentReports → Playwright HTML + Allure.
- `.properties` config → `.env` files.
- ALM stub → custom Playwright `Reporter`.
- Gherkin feature files reused verbatim from
  `test-automation/src/test/resources/features/`.

For the full migration plan and effort estimate see
`MIGRATION_GUIDE.md` Part 3 in the repo root.
