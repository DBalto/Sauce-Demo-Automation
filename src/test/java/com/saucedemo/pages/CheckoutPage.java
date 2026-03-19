package com.saucedemo.pages;

import org.openqa.selenium.By;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * CheckoutPage models the two-step checkout flow:
 *   Step 1: /checkout-step-one.html  (customer info)
 *   Step 2: /checkout-step-two.html  (order review)
 *   Complete: /checkout-complete.html
 *
 * WHY split checkout into one page class instead of three?
 * =========================================================
 * For a demo project, one class is fine. In a real project with
 * complex validation on each step, you'd split them — one class
 * per URL. The rule of thumb: if a page has unique locators and
 * distinct behavior, give it its own class.
 */
public class CheckoutPage extends BasePage {

    private static final Logger log = LoggerFactory.getLogger(CheckoutPage.class);

    // ── Locators ── Step 1 ─────────────────────────────────────────────────────
    private static final By FIRST_NAME_FIELD    = By.id("first-name");
    private static final By LAST_NAME_FIELD     = By.id("last-name");
    private static final By POSTAL_CODE_FIELD   = By.id("postal-code");
    private static final By CONTINUE_BUTTON     = By.id("continue");

    // ── Locators ── Step 2 ─────────────────────────────────────────────────────
    private static final By FINISH_BUTTON       = By.id("finish");
    private static final By ORDER_TOTAL         = By.cssSelector(".summary_total_label");

    // ── Locators ── Confirmation ───────────────────────────────────────────────
    private static final By CONFIRMATION_HEADER = By.cssSelector(".complete-header");
    private static final By CONFIRMATION_TEXT   = By.cssSelector(".complete-text");

    // ── Actions ────────────────────────────────────────────────────────────────

    public CheckoutPage enterCustomerInfo(String firstName, String lastName, String postalCode) {
        log.info("Entering customer info: {} {}, {}", firstName, lastName, postalCode);
        type(FIRST_NAME_FIELD, firstName);
        type(LAST_NAME_FIELD, lastName);
        type(POSTAL_CODE_FIELD, postalCode);
        return this;
    }

    public CheckoutPage clickContinue() {
        log.info("Clicking Continue");
        click(CONTINUE_BUTTON);
        return this;
    }

    public CheckoutPage clickFinish() {
        log.info("Clicking Finish");
        click(FINISH_BUTTON);
        return this;
    }

    // ── State Queries ─────────────────────────────────────────────────────────

    public String getConfirmationHeader() {
        return getText(CONFIRMATION_HEADER);
    }

    public String getOrderTotal() {
        return getText(ORDER_TOTAL);
    }

    public boolean isOrderConfirmed() {
        return isDisplayed(CONFIRMATION_HEADER);
    }
}
