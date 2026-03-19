# SauceDemo Automation Framework

A production-structured Selenium + Java automation framework for [saucedemo.com](https://www.saucedemo.com/).

---

## Tech Stack

| Tool | Version | Purpose |
|------|---------|---------|
| Java | 17+ | Language |
| Maven | 3.8+ | Build & dependency management |
| Selenium WebDriver | 4.18 | Browser automation |
| TestNG | 7.9 | Test runner, assertions, data providers |
| WebDriverManager | 5.7 | Auto-downloads browser drivers |
| Logback + SLF4J | Latest | Structured logging |
| ExtentReports | 5.1 | HTML test reports |

---

## Project Structure

```
saucedemo-automation/
├── pom.xml                          # Maven dependencies & build config
├── src/
│   └── test/
│       ├── java/com/saucedemo/
│       │   ├── base/
│       │   │   └── BaseTest.java       # Driver init, ThreadLocal, teardown
│       │   ├── pages/
│       │   │   ├── BasePage.java       # Shared wait helpers, PageFactory
│       │   │   ├── LoginPage.java      # Login page interactions & locators
│       │   │   ├── InventoryPage.java  # Product listing page
│       │   │   ├── CartPage.java       # Shopping cart page
│       │   │   └── CheckoutPage.java   # Checkout flow pages
│       │   ├── tests/
│       │   │   ├── LoginTest.java      # Login positive + negative tests
│       │   │   ├── AddToCartTest.java  # Cart functionality tests
│       │   │   └── CheckoutTest.java   # End-to-end purchase test
│       │   └── utils/
│       │       └── TestData.java       # All test constants centralized
│       └── resources/
│           ├── testng.xml              # Suite config: groups, parallelism
│           └── logback.xml             # Log levels and output config
```

---

## Prerequisites

1. **Java 17+**: `java -version`
2. **Maven 3.8+**: `mvn -version`
3. **Google Chrome** (or Firefox): Latest stable version
4. No need to download ChromeDriver — WebDriverManager handles it automatically.

---

## Running Tests

### Run all tests (uses testng.xml)
```bash
mvn test
```

### Run only smoke tests
```bash
mvn test -Dgroups=smoke
```

### Run in headless mode (for CI/CD)
```bash
mvn test -Dheadless=true
```

### Run with Firefox instead of Chrome
```bash
mvn test -Dbrowser=firefox
```

### Run a specific test class
```bash
mvn test -Dtest=LoginTest
```

### Run a specific test method
```bash
mvn test -Dtest=LoginTest#login_withValidCredentials_shouldLandOnInventoryPage
```

### Combine options
```bash
mvn test -Dbrowser=chrome -Dheadless=true -Dgroups=smoke
```

---

## Test Groups

| Group | Description | When to Run |
|-------|-------------|-------------|
| `smoke` | Core happy paths | Every commit / PR |
| `regression` | Full coverage including edge cases | Nightly / pre-release |
| `login` | Login-specific tests only | After auth changes |
| `cart` | Cart-specific tests only | After cart changes |
| `e2e` | End-to-end flows | Before releases |

---

## Test Accounts (built into SauceDemo)

| Username | Password | Behavior |
|----------|----------|----------|
| `standard_user` | `secret_sauce` | Normal user — use for happy paths |
| `locked_out_user` | `secret_sauce` | Login blocked — use for error testing |
| `performance_glitch_user` | `secret_sauce` | Slow — use for timing tests |
| `problem_user` | `secret_sauce` | UI bugs injected — use for visual tests |

---

## CI/CD Integration (GitHub Actions example)

```yaml
name: Selenium Tests

on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'
      - name: Run Smoke Tests
        run: mvn test -Dheadless=true -Dgroups=smoke
      - name: Upload test results
        uses: actions/upload-artifact@v4
        if: always()
        with:
          name: test-results
          path: test-output/
```

---

## Key Design Decisions

### Why Page Object Model?
- **Single source of truth** for locators — change a selector in one place, all tests heal
- **Readable tests** — tests read like user stories, not XPath soup
- **Reusable actions** — `loginPage.login()` is used in a dozen test classes

### Why TestNG over JUnit 5?
- `@DataProvider` is cleaner for data-driven negative tests
- `testng.xml` gives fine-grained suite/group/parallel control
- Better native support for parallel execution configuration

### Why ThreadLocal for WebDriver?
- Enables true parallel test execution without shared state
- Each test thread gets its own browser instance
- No race conditions — tests are fully isolated

### Why WebDriverManager?
- Zero manual driver management — no more "your chromedriver is out of date" failures
- Works out of the box on any developer machine or CI agent

---

## Extending the Framework

### Add a new page
1. Create `src/test/java/com/saucedemo/pages/YourPage.java`
2. Extend `BasePage`
3. Define locators as `private static final By` constants
4. Return the next page object from navigation methods

### Add a new test class
1. Create `src/test/java/com/saucedemo/tests/YourTest.java`
2. Extend `BaseTest`
3. Tag methods with `@Test(groups = {...})`
4. Add the class to `testng.xml`

### Add a new browser
1. Add a new `case` in `BaseTest.createDriver()`
2. Pass `-Dbrowser=yourbrowser` at runtime
