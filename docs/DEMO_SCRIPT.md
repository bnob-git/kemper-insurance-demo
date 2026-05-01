# Kemper Insurance Portal — Demo Script

**Audience:** Kemper Insurance Engineering & QA Leadership
**Presenter:** [Your Name], Solutions Engineer
**Duration:** ~53 minutes
**Format:** Live screen share with Devin AI session open

---

## Demo Preparation Checklist

Before presenting, ensure:
- [ ] This repository is cloned and open in VS Code
- [ ] A Devin AI session is active and ready
- [ ] The backend is running locally (`mvn tomcat7:run` in `/backend`)
- [ ] The frontend is running locally (`grunt serve` in `/frontend`) 
- [ ] A browser has the AngularJS app open at `http://localhost:9000`
- [ ] All source files referenced in this script are open in VS Code tabs
- [ ] The `test-automation/` directory is visible in the file tree
- [ ] Devin has read access to the repository

---

## Section 1: Introduction (2 minutes)

### What to Say

> "Good [morning/afternoon], everyone. Today I'm going to show you how Devin AI transforms the modernization journey for applications like this Kemper Insurance Portal.
>
> What you're looking at is a representative legacy codebase — AngularJS 1.8 on the front end, Spring MVC 5 on the back end, Selenium for test automation. This is the kind of stack that thousands of enterprise applications are still running today.
>
> Our goal over the next 50 minutes is to show you four specific scenarios where Devin AI provides immediate, measurable value:
>
> 1. **Frontend Migration** — How Devin analyzes AngularJS and generates modern Angular 17 equivalents
> 2. **Backend Migration** — How Devin handles the Spring MVC to Spring Boot 3 conversion, including the notorious javax-to-jakarta namespace change
> 3. **Test Case Generation** — How Devin reads a requirements document and generates comprehensive test coverage
> 4. **Test Automation Migration** — How Devin migrates a Selenium Page Object to a Playwright TypeScript equivalent
>
> These aren't demos of prototype code. They're real migrations on real files in this repository."

### What to Show

Point to the README.md for the architecture diagram.

> "The system has three layers: an AngularJS frontend, a Spring MVC REST API, and an H2/PostgreSQL database. The migration path is well-defined — it's the execution that's expensive and time-consuming. That's where Devin changes the math."

**Key talking points:**
- AngularJS reached End of Life in December 2021 — zero security patches since then
- Log4j 1.x in the backend has known CVEs with no vendor fix
- Manual migration estimate: 37 developer-days. Devin estimate: ~6.5 days

---

## Section 2: Dev Use Case — Frontend Migration (10 minutes)

### 2.1 Show the Problem (3 minutes)

**Open in VS Code:** `frontend/app/components/policy/policy-list.controller.js`

> "Let's start with the frontend. Here's a typical AngularJS controller. Notice a few things:"

Point out these anti-patterns one by one:
1. **`$scope.policies = []`** — "This is `$scope`. It's the core of AngularJS's two-way binding model. The problem is that `$scope` creates hidden reactive chains that are nearly impossible to trace, type-check, or unit test in isolation."
2. **`$rootScope.$broadcast('globalError', error)`** — "Here's a classic anti-pattern — broadcasting events on the root scope. This creates invisible pub/sub dependencies. Any controller anywhere in the app could be listening for 'globalError'. You can't statically analyze who's consuming this event."
3. **`$http.get('/api/policies')`** — "This is the HTTP layer. No TypeScript, no generics — `response.data` is typed as `any`. A typo in a property name fails silently at runtime."

**Open in VS Code:** `frontend/app/components/policy/policy-list.html`

> "And here's the template. `ng-controller` in the HTML, `ng-repeat` without track-by optimization, Bootstrap 3 styles. This all works — but it's not maintainable at scale."

### 2.2 Prompt Devin (4 minutes)

**In the Devin session, type:**
```
Analyze the AngularJS controller at frontend/app/components/policy/policy-list.controller.js
and its template at frontend/app/components/policy/policy-list.html.

Identify all AngularJS anti-patterns present and explain what each one means in the context
of a migration to Angular 17+.

Then generate the Angular 17 equivalent:
1. A standalone PolicyListComponent (TypeScript) using Signals instead of $scope
2. The component template using Angular 17 control flow (@if, @for)
3. A PolicyService (TypeScript) using HttpClient instead of $http
4. Brief explanation of each key change made
```

**While Devin is working, narrate:**
> "Devin is now reading both files, identifying the patterns, and generating the modern equivalents. Notice it doesn't need me to explain what AngularJS is or what Angular 17 looks like — it knows both."

### 2.3 Review Devin's Output (3 minutes)

When Devin returns results, highlight:

1. **`signal<Policy[]>([])`** — "Look at this. Devin replaced `$scope.policies = []` with a typed Signal. `Policy[]` is the type — no more `any`. And when the value changes, Angular automatically re-renders. No `$apply()`, no digest cycle management."

2. **`$rootScope.$broadcast` → `AppStateService`** — "Devin recognized the global event pattern and replaced it with a proper injectable service. Now the dependency is explicit and testable."

3. **`@for (policy of policies(); track policy.id)`** — "The template now uses Angular 17's built-in control flow. The `track` clause is mandatory — Devin added it automatically. Without it, the list re-renders from scratch on every change."

4. **`this.http.get<Policy[]>(this.apiUrl)`** — "The service is now fully typed. If the API returns an unexpected shape, TypeScript catches it at compile time, not in production."

> "What would take a developer 2-3 days to produce — including the refactoring, the testing, the review — Devin did in under 2 minutes. And it's not just a code template. It correctly identified every anti-pattern and addressed each one specifically."

**Suggested follow-up prompt:**
```
Now generate a unit test file for the PolicyListComponent you just created,
covering: successful data load, loading state, error state, and active policy count.
```

---

## Section 3: Dev Use Case — Backend Migration (10 minutes)

### 3.1 Show the Problem (3 minutes)

**Open in VS Code:** `backend/src/main/java/com/kemper/insurance/config/WebAppInitializer.java`

> "On the backend, the first thing you notice is that there's no `main()` method. That's because this is a WAR deployment. The app starts when Tomcat loads it. This `WebAppInitializer` is the programmatic replacement for `web.xml` — it registers the `DispatcherServlet` manually."

**Open in VS Code:** `backend/src/main/java/com/kemper/insurance/config/DatabaseConfig.java`

> "Here's the database configuration. Every single property — the JDBC URL, the username, the password, the connection pool size, the timeout — is hard-coded in a Java `@Bean` method. If we want to change the pool size in production, we recompile and redeploy."

**Open in VS Code:** `backend/src/main/resources/log4j.properties`

> "And here's the logging config — Log4j 1.x. This is not Log4j 2. This is the original Log4j that has known, unpatched CVEs. We need to get off this immediately."

### 3.2 Show the jakarta.* Migration Issue (2 minutes)

**Open in VS Code:** `backend/src/main/java/com/kemper/insurance/model/Policy.java`

> "Now here's the most common Spring Boot 3 migration pitfall. Look at this import: `import javax.persistence.Entity`. Spring Boot 3 requires Jakarta EE 9+, which renamed every single `javax.*` package to `jakarta.*`. This file won't compile under Spring Boot 3."

Run in terminal:
```bash
grep -r "import javax\." backend/src/main/java --include="*.java" | wc -l
```

> "That number — [show result] — is how many import statements need to change. Every single one. In an average enterprise codebase, this is hundreds of files."

### 3.3 Prompt Devin (3 minutes)

**In the Devin session, type:**
```
Analyze the Spring MVC backend configuration in the backend/ directory.

Specifically look at:
- backend/src/main/java/com/kemper/insurance/config/WebAppInitializer.java
- backend/src/main/java/com/kemper/insurance/config/DatabaseConfig.java
- backend/src/main/resources/applicationContext.xml
- backend/src/main/resources/log4j.properties
- backend/pom.xml

Then generate the Spring Boot 3.x equivalent:
1. Updated pom.xml with spring-boot-starter-parent 3.2.3
2. KemperInsuranceApplication.java (main class)
3. application.yml replacing all manual configuration
4. Show what files can be completely deleted

Also scan all Java files for javax.* imports and show which ones need to change to jakarta.*
with the specific replacement for each.
```

### 3.4 Review Devin's Output (2 minutes)

Highlight Devin's output:

1. **The pom.xml changes** — "Look at the before/after. The `<parent>` block with `spring-boot-starter-parent` replaces 15+ manual dependency declarations. Version management, BOM, plugin configuration — all handled."

2. **The KemperInsuranceApplication.java** — "This is the entire application bootstrap. Six lines. Compare that to WebAppInitializer.java which was 30+ lines."

3. **The application.yml** — "Everything that was in DatabaseConfig.java, the XML files, the properties file — it's now in one YAML file. Externalized configuration via `${DB_USERNAME:kemper_user}` — the value after the colon is the default."

4. **The javax list** — "Devin enumerated every import that needs to change. This can be run as an automated sed script — Devin can do that too if we ask."

> "The backend migration is estimated at 10 developer-days manually. With Devin, we're looking at 1.5 days — primarily the time for a developer to review and test Devin's output."

---

## Section 4: QA Use Case — Test Case Generation (8 minutes)

### 4.1 Show the Requirements Document (2 minutes)

**Open in VS Code:** `docs/requirements/FR-002_ClaimsProcessing.md`

> "This is a functional requirements document. It defines what the claims processing feature needs to do — acceptance criteria, validation rules, error messages, business rules. This is the typical input a QA engineer receives."

Point to the document structure:
- AC-001 through AC-005 (acceptance criteria)
- Input validation rules
- Status transition rules

> "A thorough QA engineer will read this and write test cases. A senior QA engineer will cover positive, negative, boundary, and exception scenarios. This typically takes a day or two per requirements document. Let's see what Devin does."

### 4.2 Prompt Devin (3 minutes)

**In the Devin session, type:**
```
Read the functional requirements document at docs/requirements/FR-002_ClaimsProcessing.md.

For every acceptance criterion (AC-001 through AC-005), generate test cases that cover:
1. Positive scenarios (happy path)
2. Negative scenarios (invalid inputs, business rule violations)
3. Boundary scenarios (min values, max values, edge dates)
4. Exception scenarios (service failures, concurrent access, timeouts)
5. Security scenarios (unauthorized access, authentication bypass)

For each test case include:
- Test Case ID (format: TC-FR002-NNN)
- Title
- Preconditions
- Test Steps
- Expected Result
- Priority (Critical/High/Medium/Low)

After generating the test cases, convert the top 5 highest-priority test cases into
BDD Gherkin scenarios following the format in docs/QA_STRATEGY.md.
```

### 4.3 Review and Demonstrate Refinement (3 minutes)

When Devin completes, highlight:

1. **Coverage breadth** — "Devin generated [N] test cases. A manual effort for this document would typically produce 12-15 test cases. Notice it found boundary conditions I didn't explicitly ask for — the incident date at policy start date, at policy end date, one day before policy start."

2. **Security coverage** — "Devin automatically included security scenarios — unauthorized agent viewing another agent's claims, submitting without authentication. These are often overlooked in initial test planning."

3. **BDD Quality** — "Look at the Gherkin. It uses data tables, Background blocks, proper Given/When/Then structure. The scenario names follow the action-outcome format defined in the QA_STRATEGY.md."

**Demonstrate refinement — type:**
```
The test cases look good. Please make these refinements:
1. Add 2 more boundary test cases specifically for the claim description field
   (empty, 1 character, 1999 characters, 2000 characters, 2001 characters)
2. The error message in TC-FR002-010 is too vague. Update it to match the
   exact message format: "Policy [POLICY_NUMBER] is not active"
3. Add a TC-FR002-026 for the scenario where the same agent submits the same
   claim twice within 60 seconds (duplicate submission prevention)
```

> "This is the refinement loop. Devin doesn't just generate — it incorporates feedback instantly. Iteration that would take 30 minutes of back-and-forth with a human QA engineer takes 30 seconds with Devin."

---

## Section 5: QA Use Case — Automation Script Generation (8 minutes)

### 5.1 Show Existing Framework (2 minutes)

**Open in VS Code:** `test-automation/src/main/java/com/kemper/qa/pages/BasePage.java`

> "Before Devin generates anything, let's understand what already exists. BasePage has these utilities — wait for element, take screenshot, get DB connection, verify element text. These are the building blocks."

**Open in VS Code:** `test-automation/src/main/java/com/kemper/qa/pages/PolicyListPage.java`

> "Here's an existing Page Object. Notice the structure — PageFactory initialization, @FindBy annotations, custom wait methods. This is the pattern Devin needs to follow."

**Open in VS Code:** `test-automation/src/test/java/com/kemper/qa/stepdefs/PolicyStepDefs.java`

> "And here are existing step definitions. Some of these steps — the login steps, the navigation steps — can be reused in new test scenarios. We don't want Devin to recreate them."

### 5.2 Prompt Devin (3 minutes)

**In the Devin session, type:**
```
I need to add automated test coverage for the Quote Generation feature.
The feature is accessible at /quotes/new and allows agents to generate
insurance premium quotes.

Before writing any code:
1. Read and analyze the existing framework structure in test-automation/src/
2. Identify all reusable step definitions that could apply to the quote workflow
3. Identify any existing utilities (DB, auth, wait methods) to leverage

Then generate:
1. QuoteGenerationPage.java - Page Object following the EXACT same pattern as
   PolicyListPage.java (same BasePage extension, same @FindBy pattern, same
   custom wait approach)
2. quote_generation.feature - 5 BDD scenarios (1 positive, 2 negative, 1 boundary,
   1 exception) reusing any applicable existing step definitions
3. QuoteStepDefs.java - Only NEW step definitions not already in existing step def files

Do NOT recreate any existing steps. Reference existing ones by exact wording.
```

### 5.3 Review Devin's Output (3 minutes)

Highlight key aspects:

1. **Framework Analysis First** — "Before writing a single line, Devin analyzed the existing framework. It read BasePage, PolicyListPage, the existing step definitions. Now it knows the patterns."

2. **Pattern Consistency** — "Look at QuoteGenerationPage. It extends BasePage — same as PolicyListPage. The @FindBy annotations follow the same pattern. The custom wait method calls `waitForElementVisible` from BasePage — the same method that exists there."

3. **Step Reuse** — "In the feature file, the 'Given the agent is logged in as {string}' step is the same wording as the step in LoginStepDefs.java. Devin didn't recreate it — it reused it. Only the new, quote-specific steps appear in QuoteStepDefs.java."

4. **Anti-patterns avoided** — "Notice there are no `Thread.sleep` calls. No hardcoded URLs. No duplicate locator definitions. Devin followed the QA_STRATEGY.md guidelines."

> "This is where Devin provides enormous value for QA teams. A junior QA automation engineer would need senior review to ensure they're following framework standards. Devin enforces those standards automatically — every time."

---

## Section 6: QA Use Case — Selenium to Playwright Migration (10 minutes)

### 6.1 Show Existing Selenium Page Object (2 minutes)

**Open in VS Code:** `test-automation/src/main/java/com/kemper/qa/pages/PolicyListPage.java`

> "Let's now tackle the migration demo. Here's the PolicyListPage in Selenium Java. Walk through with me:"

Point out:
- **`PageFactory.initElements`** — "All @FindBy elements are initialized eagerly at construction time. If the page isn't loaded yet, this can throw stale element exceptions."
- **`waitForElementVisible(policyRows.get(0))`** — "Before checking count, we need a manual wait. This is a custom wrapper around WebDriverWait. If the timing is off by even 100ms, the test is flaky."
- **`waitForAjax()`** in search — "This is almost certainly a `Thread.sleep` under the hood. We can't know exactly when the AJAX call completes, so we sleep for a fixed duration."
- **DBUtil integration** — "Notice this page object takes the DB connection from a static utility. The test validates both UI and DB state."

**Open in VS Code:** `test-automation/src/main/java/com/kemper/qa/utils/ReportUtil.java`

> "And this is the reporting utility. 60+ lines to set up ExtentReports. ThreadLocal to handle parallel execution. Manual flush at the end of the suite. All of this is boilerplate that has nothing to do with testing the application."

### 6.2 Prompt Devin (4 minutes)

**In the Devin session, type:**
```
Migrate the Selenium Java test automation framework to Playwright TypeScript.

Start with a complete analysis:
1. Read test-automation/src/main/java/com/kemper/qa/pages/PolicyListPage.java
2. Read test-automation/src/main/java/com/kemper/qa/pages/BasePage.java
3. Read test-automation/src/main/java/com/kemper/qa/utils/DBUtil.java
4. Read test-automation/src/main/java/com/kemper/qa/utils/ReportUtil.java
5. Read test-automation/src/main/java/com/kemper/qa/utils/ALMClient.java

Then generate the complete Playwright TypeScript equivalents:
1. src/pages/PolicyListPage.ts - Preserve ALL existing methods and their behavior
2. src/utils/db.util.ts - Preserve ALL existing DB queries, using node-postgres
3. playwright.config.ts - Including Allure reporter setup
4. A brief analysis explaining: what was simplified, what was preserved, what improved

Specifically:
- The DB validation integration must be preserved (tests validate DB state)
- The ALM integration must be preserved (results sync to HP ALM)
- All 4 public methods on PolicyListPage must exist with equivalent behavior
- Remove all Thread.sleep and replace with Playwright auto-wait patterns
```

### 6.3 Review Devin's Output (4 minutes)

Walk through each section:

**PolicyListPage.ts:**
> "First observation — the constructor is simpler. No PageFactory, no eager initialization. Playwright locators are lazy — they're only evaluated when you actually call an action. This alone eliminates 80% of stale element exceptions."

Point to the `waitForPageLoad()` method:
> "Instead of `waitForElementVisible(policyRows.get(0))` — which internally had a WebDriverWait — we have `await this.loadingSpinner.waitFor({ state: 'hidden' })`. Playwright knows to wait until the actual spinner disappears. This is semantically correct — we don't want the page to appear loaded when it's still loading."

Point to the search method:
> "Gone is `waitForAjax()`. Devin replaced it with `await this.waitForPageLoad()` — which waits for the spinner to hide. That's the right signal that the AJAX call completed. No fixed sleeps, no guessing."

**db.util.ts:**
> "The DB utility is now 30 lines instead of 80. Same queries, same connection pooling, but async/await instead of JDBC verbosity. And connection cleanup is explicit — `closeDatabasePool()` is called in `afterAll`."

**playwright.config.ts:**
> "Look at the reporter array. Allure is configured in two lines. The screenshots, traces, and videos are configured in three properties. The entire ReportUtil.java — 60+ lines with ThreadLocal complexity — is replaced by a config file."

> "Let me show you the framework analysis Devin produced:"

Show Devin's analysis section:
- What was simplified (PageFactory → lazy locators, Thread.sleep → auto-wait)
- What was preserved (DB validation, ALM integration, all 4 page methods)
- What improved (parallel-safe by default, built-in trace viewer, 3x faster execution)

> "This is the Devin capability that QA leads find most compelling. It doesn't just translate syntax. It understands why certain patterns existed in Selenium — like `ThreadLocal<ExtentTest>` for parallel execution — and produces the Playwright equivalent that solves the same problem more elegantly."

**Suggested closing prompt for this section:**
```
Now look at the test-automation/src/test/resources/features/policy_management.feature
Gherkin file. Do any step definitions need updating for the Playwright TypeScript version,
or can the Gherkin be reused as-is? If changes are needed, show them.
```

---

## Section 7: Wrap-Up & Q&A (5 minutes)

### 7.1 Summary (2 minutes)

> "Let's recap what we demonstrated today:
>
> **Frontend Migration:** Devin read AngularJS code with $scope, $rootScope events, and jQuery mixing, then generated the Angular 17 equivalent with Signals, typed services, and modern templates. What takes 2-3 days manually took 2 minutes with Devin.
>
> **Backend Migration:** Devin identified the WebAppInitializer boilerplate, the manual DataSource configuration, the Log4j 1.x CVE risk, and the javax-to-jakarta namespace issue across all Java files. It generated the Spring Boot 3 equivalent, including the application.yml that replaces the entire XML configuration. 10 dev-days manually, 1.5 days with Devin.
>
> **Test Case Generation:** Devin read a requirements document and generated [N] test cases with positive, negative, boundary, exception, and security coverage. It produced BDD Gherkin scenarios that follow the project's standards. 1-2 days manually, 10 minutes with Devin — plus instant refinement cycles.
>
> **Test Automation Migration:** Devin analyzed the existing Selenium framework — including non-obvious integrations like DBUtil and ALMClient — and produced a Playwright TypeScript equivalent that preserved all integrations while eliminating every Thread.sleep and PageFactory pattern. 9 dev-days manually, 16 hours with Devin.
>
> **Combined: 37 developer-days manually. ~6.5 days with Devin. An 82% reduction.**"

### 7.2 ROI Framing (1 minute)

> "For a team of 5 engineers working on this migration, that's the difference between 7.5 weeks and less than 2 weeks. But the real ROI isn't just speed — it's quality and consistency. Every piece of code Devin generates follows the team's established patterns. There's no 'this is how Mike does it vs how Sarah does it.' The standards in QA_STRATEGY.md are enforced automatically."

### 7.3 Common Questions (2 minutes)

**Q: Does Devin get it right 100% of the time?**
> "No — and that's by design. Devin produces a high-quality first draft that a developer reviews and approves. The model is: Devin does the heavy lifting, your engineers do the judgment. In our experience, Devin's output is correct and usable 85-90% of the time on the first attempt, with the remaining cases needing focused refinement prompts."

**Q: How does Devin handle code it hasn't seen before?**
> "Devin has broad training on open-source codebases, so it understands AngularJS, Spring MVC, Selenium, and Playwright deeply. When it encounters custom patterns — like your specific DBUtil or ALMClient — it reads the existing code first and adapts. You saw that in the automation script generation demo."

**Q: What about security? Does Devin see our production data?**
> "Devin operates on the code repository, not your production systems. It reads source files, not live databases. All execution happens in isolated environments. For this demo, we're running against a local H2 database with seeded test data — no production connection."

**Q: Can Devin work within our existing Git workflow?**
> "Yes. Devin can be configured to create branches, submit pull requests, and work within your normal code review process. Your engineers review and approve Devin's PRs exactly as they would a colleague's."

---

## Appendix: Suggested Devin Prompts Reference Card

### Frontend Migration
```
Analyze frontend/app/components/[feature]/[controller].js and its template [template].html.
Identify all AngularJS anti-patterns and generate the Angular 17 standalone component equivalent
using Signals, HttpClient, and Angular Material. Include unit tests.
```

### Backend Migration
```
Migrate the backend Spring MVC configuration to Spring Boot 3.2. Generate: updated pom.xml,
KemperInsuranceApplication.java, and application.yml replacing all XML and @Bean configuration.
Also scan all Java files for javax.* imports and provide the jakarta.* replacements.
```

### Test Case Generation
```
Read docs/requirements/[FR-NNN_Feature].md. Generate test cases covering positive, negative,
boundary, exception, and security scenarios for every acceptance criterion. Format as a markdown
table with TC-ID, Title, Preconditions, Steps, Expected Result, Priority. Then convert the
top 5 highest-priority cases to BDD Gherkin.
```

### New Automation Scripts
```
Analyze the existing framework in test-automation/src/. Then generate:
1. [Feature]Page.java following the exact pattern of PolicyListPage.java
2. [feature].feature with 5 scenarios (1 positive, 2 negative, 1 boundary, 1 exception)
   reusing existing step definitions where possible
3. [Feature]StepDefs.java for only new step definitions not already in existing files
```

### Selenium to Playwright Migration
```
Migrate test-automation/src/main/java/com/kemper/qa/pages/[PageName].java from Selenium Java
to Playwright TypeScript. Preserve all existing methods and their behavior. Preserve DB validation
integration (use node-postgres). Remove all Thread.sleep. Follow the Playwright page object
pattern in docs/QA_STRATEGY.md.
```

### Framework-Wide Analysis
```
Analyze the entire test-automation/src/ directory. Identify:
1. All Thread.sleep occurrences and what they should be replaced with
2. All duplicate locator definitions across page objects
3. All missing assertions that should have DB validation
4. Step definitions that could be consolidated
5. Estimated migration effort to Playwright TypeScript
```

---

*Demo script version 1.0 — Kemper Insurance Portal modernization initiative*
