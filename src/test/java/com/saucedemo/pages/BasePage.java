package com.saucedemo.pages;

import com.saucedemo.base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * WHY A BASE PAGE CLASS?
 * =======================
 * All Page Objects share common operations: waiting for elements,
 * clicking, typing, reading text. Without BasePage, these would be
 * copy-pasted across LoginPage, InventoryPage, CartPage, etc.
 *
 * BasePage provides:
 *   - A single place to define wait helpers used everywhere
 *   - PageFactory initialization (wires up @FindBy annotations)
 *   - Consistent logging across all page interactions
 *   - Protection against StaleElementReferenceException via re-waits
 *
 * Page Objects themselves should NEVER contain assertions —
 * that's the test class's job. Pages model the UI; tests verify behavior.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;
    private static final Logger log = LoggerFactory.getLogger(BasePage.class);

    public BasePage() {
        this.driver = BaseTest.getDriver();
        this.wait = BaseTest.getWait();
        // PageFactory wires @FindBy fields to real WebElements lazily (on first access)
        PageFactory.initElements(driver, this);
    }

    /**
     * WHY EXPLICIT WAITS INSTEAD OF THREAD.SLEEP?
     * =============================================
     * Thread.sleep(2000) always waits the full 2 seconds.
     * WebDriverWait polls every 500ms and returns as soon as the
     * condition is met — faster tests AND more reliable.
     *
     * We wrap these in helper methods so page classes stay readable.
     */
    protected WebElement waitForVisible(By locator) {
        log.debug("Waiting for element to be visible: {}", locator);
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitForClickable(By locator) {
        log.debug("Waiting for element to be clickable: {}", locator);
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected void click(By locator) {
        log.debug("Clicking: {}", locator);
        waitForClickable(locator).click();
    }

    protected void type(By locator, String text) {
        log.debug("Typing '{}' into: {}", text, locator);
        WebElement el = waitForClickable(locator);
        el.clear(); // Always clear before typing — avoids appending to existing text
        el.sendKeys(text);
    }

    protected String getText(By locator) {
        return waitForVisible(locator).getText();
    }

    protected boolean isDisplayed(By locator) {
        try {
            return waitForVisible(locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
