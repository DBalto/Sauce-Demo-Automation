package com.saucedemo.tests;

import com.saucedemo.base.BaseTest;
import com.saucedemo.pages.CheckoutPage;
import com.saucedemo.pages.LoginPage;
import com.saucedemo.utils.TestData;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * CheckoutTest covers the end-to-end purchase flow.
 *
 * This is an integration-style test: it crosses multiple pages.
 * Notice how the page object chain reads almost like a user story:
 *
 *   login → add item → go to cart → checkout → fill info → finish → confirm
 *
 * That readability is the main payoff of the Fluent Page Object pattern.
 */
public class CheckoutTest extends BaseTest {

    @BeforeMethod(alwaysRun = true)
    public void loginAndAddItemBeforeEachTest() {
        new LoginPage()
                .login(TestData.STANDARD_USER, TestData.VALID_PASSWORD)
                .addItemToCartByName(TestData.PRODUCT_BACKPACK)
                .goToCart()
                .proceedToCheckout();
    }

    @Test(
        description = "Complete checkout flow should show order confirmation",
        groups = {"smoke", "checkout", "e2e"}
    )
    public void completeCheckout_withValidInfo_shouldShowConfirmation() {
        // ARRANGE: Already logged in and at checkout step 1 via @BeforeMethod

        // ACT
        CheckoutPage checkoutPage = new CheckoutPage()
                .enterCustomerInfo(
                    TestData.CHECKOUT_FIRST_NAME,
                    TestData.CHECKOUT_LAST_NAME,
                    TestData.CHECKOUT_POSTAL
                )
                .clickContinue()
                .clickFinish();

        // ASSERT
        Assert.assertTrue(
            checkoutPage.isOrderConfirmed(),
            "Confirmation header should be visible after completing checkout"
        );
        Assert.assertEquals(
            checkoutPage.getConfirmationHeader(),
            TestData.ORDER_COMPLETE_MSG,
            "Confirmation message should match expected text"
        );
        Assert.assertTrue(
            getDriver().getCurrentUrl().contains("checkout-complete"),
            "URL should indicate checkout is complete"
        );
    }
}
