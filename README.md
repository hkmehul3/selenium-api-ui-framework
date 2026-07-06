# Enterprise Test Automation Framework — Selenium + REST Assured

A production-grade Java test automation framework combining **UI testing
(Selenium WebDriver)** and **API testing (REST Assured)** — built the way a
platform/QE team would run it in CI, not just a demo script.

REST Assured serves as the code-based, version-controlled replacement for
SoapUI: same API coverage, but readable diffs, code review, and CI integration.

## Why this is "enterprise-grade" and not a toy script

| Concern | How it's handled |
|---|---|
| **Parallel execution** | ThreadLocal `DriverManager`; TestNG `parallel="tests"` runs UI and API suites concurrently without state leaking between threads |
| **Multi-environment** | `config-dev/qa/staging/prod.properties`, selected via `-Denv=`, no code changes needed |
| **Secrets management** | `${ENV_VAR}` placeholders in config resolved from real environment variables — nothing sensitive committed to the repo |
| **Cross-browser** | Chrome / Firefox / Edge via a single `BrowserFactory`, local or remote |
| **Selenium Grid / cloud-ready** | `remote.grid.enabled=true` routes through `RemoteWebDriver`; `docker-compose.yml` spins up a local Grid |
| **Flaky-test resilience** | `RetryAnalyzer` + `RetryListener` auto-retry failed tests up to a configurable limit, without masking real regressions |
| **Observability** | Log4j2 structured logging to console + rolling file; ExtentReports HTML report with embedded screenshots on failure |
| **Test tiering** | `@Test(groups = {"smoke","regression"})` + `testng-smoke.xml` for fast per-commit checks vs. full nightly regression |
| **Data-driven testing** | DataFaker-generated payloads + TestNG `@DataProvider` instead of hardcoded fixtures |
| **Contract checking** | JSON Schema validation on API responses, not just field-by-field assertions |
| **CI/CD** | GitHub Actions: smoke suite on every push/PR, full cross-browser regression matrix nightly and on demand |
| **Exception clarity** | Custom `FrameworkException` / `ElementInteractionException` wrap raw Selenium errors with page-object context |

## Tech Stack

| Layer | Tool |
|---|---|
| UI automation | Selenium WebDriver 4.x |
| API automation | REST Assured 5.x + JSON Schema Validator |
| Test runner | TestNG (parallel, groups, retry, data providers) |
| Driver management | WebDriverManager (local) / Selenium Grid (remote) |
| Reporting | ExtentReports (Spark HTML, embedded screenshots) |
| Logging | Log4j2 (console + rolling file) |
| Test data | DataFaker |
| Containerization | Docker + docker-compose (Selenium Grid) |
| CI/CD | GitHub Actions |
| Build tool | Maven (with dev/qa/staging/prod profiles) |

## Project Structure

```
selenium-api-ui-framework/
├── pom.xml                                  # deps + env profiles + Surefire config
├── testng.xml                               # full regression suite (parallel)
├── testng-smoke.xml                         # fast smoke suite for CI gating
├── .github/workflows/ci.yml                 # smoke on push/PR, regression matrix nightly
├── docker/
│   ├── docker-compose.yml                   # local Selenium Grid (hub + Chrome/Firefox nodes)
│   └── Dockerfile                           # containerized test runner
├── src/
│   ├── main/java/com/framework/
│   │   ├── config/
│   │   │   ├── ConfigReader.java            # env-aware config loader + secret resolution
│   │   │   └── Environment.java             # DEV/QA/STAGING/PROD enum
│   │   ├── factory/
│   │   │   ├── BrowserFactory.java          # local + remote driver creation, 3 browsers
│   │   │   └── DriverManager.java           # ThreadLocal driver lifecycle
│   │   ├── pages/                           # Page Object Model
│   │   │   ├── BasePage.java                # waits + wrapped exceptions
│   │   │   ├── LoginPage.java
│   │   │   └── InventoryPage.java
│   │   ├── api/
│   │   │   ├── ApiClient.java               # REST Assured wrapper
│   │   │   ├── base/BaseApiTest.java
│   │   │   └── models/UserPayload.java
│   │   ├── listeners/
│   │   │   ├── TestExecutionListener.java   # ExtentReports + screenshot-on-failure + logging
│   │   │   ├── RetryAnalyzer.java           # per-test retry logic
│   │   │   └── RetryListener.java           # auto-wires retry onto every @Test
│   │   ├── reports/ExtentManager.java       # thread-safe ExtentReports instance
│   │   ├── utils/
│   │   │   ├── ScreenshotUtil.java
│   │   │   └── TestDataFactory.java         # DataFaker-backed data generation
│   │   └── exceptions/
│   │       ├── FrameworkException.java
│   │       └── ElementInteractionException.java
│   └── test/
│       ├── java/com/framework/
│       │   ├── base/BaseTest.java
│       │   └── tests/
│       │       ├── ui/LoginTest.java
│       │       └── api/UserApiTest.java
│       └── resources/
│           ├── config-dev.properties
│           ├── config-qa.properties
│           ├── config-staging.properties
│           ├── config-prod.properties
│           ├── log4j2.xml
│           └── schemas/user-schema.json
└── .gitignore
```

## Setup

1. Install **Java 17+**, **Maven 3.8+**, and **Google Chrome**.
2. (Optional, for Grid execution) install **Docker**.
3. Clone/unzip the project.

```bash
mvn clean install -DskipTests
```

## Running Tests

**Full regression, default (QA) environment, local Chrome:**
```bash
mvn test
```

**Smoke suite only** (what CI runs on every push):
```bash
mvn test -Dsurefire.suiteXmlFiles=testng-smoke.xml
```

**Target a specific environment:**
```bash
mvn test -Denv=staging
# or via Maven profile:
mvn test -Penv-staging
```

**Specific browser, headless (CI-style):**
```bash
mvn test -Dbrowser=firefox -Dheadless=true
```

**Against a local Selenium Grid:**
```bash
docker compose -f docker/docker-compose.yml up -d
mvn test -Dremote.grid.enabled=true
docker compose -f docker/docker-compose.yml down
```

**Fully containerized (no local Java/Maven needed):**
```bash
docker compose -f docker/docker-compose.yml up -d
docker build -t test-runner -f docker/Dockerfile .
docker run --network host -v "$(pwd)/target:/app/target" test-runner
```

## Configuration & Secrets

Each environment has its own properties file (`config-<env>.properties`).
Non-secret values are plain; secrets use `${ENV_VAR_NAME}` placeholders
resolved from real environment variables at runtime — so `config-staging.properties`
can safely be committed even though it references credentials:

```properties
ui.username=${STAGING_UI_USERNAME}
ui.password=${STAGING_UI_PASSWORD}
```

Locally: `export STAGING_UI_PASSWORD=...` before running.
In CI: set it as a GitHub Actions secret (already wired into `ci.yml`).

## Reports & Diagnostics

After a run, check:
- `target/extent-reports/report_<timestamp>.html` — interactive HTML report with pass/fail history and embedded failure screenshots
- `target/logs/test-execution.log` — full structured log of the run
- `target/screenshots/` — standalone PNGs for failed UI tests

## Test Tiering (Smoke vs. Regression)

Tests are tagged with TestNG groups:

```java
@Test(groups = {"smoke", "regression"})   // fast, must-pass, runs on every commit
@Test(groups = {"regression"})            // full coverage, runs nightly / pre-release
```

`testng-smoke.xml` filters to `smoke` only; `testng.xml` runs everything.

## Extending the Framework

- **New UI page**: extend `BasePage`, add locators + actions in `pages/`.
- **New API endpoint**: add a method to `ApiClient`, add a POJO to `api/models/` if needed, add a JSON schema under `resources/schemas/` for contract validation.
- **New environment**: add `config-<name>.properties`, add the value to `Environment.java`, add a Maven profile if desired.
- **New browser**: add a case in `BrowserFactory`.
- **Data-driven test**: add a `@DataProvider`, feed it from `TestDataFactory` or a fixture file.

## Demo Targets Used in the Samples

- **UI**: [saucedemo.com](https://www.saucedemo.com) — public Selenium practice site.
- **API**: [reqres.in](https://reqres.in) — public mock REST API.

Swap `ui.base.url` / `api.base.url` in the config files for your real application;
every other piece of the framework (Page Objects, ApiClient, listeners, CI) stays the same.
