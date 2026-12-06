# UI & API Test Automation Framework — Automation Exercise

![Automation Tests](https://github.com/haipham1213/project_AutomationTesting/actions/workflows/tests.yml/badge.svg)
![Java](https://img.shields.io/badge/Java-17-orange)
![Selenium](https://img.shields.io/badge/Selenium-4.27-43B02A)
![TestNG](https://img.shields.io/badge/TestNG-7.10-red)
![RestAssured](https://img.shields.io/badge/RestAssured-5.5-blue)
![Allure](https://img.shields.io/badge/Report-Allure-yellow)

End-to-end test automation framework for the e-commerce demo site
[automationexercise.com](https://automationexercise.com), covering both the **web UI** (Selenium) and the
**REST API** (RestAssured), built with the **Page Object Model** and running on **GitHub Actions**.

📊 **Live test report:** https://haipham1213.github.io/project_AutomationTesting/

---

## Highlights

| Area | What is implemented |
|---|---|
| Design pattern | Page Object Model + reusable `HeaderComponent`, `BasePage` wrapping every Selenium action |
| Stability | Explicit waits only (no `Thread.sleep`), stable `data-qa` / id / CSS locators, ad blocking, retry for flaky runs |
| Data-driven | TestNG `@DataProvider` fed from JSON files (Jackson) |
| UI + API hybrid | Test users are created/deleted **through the API** before/after UI tests; UI search & product data are **cross-checked against the API** |
| Parallel | Thread-safe `ThreadLocal<WebDriver>`; UI classes and API methods run in parallel |
| Cross-browser | Chrome, Firefox, Edge — headless or headed — chosen at runtime |
| Reporting | Allure report with steps, severity, request/response logs and **screenshot + page source on failure** |
| CI/CD | GitHub Actions on every push, PR and daily schedule; report published to GitHub Pages with history trend |
| Configuration | `config.properties` overridable by `-D` system properties or environment variables; no secrets in code |

## Tech stack

Java 17 · Maven · Selenium 4 (Selenium Manager) · TestNG · RestAssured · Jackson · Allure · Log4j2 · GitHub Actions

## Architecture

```mermaid
flowchart LR
    T[Tests<br/>tests/ui, tests/api] --> P[Page Objects<br/>pages/*]
    T --> A[API clients<br/>api/*]
    T --> D[Test data<br/>JSON + DataProviders]
    P --> B[BasePage<br/>explicit waits]
    B --> DM[DriverManager<br/>ThreadLocal]
    DM --> DF[DriverFactory<br/>Chrome / Firefox / Edge]
    A --> RA[RestAssured + Allure filter]
    C[ConfigReader] -.-> DF
    C -.-> A
    L[Listeners<br/>screenshot, retry, logging] -.-> T
```

```
src/test/java/com/haipham/automation
├── config/          ConfigReader (system property > env variable > config.properties)
├── driver/          DriverFactory, DriverManager (ThreadLocal), BrowserType
├── pages/           BasePage + one class per page (Login, Signup, Products, Cart, Checkout, Payment, ContactUs, ...)
│   └── components/  HeaderComponent (navigation bar shared by all pages)
├── api/             ApiClient (base spec) + ProductApi, AccountApi
├── models/          User, PaymentCard, CartItem, Product, ...
├── utils/           JsonDataReader, TestDataFactory, PriceUtils, ResourceUtils
├── dataproviders/   TestNG data providers reading JSON
├── listeners/       TestListener (logs + Allure attachments), RetryAnalyzer, RetryTransformer
├── base/            BaseTest (browser lifecycle + API-created test users)
└── tests/
    ├── ui/          LoginTest, RegisterTest, ProductTest, CartTest, CheckoutTest, ContactUsTest
    └── api/         ProductApiTest, AccountApiTest

src/test/resources
├── config.properties, log4j2.xml, allure.properties
├── testdata/        user-template.json, invalid-logins.json, search-keywords.json, payment-card.json, ...
├── files/           file used by the upload test
└── suites/          regression.xml, ui.xml, api.xml, smoke.xml
```

## Test coverage

**UI (15 test methods, 19 runs with data sets)**

| Feature | Scenarios |
|---|---|
| Login | valid login · invalid credentials (data-driven) · logout |
| Register | full registration → account deleted (E2E) · e-mail already registered |
| Products | product list vs API · search results vs API (data-driven) · product detail vs API · open detail by URL |
| Cart | add 2 products (price × qty = total) · quantity from detail page · remove product · guest checkout blocked |
| Checkout | login → add to cart → verify delivery address → pay by card → order confirmed (E2E) |
| Contact us | submit form with file upload + browser confirm dialog |

**API (11 test methods, 14 runs)**

| Endpoint | Scenarios |
|---|---|
| `/productsList`, `/brandsList` | GET returns valid data · POST/PUT return 405 |
| `/searchProduct` | search keywords (data-driven) · missing parameter returns 400 |
| `/createAccount` → `/getUserDetailByEmail` → `/verifyLogin` → `/updateAccount` → `/deleteAccount` | full account lifecycle (CRUD) |
| `/verifyLogin`, `/getUserDetailByEmail` | unknown user 404 · missing e-mail 400 · DELETE 405 |

## How to run

Requirements: **JDK 17+**, **Maven 3.9+**, and Chrome/Firefox/Edge installed. Drivers are downloaded automatically.

```bash
# Everything (API + UI) on Chrome
mvn clean test

# Choose a suite: regression | ui | api | smoke
mvn clean test -Dsuite=api

# Choose a browser and headless mode
mvn clean test -Dsuite=ui -Dbrowser=firefox -Dheadless=true
```

Open the Allure report locally:

```bash
mvn allure:serve
```

Logs are written to the console and to `target/logs/test-run.log`.

### Configuration

All settings live in `src/test/resources/config.properties` and can be overridden without editing the file:

| Key | Default | Override example |
|---|---|---|
| `browser` | `chrome` | `-Dbrowser=edge` or `BROWSER=edge` |
| `headless` | `false` | `-Dheadless=true` |
| `explicit.wait` | `15` (s) | `-Dexplicit.wait=20` |
| `retry.count` | `1` | `-Dretry.count=0` |
| `base.url` / `api.base.url` | automationexercise.com | point to another environment |

## Continuous integration

`.github/workflows/tests.yml` runs on every push to `main`, on pull requests, every day at 08:00 (UTC+7) and on demand:

1. **API tests** job
2. **UI tests** job — matrix on **Chrome** and **Firefox** (headless), in parallel
3. **Report** job — merges all results, keeps the history trend and publishes the Allure report to **GitHub Pages**

> First-time setup: after the first run on `main`, go to **Settings → Pages** and set the source to the `gh-pages` branch.

## Design decisions

- **API for test setup.** UI tests that need an account create it with `POST /api/createAccount` and delete it afterwards. Tests are faster, independent of each other and safe to run in parallel.
- **API as test oracle.** Product list, search results and product details on the UI are compared with the API response instead of hard-coded expected values.
- **Screenshots at the right moment.** Failure evidence is captured in `IInvokedMethodListener.afterInvocation`, right after the test method and before `@AfterMethod` closes the browser.
- **Ads blocked at DNS level.** The site shows Google ads that can cover elements; ad hosts are mapped to `127.0.0.1` in the browser options.

## Project history

Version 1 of this repository was a Selenium 3 + TestNG project for an internal e-learning platform (Eclipse project,
XPath locators, local paths). Version 2 is a full rewrite into a Maven framework with the practices above.
