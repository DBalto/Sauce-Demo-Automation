package com.saucedemo.pages;

import org.openqa.selenium.By;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * WHY PAGE OBJECT MODEL (POM)?
 * ==============================
 * Imagine the login button's ID changes from "login-button" to "btn-login".
 * Without POM, you'd find and fix this in EVERY test that touches login.
 * With POM, you fix it in ONE place — this class — and all tests heal.
 *
 * The core contract of a Page Object:
 *   1. Own all locators for that page (no locators in test classes)
 *   2. Expose actions as readable methods (login(), getErrorMessage())
 *   3. Return the NEXT page object from navigation methods
 *      → This is called the "Fluent Page Object" pattern
 *   4. NEVER contain assertions (that belongs in test classes)
 *
 * WHY By.id() OVER XPATH?
 * ========================
 * IDs are the fastest CSS selector strategy and the most stable.
 * XPaths like //div[@class='login-box']//input[1] break whenever
 * a developer adds a wrapper div. Prefer: id > name > cssSelector > xpath.
 *
 * SauceDemo has well-structured IDs — we use them everywhere.
 */
public class LoginPage extends BasePage {

    private static final Logger log = LoggerFactory.getLogger(LoginPage.class);

    // ── Locators ───────────────────────────────────────────────────────────────
    // WHY store locators as constants?
    // - Single source of truth; change in one place, fixed everywhere
    // - Private = test classes can't bypass the page object
    // - Named constants are self-documenting
    private static final By USERNAME_FIELD   = By.id("user-name");
    private static final By PASSWORD_FIELD   = By.id("password");
    private static final By LOGIN_BUTTON     = By.id("login-button");
    private static final By ERROR_MESSAGE    = By.cssSelector("[data-test='error']");

    // ── Actions ────────────────────────────────────────────────────────────────

    public LoginPage enterUsername(String username) {
        log.info("Entering username: {}", username);
        type(USERNAME_FIELD, username);
        return this; // Fluent API: allows chaining like page.enterUsername().enterPassword()
    }

    public LoginPage enterPassword(String password) {
        log.info("Entering password");
        type(PASSWORD_FIELD, password);
        return this;
    }

    /**
     * WHY return InventoryPage here?
     * ================================
     * After a successful login, the browser is on the inventory page.
     * Returning the next page object immediately guides the test to the
     * correct page context — and your IDE autocompletes the right methods.
     *
     * For negative tests (failed login), use clickLoginButton() which
     * returns void (we stay on the login page).
     */
    public InventoryPage clickLoginButtonExpectingSuccess() {
        log.info("Clicking login button (expecting success)");
        click(LOGIN_BUTTON);
        return new InventoryPage();
    }

    public void clickLoginButtonExpectingFailure() {
        log.info("Clicking login button (expecting failure)");
        click(LOGIN_BUTTON);
    }

    /**
     * Convenience method combining the three steps above for happy-path tests.
     */
    public InventoryPage login(String username, String password) {
        return enterUsername(username)
                .enterPassword(password)
                .clickLoginButtonExpectingSuccess();
    }

    // ── State Queries (no assertions here — just return data for test to assert) ─

    public String getErrorMessage() {
        log.info("Reading error message");
        return getText(ERROR_MESSAGE);
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(ERROR_MESSAGE);
    }
}
