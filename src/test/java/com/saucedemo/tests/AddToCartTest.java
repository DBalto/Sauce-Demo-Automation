package com.saucedemo.tests;

import com.saucedemo.base.BaseTest;
import com.saucedemo.pages.CartPage;
import com.saucedemo.pages.InventoryPage;
import com.saucedemo.pages.LoginPage;
import com.saucedemo.utils.TestData;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * AddToCartTest verifies cart functionality.
 *
 * WHY A SEPARATE @BeforeMethod HERE?
 * ====================================
 * All add-to-cart tests share a precondition: being logged in.
 * Rather than starting each test with loginPage.login(...), we
 * define that shared precondition in @BeforeMethod at the class level.
 *
 * This is the ARRANGE phase extracted out. The tests themselves
 * can focus entirely on the ACT + ASSERT phases.
 *
 * NOTE: This @BeforeMethod runs AFTER BaseTest's @BeforeMethod
 * (driver init). TestNG respects inheritance order for lifecycle hooks.
 */
public class AddToCartTest extends BaseTest {

    private InventoryPage inventoryPage;

    @BeforeMethod(alwaysRun = true)
    public void loginBeforeEachTest() {
        inventoryPage = new LoginPage()
                .login(TestData.STANDARD_USER, TestData.VALID_PASSWORD);
    }

    @Test(
        description = "Adding one item should update cart badge count to 1",
        groups = {"smoke", "cart"}
    )
    public void addSingleItem_toCart_shouldUpdateBadgeCount() {
        // ACT
        inventoryPage.addItemToCartByName(TestData.PRODUCT_BACKPACK);

        // ASSERT
        int cartCount = inventoryPage.getCartItemCount();
        Assert.assertEquals(
            cartCount, 1,
            "Cart badge should show 1 after adding one item"
        );
    }

    @Test(
        description = "Added item should appear in the cart page",
        groups = {"smoke", "cart"}
    )
    public void addItem_andNavigateToCart_shouldShowItemInCart() {
        // ACT
        CartPage cartPage = inventoryPage
                .addItemToCartByName(TestData.PRODUCT_BACKPACK)
                .goToCart();

        // ASSERT
        Assert.assertTrue(
            cartPage.isPageLoaded(),
            "Cart page should load successfully"
        );
        Assert.assertEquals(
            cartPage.getCartItemCount(), 1,
            "Cart should contain exactly 1 item"
        );
        Assert.assertTrue(
            cartPage.isItemInCart(TestData.PRODUCT_BACKPACK),
            "Cart should contain the Sauce Labs Backpack"
        );
    }

    @Test(
        description = "Adding multiple different items should reflect correct count",
        groups = {"regression", "cart"}
    )
    public void addMultipleItems_toCart_shouldShowCorrectCount() {
        // ACT
        inventoryPage
                .addItemToCartByName(TestData.PRODUCT_BACKPACK)
                .addItemToCartByName(TestData.PRODUCT_BIKE_LIGHT)
                .addItemToCartByName(TestData.PRODUCT_BOLT_SHIRT);

        // ASSERT
        Assert.assertEquals(
            inventoryPage.getCartItemCount(), 3,
            "Cart badge should show 3 after adding 3 different items"
        );

        CartPage cartPage = inventoryPage.goToCart();
        Assert.assertEquals(
            cartPage.getCartItemCount(), 3,
            "Cart page should list 3 items"
        );
        Assert.assertTrue(cartPage.isItemInCart(TestData.PRODUCT_BACKPACK));
        Assert.assertTrue(cartPage.isItemInCart(TestData.PRODUCT_BIKE_LIGHT));
        Assert.assertTrue(cartPage.isItemInCart(TestData.PRODUCT_BOLT_SHIRT));
    }
}
