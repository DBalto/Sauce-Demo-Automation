package com.saucedemo.tests;

import com.saucedemo.base.BaseTest;
import com.saucedemo.pages.InventoryPage;
import com.saucedemo.pages.LoginPage;
import com.saucedemo.utils.TestData;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * LoginTest verifies authentication behavior.
 *
 * WHY THIS STRUCTURE IN TEST CLASSES?
 * =====================================
 * 1. Extend BaseTest: gets driver setup/teardown for free
 * 2. Create page objects INSIDE test methods: each test builds its own chain
 * 3. All assertions use TestNG's Assert: provides clear failure messages
 * 4. Test method names are full sentences: they document intent without comments
 * 5. Use @DataProvider for negative tests: one test method, many scenarios
 *
 * WHAT NOT TO PUT IN TESTS:
 * - driver.findElement(...) — that belongs in Page Objects
 * - Thread.sleep() — use explicit waits in BasePage
 * - Raw locator strings — that belongs in Page Objects
 *
 * NAMING CONVENTION:
 * methodName_stateUnderTest_expectedBehavior
 * This is the "given/when/then" mapped to a name.
 */
public class LoginTest extends BaseTest {

    @Test(
            description = "Valid credentials should redirect to the inventory page",
            groups = {"smoke", "login"}
    )
    public void login_withValidCredentials_shouldLandOnInventoryPage() {
        // ARRANGE + ACT: Page object chain handles both
        InventoryPage inventoryPage = new LoginPage()
                .login(TestData.STANDARD_USER, TestData.VALID_PASSWORD);

        // ASSERT: Only assertions belong here, not interactions
        Assert.assertTrue(
                inventoryPage.isPageLoaded(),
                "Inventory page should be loaded after successful login"
        );
        Assert.assertEquals(
                inventoryPage.getPageTitle(),
                TestData.INVENTORY_TITLE,
                "Page title should be 'Products' after login"
        );
        Assert.assertTrue(
                getDriver().getCurrentUrl().contains("inventory"),
                "URL should contain 'inventory' after successful login"
        );
    }

    /**
     * WHY @DataProvider FOR NEGATIVE TESTS?
     * ========================================
     * We have multiple invalid-login scenarios (locked user, wrong password,
     * empty fields). Writing a separate @Test for each is repetitive.
     *
     * @DataProvider feeds the same test logic different inputs, producing
     * one result row per data set. The test report shows each scenario
     * individually — you can see exactly WHICH scenario failed.
     */
    @DataProvider(name = "invalidLoginData")
    public Object[][] provideInvalidLoginData() {
        return new Object[][] {
                // { username, password, expectedErrorContains, scenarioDescription }
                {
                        TestData.LOCKED_OUT_USER,
                        TestData.VALID_PASSWORD,
                        "locked out",
                        "Locked-out user should see locked-out error"
                },
                {
                        TestData.INVALID_USER,
                        TestData.INVALID_PASSWORD,
                        "do not match",
                        "Invalid credentials should show mismatch error"
                },
                {
                        "",
                        "",
                        "Username is required",
                        "Empty fields should prompt for username"
                },
                {
                        TestData.STANDARD_USER,
                        "",
                        "Password is required",
                        "Missing password should prompt for password"
                }
        };
    }

    @Test(
            dataProvider = "invalidLoginData",
            description = "Invalid login attempts should display appropriate error messages",
            groups = {"regression", "login"}
    )
    public void login_withInvalidCredentials_shouldDisplayErrorMessage(
            String username, String password, String expectedErrorContains, String scenario) {

        LoginPage loginPage = new LoginPage();
        loginPage.enterUsername(username)
                .enterPassword(password)
                .clickLoginButtonExpectingFailure();

        // ASSERT: We stay on the login page with an error
        Assert.assertTrue(
                loginPage.isErrorDisplayed(),
                "Error message should be visible for scenario: " + scenario
        );

        String actualError = loginPage.getErrorMessage();
        Assert.assertTrue(
                actualError.toLowerCase().contains(expectedErrorContains.toLowerCase()),
                String.format(
                        "Scenario '%s': Expected error containing '%s' but got: '%s'",
                        scenario, expectedErrorContains, actualError
                )
        );

        // Verify we did NOT navigate away from the login page
        Assert.assertTrue(
                getDriver().getCurrentUrl().equals(BASE_URL) || getDriver().getCurrentUrl().endsWith("/"),
                "User should remain on the login page after failed login"
        );
    }
}