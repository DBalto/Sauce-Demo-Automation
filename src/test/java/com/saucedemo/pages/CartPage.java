package com.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * CartPage models https://www.saucedemo.com/cart.html
 */
public class CartPage extends BasePage {

    private static final Logger log = LoggerFactory.getLogger(CartPage.class);

    // ── Locators ───────────────────────────────────────────────────────────────
    private static final By CART_ITEMS          = By.cssSelector(".cart_item");
    private static final By CART_ITEM_NAME      = By.cssSelector(".inventory_item_name");
    private static final By CHECKOUT_BUTTON     = By.id("checkout");
    private static final By CONTINUE_SHOPPING   = By.id("continue-shopping");
    private static final By PAGE_TITLE          = By.cssSelector(".title");

    // ── State Queries ─────────────────────────────────────────────────────────

    public int getCartItemCount() {
        return driver.findElements(CART_ITEMS).size();
    }

    public List<String> getCartItemNames() {
        return driver.findElements(CART_ITEM_NAME)
                     .stream()
                     .map(WebElement::getText)
                     .toList();
    }

    public boolean isItemInCart(String itemName) {
        return getCartItemNames().stream()
                .anyMatch(name -> name.equalsIgnoreCase(itemName));
    }

    public boolean isPageLoaded() {
        return isDisplayed(PAGE_TITLE);
    }

    // ── Actions ────────────────────────────────────────────────────────────────

    public CheckoutPage proceedToCheckout() {
        log.info("Proceeding to checkout");
        click(CHECKOUT_BUTTON);
        return new CheckoutPage();
    }

    public InventoryPage continueShopping() {
        log.info("Continuing shopping");
        click(CONTINUE_SHOPPING);
        return new InventoryPage();
    }
}
