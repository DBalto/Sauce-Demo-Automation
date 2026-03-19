package com.saucedemo.utils;

/**
 * WHY A TESTDATA CLASS?
 * ======================
 * Hard-coding "standard_user" directly in test methods is a trap:
 * - If credentials change, you hunt through every test
 * - Typos are silent bugs ("standart_user" compiles fine)
 *
 * Centralizing test data here means one change fixes everything.
 * In a real project, these values would come from:
 *   - A config.properties file (different values per environment)
 *   - Environment variables (for CI secrets)
 *   - An external data source (Excel, JSON, database)
 *
 * SauceDemo provides several built-in users, each testing different behavior.
 * We document all of them here so the team knows what's available.
 */
public final class TestData {

    private TestData() {} // Utility class — prevent instantiation

    // ── Users ─────────────────────────────────────────────────────────────────

    /** Standard working account — use for all happy-path tests */
    public static final String STANDARD_USER     = "standard_user";

    /** Simulates a locked-out user — use for negative login tests */
    public static final String LOCKED_OUT_USER   = "locked_out_user";

    /** Simulates slow network — useful for performance/wait testing */
    public static final String PERFORMANCE_USER  = "performance_glitch_user";

    /** Has visual bugs injected — useful for visual testing */
    public static final String PROBLEM_USER      = "problem_user";

    /** Wrong credentials — triggers generic error message */
    public static final String INVALID_USER      = "not_a_real_user";

    public static final String VALID_PASSWORD    = "secret_sauce";
    public static final String INVALID_PASSWORD  = "wrong_password";

    // ── Expected Error Messages ───────────────────────────────────────────────

    public static final String ERROR_LOCKED_OUT  =
        "Epic sadface: Sorry, this user has been locked out.";

    public static final String ERROR_INVALID_CREDS =
        "Epic sadface: Username and password do not match any user in this service";

    // ── Products ──────────────────────────────────────────────────────────────

    public static final String PRODUCT_BACKPACK   = "Sauce Labs Backpack";
    public static final String PRODUCT_BIKE_LIGHT = "Sauce Labs Bike Light";
    public static final String PRODUCT_BOLT_SHIRT = "Sauce Labs Bolt T-Shirt";

    // ── Checkout Info ─────────────────────────────────────────────────────────

    public static final String CHECKOUT_FIRST_NAME = "John";
    public static final String CHECKOUT_LAST_NAME  = "Doe";
    public static final String CHECKOUT_POSTAL     = "12345";

    // ── Expected Page Titles ──────────────────────────────────────────────────

    public static final String INVENTORY_TITLE   = "Products";
    public static final String CART_TITLE        = "Your Cart";
    public static final String ORDER_COMPLETE_MSG = "Thank you for your order!";
}
