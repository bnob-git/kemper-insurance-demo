# Kemper Insurance Portal — Legacy Modernization Demo

> **Demo Repository** — This project showcases how [Devin AI](https://devin.ai) accelerates enterprise migration from a legacy insurance management stack to a modern, cloud-ready architecture. All source code, configurations, and tests are representative of real-world patterns found in the insurance industry.

---

## Table of Contents

1. [Project Overview](#project-overview)
2. [Architecture](#architecture)
3. [Current Tech Stack (Legacy)](#current-tech-stack-legacy)
4. [Target Tech Stack (Post-Migration)](#target-tech-stack-post-migration)
5. [Project Structure](#project-structure)
6. [Getting Started](#getting-started)
7. [Running Tests](#running-tests)
8. [Migration Roadmap](#migration-roadmap)
9. [Key Demo Use Cases](#key-demo-use-cases)
10. [Contributing](#contributing)

---

## Project Overview

The **Kemper Insurance Portal** is an internal policy management system used by agents and underwriters to:

- Create, view, and manage insurance policies (auto, home, commercial)
- Process claims and track claim status
- Generate premium quotes and endorsements
- Manage customer profiles and agent assignments
- Run compliance and audit reports

The application was originally built in **2014** using AngularJS and Spring MVC — technologies that were best-in-class at the time but are now end-of-life or approaching it. This repository represents the **starting state** before modernization, and serves as the foundation for demonstrating how Devin AI can dramatically accelerate the migration effort.

### Business Drivers for Migration

| Driver | Detail |
|---|---|
| **Security Risk** | AngularJS reached End of Life on Dec 31, 2021. No security patches. |
| **Log4j 1.x Vulnerability** | Log4j 1.x has known CVEs with no vendor patches available. |
| **Developer Productivity** | Legacy patterns (XML config, `$scope`, boilerplate) slow feature delivery. |
| **Maintainability** | Tightly coupled components, lack of type safety, no modern tooling. |
| **Performance** | AngularJS two-way binding at scale causes UI lag; H2 not fit for production. |
| **Cloud Readiness** | Spring Boot auto-configuration and containerization readiness is required. |

---

## Architecture

### Current Architecture (Legacy)

```
┌─────────────────────────────────────────────────────────────────┐
│                        BROWSER (Client)                         │
│                                                                 │
│   ┌──────────────────────────────────────────────────────────┐  │
│   │              AngularJS 1.8.x Frontend                    │  │
│   │                                                          │  │
│   │   ┌─────────────┐  ┌──────────────┐  ┌───────────────┐  │  │
│   │   │  Controllers │  │   Services   │  │    Directives │  │  │
│   │   │  ($scope)    │  │  ($http/$q)  │  │  (ng-repeat,  │  │  │
│   │   │             │  │              │  │   ng-model)   │  │  │
│   │   └──────┬──────┘  └──────┬───────┘  └───────────────┘  │  │
│   │          │                │                               │  │
│   │   ┌──────▼────────────────▼───────────────────────────┐  │  │
│   │   │           UI-Router + Bootstrap 3 + jQuery         │  │  │
│   │   └───────────────────────────────────────────────────┘  │  │
│   └──────────────────────────────────────────────────────────┘  │
└──────────────────────────────┬──────────────────────────────────┘
                               │  HTTP/REST (JSON)
                               │
┌──────────────────────────────▼──────────────────────────────────┐
│                   Spring MVC 5.3.x Backend                      │
│                   (Deployed on Tomcat 9)                        │
│                                                                 │
│   ┌──────────────┐  ┌──────────────┐  ┌───────────────────────┐ │
│   │  @Controller  │  │  @Service    │  │  Spring Security 5    │ │
│   │  (REST APIs)  │  │  (Business   │  │  (Form Login,         │ │
│   │              │  │   Logic)     │  │   Session-based)      │ │
│   └──────┬───────┘  └──────┬───────┘  └───────────────────────┘ │
│          │                 │                                     │
│   ┌──────▼─────────────────▼──────────────────────────────────┐ │
│   │           Spring Data JPA + Hibernate 5                   │ │
│   │           (EntityManagerFactory via XML config)           │ │
│   └──────────────────────────┬────────────────────────────────┘ │
│                              │  JDBC                            │
│   ┌──────────────────────────▼────────────────────────────────┐ │
│   │   H2 In-Memory (Dev) / PostgreSQL 13 (Prod-like)          │ │
│   └───────────────────────────────────────────────────────────┘ │
│                                                                 │
│   Config: applicationContext.xml, web.xml, log4j.properties     │
└─────────────────────────────────────────────────────────────────┘
```

### Target Architecture (Post-Migration)

```
┌─────────────────────────────────────────────────────────────────┐
│                        BROWSER (Client)                         │
│                                                                 │
│   ┌──────────────────────────────────────────────────────────┐  │
│   │              Angular 17+ Frontend                        │  │
│   │                                                          │  │
│   │   ┌────────────────┐  ┌───────────────┐  ┌───────────┐  │  │
│   │   │  Standalone    │  │  Services     │  │  Angular  │  │  │
│   │   │  Components    │  │  (HttpClient/ │  │  Material │  │  │
│   │   │  (Signals)     │  │  Observables) │  │  UI       │  │  │
│   │   └───────┬────────┘  └───────┬───────┘  └───────────┘  │  │
│   │           │                   │                           │  │
│   │   ┌───────▼───────────────────▼─────────────────────┐    │  │
│   │   │      Angular Router + RxJS + TypeScript          │    │  │
│   │   └─────────────────────────────────────────────────┘    │  │
│   └──────────────────────────────────────────────────────────┘  │
└──────────────────────────────┬──────────────────────────────────┘
                               │  HTTP/REST (JSON) + JWT
                               │
┌──────────────────────────────▼──────────────────────────────────┐
│                  Spring Boot 3.x Backend                        │
│                  (Standalone JAR / Docker)                      │
│                                                                 │
│   ┌──────────────┐  ┌──────────────┐  ┌───────────────────────┐ │
│   │  @RestCtrl   │  │  @Service    │  │  Spring Security 6    │ │
│   │  (REST APIs) │  │  (Business   │  │  (JWT / OAuth2,       │ │
│   │              │  │   Logic)     │  │   Stateless)          │ │
│   └──────┬───────┘  └──────┬───────┘  └───────────────────────┘ │
│          │                 │                                     │
│   ┌──────▼─────────────────▼──────────────────────────────────┐ │
│   │           Spring Data JPA + Hibernate 6                   │ │
│   │           (Auto-configured via application.yml)           │ │
│   └──────────────────────────┬────────────────────────────────┘ │
│                              │  JDBC                            │
│   ┌──────────────────────────▼────────────────────────────────┐ │
│   │              PostgreSQL 15 (Primary)                      │ │
│   │              (Flyway for schema migrations)               │ │
│   └───────────────────────────────────────────────────────────┘ │
│                                                                 │
│   Config: application.yml, SLF4J + Logback                      │
└─────────────────────────────────────────────────────────────────┘
```

---

## Current Tech Stack (Legacy)

### Frontend

| Component | Technology | Version | Notes |
|---|---|---|---|
| Framework | AngularJS | 1.8.3 | **EOL Dec 2021** |
| Routing | UI-Router | 1.0.30 | State-based routing |
| UI Library | Bootstrap | 3.4.1 | **Not actively maintained** |
| DOM Manipulation | jQuery | 3.6.x | Mixed with AngularJS |
| Build Tool | Grunt | 1.5.x | Pre-Webpack era |
| Package Manager | Bower + npm | — | Bower is deprecated |

### Backend

| Component | Technology | Version | Notes |
|---|---|---|---|
| Framework | Spring MVC | 5.3.x | Manual XML/Java config |
| Security | Spring Security | 5.8.x | Form-based, session auth |
| ORM | Spring Data JPA + Hibernate | 5.6.x | XML-configured EMF |
| Database (Dev) | H2 In-Memory | 2.1.x | Non-persistent |
| Database (Prod) | PostgreSQL | 13 | Manual DataSource bean |
| Logging | Log4j | 1.2.17 | **CVE vulnerabilities** |
| Testing | JUnit | 4.13.x | Older assertion style |
| Build | Maven | 3.8.x | Standard |
| Server | Apache Tomcat | 9.0.x | WAR deployment |
| Java Version | Java | 11 | — |

### Test Automation

| Component | Technology | Version | Notes |
|---|---|---|---|
| Browser Automation | Selenium WebDriver | 4.x | Java |
| Test Framework | TestNG | 7.x | XML-based suite config |
| BDD | Cucumber-Java | 7.x | Gherkin step defs in Java |
| Reporting | ExtentReports | 5.x | Custom HTML reports |
| Build / Runner | Maven | 3.8.x | Surefire plugin |
| ALM Integration | HP ALM / QC | — | Custom REST client |

---

## Target Tech Stack (Post-Migration)

### Frontend

| Component | Technology | Version | Notes |
|---|---|---|---|
| Framework | Angular | 17+ | Standalone components, Signals |
| Routing | Angular Router | 17+ | Lazy-loaded route modules |
| UI Library | Angular Material | 17+ | MDC-based components |
| Reactive Programming | RxJS | 7.x | Observables, async pipe |
| Language | TypeScript | 5.x | Strict mode |
| Build Tool | Angular CLI / Vite | — | Fast HMR, esbuild |

### Backend

| Component | Technology | Version | Notes |
|---|---|---|---|
| Framework | Spring Boot | 3.2.x | Auto-configured, executable JAR |
| Security | Spring Security | 6.x | JWT, stateless, lambda DSL |
| ORM | Spring Data JPA + Hibernate | 6.x | `jakarta.*` namespace |
| Database | PostgreSQL | 15 | Flyway schema management |
| Logging | SLF4J + Logback | — | Spring Boot default |
| Testing | JUnit 5 (Jupiter) | 5.10.x | Modern assertions |
| Build | Maven | 3.9.x | — |
| Containerization | Docker + Docker Compose | — | Multi-stage Dockerfile |
| Java Version | Java | 21 (LTS) | Virtual threads ready |

### Test Automation

| Component | Technology | Version | Notes |
|---|---|---|---|
| Browser Automation | Playwright | 1.40+ | TypeScript |
| Test Framework | Playwright Test | — | Built-in test runner |
| BDD | Cucumber.js | 10.x | Gherkin step defs in TS |
| Reporting | Allure + Playwright HTML | — | Rich visual reports |
| Database Validation | pg (node-postgres) | — | Direct DB assertions |
| CI Integration | GitHub Actions | — | Parallel shard execution |

---

## Project Structure

```
kemper-insurance-demo/
│
├── README.md                        # This file
├── MIGRATION_GUIDE.md               # Detailed migration instructions
├── .gitignore
│
├── frontend/                        # AngularJS 1.8.x application
│   ├── app/
│   │   ├── app.module.js            # Main module definition
│   │   ├── app.config.js            # UI-Router state config
│   │   ├── components/
│   │   │   ├── policy/
│   │   │   │   ├── policy-list.controller.js
│   │   │   │   ├── policy-list.html
│   │   │   │   ├── policy-detail.controller.js
│   │   │   │   └── policy-detail.html
│   │   │   ├── claims/
│   │   │   │   ├── claims-list.controller.js
│   │   │   │   └── claims-list.html
│   │   │   ├── quote/
│   │   │   │   ├── quote-form.controller.js
│   │   │   │   └── quote-form.html
│   │   │   └── dashboard/
│   │   │       ├── dashboard.controller.js
│   │   │       └── dashboard.html
│   │   ├── services/
│   │   │   ├── policy.service.js    # $http-based service
│   │   │   ├── claims.service.js
│   │   │   ├── auth.service.js
│   │   │   └── notification.service.js
│   │   └── shared/
│   │       ├── directives/
│   │       └── filters/
│   ├── index.html
│   ├── bower.json
│   ├── package.json
│   └── Gruntfile.js
│
├── backend/                         # Spring MVC 5.3.x application
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/kemper/insurance/
│   │   │   │   ├── controller/      # @Controller REST handlers
│   │   │   │   │   ├── PolicyController.java
│   │   │   │   │   ├── ClaimsController.java
│   │   │   │   │   └── QuoteController.java
│   │   │   │   ├── service/         # @Service business logic
│   │   │   │   ├── repository/      # Spring Data JPA repositories
│   │   │   │   ├── model/           # @Entity JPA entities
│   │   │   │   ├── dto/             # Request/Response DTOs
│   │   │   │   ├── config/          # Manual Spring config classes
│   │   │   │   │   ├── WebAppInitializer.java    # Replaces web.xml
│   │   │   │   │   ├── AppConfig.java
│   │   │   │   │   ├── DatabaseConfig.java       # Manual DataSource
│   │   │   │   │   └── SecurityConfig.java
│   │   │   │   └── exception/
│   │   │   ├── resources/
│   │   │   │   ├── applicationContext.xml        # Legacy XML config
│   │   │   │   ├── log4j.properties              # Log4j 1.x config
│   │   │   │   └── db/
│   │   │   │       └── schema.sql
│   │   │   └── webapp/
│   │   │       └── WEB-INF/
│   │   │           └── web.xml                   # Legacy web descriptor
│   │   └── test/
│   │       └── java/com/kemper/insurance/
│   │           ├── controller/      # JUnit 4 controller tests
│   │           └── service/         # JUnit 4 service tests
│   └── pom.xml
│
├── test-automation/                 # Selenium + TestNG + Cucumber
│   ├── src/
│   │   ├── main/java/com/kemper/qa/
│   │   │   ├── pages/               # Page Object Model (Java)
│   │   │   │   ├── BasePage.java
│   │   │   │   ├── LoginPage.java
│   │   │   │   ├── PolicyListPage.java
│   │   │   │   ├── PolicyDetailPage.java
│   │   │   │   └── ClaimsPage.java
│   │   │   ├── utils/
│   │   │   │   ├── DriverManager.java
│   │   │   │   ├── DBUtil.java      # JDBC DB validation utility
│   │   │   │   ├── ReportUtil.java  # ExtentReports wrapper
│   │   │   │   └── ALMClient.java   # HP ALM REST integration
│   │   │   └── config/
│   │   │       └── TestConfig.java
│   │   └── test/
│   │       ├── java/com/kemper/qa/
│   │       │   └── stepdefs/        # Cucumber step definitions
│   │       │       ├── PolicyStepDefs.java
│   │       │       ├── ClaimsStepDefs.java
│   │       │       └── LoginStepDefs.java
│   │       └── resources/
│   │           ├── features/        # Gherkin feature files
│   │           │   ├── policy_management.feature
│   │           │   ├── claims_processing.feature
│   │           │   └── quote_generation.feature
│   │           └── testng.xml
│   └── pom.xml
│
└── docs/
    ├── QA_STRATEGY.md               # QA strategy and standards
    ├── DEMO_SCRIPT.md               # Presenter demo walkthrough
    └── requirements/
        ├── FR-001_PolicyManagement.md
        ├── FR-002_ClaimsProcessing.md
        ├── FR-003_QuoteGeneration.md
        └── FR-004_UserManagement.md
```

---

## Getting Started

### Prerequisites

| Tool | Version | Purpose |
|---|---|---|
| Java | 11+ | Backend runtime |
| Maven | 3.8+ | Backend build tool |
| Node.js | 18+ | Frontend tooling |
| npm | 9+ | Package manager |
| Git | Any | Version control |

### 1. Clone the Repository

```bash
git clone https://github.com/kemper/insurance-portal-legacy.git
cd kemper-insurance-demo
```

### 2. Run the Backend (Spring MVC)

```bash
cd backend

# Build and package as WAR
mvn clean package -DskipTests

# Run with embedded Tomcat (Maven plugin)
mvn tomcat7:run

# OR deploy the WAR to a local Tomcat instance
cp target/kemper-insurance.war $TOMCAT_HOME/webapps/

# Backend will start on: http://localhost:8080/kemper-insurance
```

**Verify the backend is running:**
```bash
curl http://localhost:8080/kemper-insurance/api/policies
# Expected: [] or a list of seeded policies
```

### 3. Run the Frontend (AngularJS)

```bash
cd frontend

# Install dependencies
npm install
bower install   # requires: npm install -g bower

# Start the development server via Grunt
npm install -g grunt-cli
grunt serve

# Frontend will start on: http://localhost:9000
```

> **Note:** The frontend proxies API calls to `http://localhost:8080/kemper-insurance` via the Grunt dev server config.

### 4. Default Login Credentials

| Username | Password | Role |
|---|---|---|
| `agent@kemper.com` | `password123` | Agent |
| `underwriter@kemper.com` | `password123` | Underwriter |
| `admin@kemper.com` | `admin123` | Admin |

> Credentials are seeded via `backend/src/main/resources/db/data.sql` on H2 startup.

---

## Running Tests

### Backend Unit Tests (JUnit 4)

```bash
cd backend
mvn test

# Run a specific test class
mvn test -Dtest=PolicyServiceTest

# Generate Surefire HTML report
mvn surefire-report:report
# Report at: target/site/surefire-report.html
```

### End-to-End Tests (Selenium + Cucumber)

```bash
cd test-automation

# Ensure the backend and frontend are both running first!

# Run all Cucumber features
mvn test -Dcucumber.filter.tags="@smoke"

# Run specific feature
mvn test -Dcucumber.features="src/test/resources/features/policy_management.feature"

# Run full suite with TestNG XML
mvn test -DsuiteXmlFile=src/test/resources/testng.xml

# Reports generated at:
# target/extent-reports/ExtentReport.html
# target/cucumber-reports/
```

### Running Tests with Specific Browser

```bash
# Chrome (default)
mvn test -Dbrowser=chrome

# Firefox
mvn test -Dbrowser=firefox

# Headless Chrome (for CI)
mvn test -Dbrowser=chrome -Dheadless=true
```

---

## Migration Roadmap

The modernization effort is broken into three parallel workstreams, each targetable with Devin AI:

```
Q1 2025                    Q2 2025                    Q3 2025
┌──────────────────────┐   ┌──────────────────────┐   ┌──────────────────────┐
│  PHASE 1: BACKEND    │   │  PHASE 2: FRONTEND   │   │  PHASE 3: QA         │
│  MODERNIZATION       │   │  MODERNIZATION       │   │  AUTOMATION          │
│                      │   │                      │   │                      │
│  ✓ Spring Boot 3.x   │   │  ✓ Angular 17+       │   │  ✓ Playwright TS     │
│  ✓ jakarta.* migrate │   │  ✓ Standalone comps  │   │  ✓ Cucumber.js       │
│  ✓ application.yml   │──▶│  ✓ Angular Material  │──▶│  ✓ Allure Reports    │
│  ✓ JUnit 5           │   │  ✓ HttpClient        │   │  ✓ DB Validation     │
│  ✓ SLF4J/Logback     │   │  ✓ Angular Router    │   │  ✓ CI/CD Integration │
│  ✓ PostgreSQL/Flyway │   │  ✓ RxJS Observables  │   │                      │
└──────────────────────┘   └──────────────────────┘   └──────────────────────┘
     ~3 weeks effort             ~5 weeks effort             ~3 weeks effort
   (Devin: ~3 days est.)       (Devin: ~5 days est.)       (Devin: ~2 days est.)
```

For detailed migration steps, see [MIGRATION_GUIDE.md](./MIGRATION_GUIDE.md).

---

## Key Demo Use Cases

This repository is structured to showcase **four Devin AI capabilities**:

| # | Use Case | Source Location | Description |
|---|---|---|---|
| 1 | **Frontend Migration** | `frontend/` | Devin analyzes AngularJS patterns and generates Angular 17 equivalents |
| 2 | **Backend Migration** | `backend/` | Devin migrates Spring MVC config to Spring Boot, handles `javax→jakarta` |
| 3 | **Test Case Generation** | `docs/requirements/` | Devin reads FR docs and generates comprehensive BDD test cases |
| 4 | **Automation Script Gen** | `test-automation/` | Devin generates new Playwright scripts, migrates Selenium page objects |

For a step-by-step demo walkthrough, see [docs/DEMO_SCRIPT.md](./docs/DEMO_SCRIPT.md).

---

## Contributing

This is a demo/reference repository. To add new legacy anti-patterns or migration examples:

1. Add the legacy code in the appropriate `frontend/`, `backend/`, or `test-automation/` directory
2. Document the anti-pattern in a code comment starting with `// LEGACY:` or `/* ANTI-PATTERN:`
3. If you have the migrated equivalent, place it alongside with a `// MODERN:` comment or in a `*-migrated` branch
4. Update the relevant section in `MIGRATION_GUIDE.md`

---

*Built for the Kemper Insurance modernization initiative. Powered by [Devin AI](https://devin.ai).*
