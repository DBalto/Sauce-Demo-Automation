package com.saucedemo.base;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import java.time.Duration;

/**
 * WHY A BASE TEST CLASS?
 * ========================
 * Every test needs a WebDriver instance. Without a base class, you'd
 * repeat driver setup/teardown in every single test file — violating DRY.
 *
 * BaseTest centralizes:
 *   1. Driver initialization (with cross-browser support)
 *   2. Implicit/explicit wait configuration
 *   3. @AfterMethod teardown (always quit the driver, even on failure)
 *   4. ThreadLocal driver storage (essential for parallel execution)
 *
 * WHY THREADLOCAL?
 * ================
 * When tests run in parallel, each thread needs its OWN WebDriver instance.
 * A simple static field would be shared — causing race conditions and random
 * failures. ThreadLocal gives each thread an isolated copy. This is the
 * industry standard pattern for parallel Selenium execution.
 */
public class BaseTest {

    private static final Logger log = LoggerFactory.getLogger(BaseTest.class);

    // ThreadLocal ensures parallel tests don't share driver instances
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();
    private static final ThreadLocal<WebDriverWait> waitThreadLocal = new ThreadLocal<>();

    protected static final String BASE_URL = "https://www.saucedemo.com/";
    protected static final Duration DEFAULT_WAIT = Duration.ofSeconds(10);

    /**
     * WHY @BeforeMethod (not @BeforeClass)?
     * ========================================
     * @BeforeClass runs once per class — meaning all tests in the class
     * share one browser session. This causes test pollution: state from
     * Test A bleeds into Test B (e.g., items still in cart).
     *
     * @BeforeMethod gives each test a fresh browser, guaranteeing
     * full isolation. The cost is slightly longer runtime, but the
     * reliability gain is absolutely worth it.
     *
     * @Parameters allows the browser to be injected from testng.xml
     * or via -Dbrowser=firefox on the command line.
     */
    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        String browserName = System.getProperty("browser", "chrome");
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "false"));

        log.info("Initializing {} driver | headless={}", browserName, headless);

        WebDriver driver = createDriver(browserName, headless);
        driver.manage().window().maximize();
        // Implicit waits are a last resort. We rely on explicit waits
        // (WebDriverWait) for deterministic behavior, but set a small
        // implicit wait as a safety net.
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));

        driverThreadLocal.set(driver);
        waitThreadLocal.set(new WebDriverWait(driver, DEFAULT_WAIT));

        log.info("Driver initialized. Navigating to {}", BASE_URL);
        driver.get(BASE_URL);
    }

    /**
     * Factory method for driver creation.
     * Adding a new browser = adding one case here. Tests are unaffected.
     * This is the Open/Closed Principle applied to test infrastructure.
     */
    private WebDriver createDriver(String browser, boolean headless) {
        return switch (browser.toLowerCase()) {
            case "firefox" -> {
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions options = new FirefoxOptions();
                if (headless) options.addArguments("--headless");
                yield new FirefoxDriver(options);
            }
            case "chrome" -> {
                WebDriverManager.chromedriver().setup();
                ChromeOptions options = new ChromeOptions();
                if (headless) {
                    options.addArguments("--headless=new"); // "new" headless mode (Chrome 112+)
                    options.addArguments("--no-sandbox");
                    options.addArguments("--disable-dev-shm-usage");
                    options.addArguments("--window-size=1920,1080");
                }
                yield new ChromeDriver(options);
            }
            default -> throw new IllegalArgumentException(
                "Unsupported browser: '" + browser + "'. Use 'chrome' or 'firefox'."
            );
        };
    }

    /**
     * WHY @AfterMethod?
     * ===================
     * This runs after EVERY test, even if the test throws an exception.
     * Without this, failed tests would leave browser windows open,
     * eventually exhausting system memory in long test runs.
     *
     * alwaysRun=true ensures teardown runs even when setup fails.
     */
    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        WebDriver driver = getDriver();
        if (driver != null) {
            log.info("Quitting driver...");
            driver.quit();
            driverThreadLocal.remove(); // Prevent memory leaks in thread pools
            waitThreadLocal.remove();
        }
    }

    /**
     * Static accessor used by Page Objects and test classes.
     * Pages need the driver to interact with elements — they get it here.
     */
    public static WebDriver getDriver() {
        return driverThreadLocal.get();
    }

    public static WebDriverWait getWait() {
        return waitThreadLocal.get();
    }
}
