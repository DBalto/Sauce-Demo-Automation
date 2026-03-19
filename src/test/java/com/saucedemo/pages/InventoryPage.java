package com.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * InventoryPage models https://www.saucedemo.com/inventory.html
 *
 * Design notes:
 * - Products are dynamic list items; we address them by name (data-driven)
 *   rather than by index (fragile) or absolute XPath (very fragile)
 * - The cart badge is a great assertion point: its count tells us
 *   whether add-to-cart actually worked without navigating away
 */
public class InventoryPage extends BasePage {

    private static final Logger log = LoggerFactory.getLogger(InventoryPage.class);

    // ── Locators ───────────────────────────────────────────────────────────────
    private static final By PAGE_TITLE           = By.cssSelector(".title");
    private static final By INVENTORY_ITEMS      = By.cssSelector(".inventory_item");
    private static final By ITEM_NAME            = By.cssSelector(".inventory_item_name");
    private static final By CART_BADGE           = By.cssSelector(".shopping_cart_badge");
    private static final By CART_ICON            = By.cssSelector(".shopping_cart_link");
    private static final By SORT_DROPDOWN        = By.cssSelector("[data-test='product-sort-container']");

    // ── Actions ────────────────────────────────────────────────────────────────

    /**
     * WHY find the button by item name rather than index?
     * ====================================================
     * Clicking the 3rd "Add to cart" button by position is fragile:
     * the sort order can change, or a product can be removed.
     * Finding the button WITHIN the item that has the matching name
     * is resilient to reordering and works regardless of page position.
     */
    public InventoryPage addItemToCartByName(String itemName) {
        log.info("Adding item to cart: {}", itemName);

        // Find all product cards
        List<WebElement> items = driver.findElements(INVENTORY_ITEMS);

        for (WebElement item : items) {
            String name = item.findElement(By.cssSelector(".inventory_item_name")).getText();
            if (name.equalsIgnoreCase(itemName)) {
                // The data-test attribute on the button is the most stable locator here
                WebElement addButton = item.findElement(
                    By.cssSelector("button[data-test^='add-to-cart']")
                );
                addButton.click();
                log.info("Clicked 'Add to cart' for: {}", itemName);
                return this;
            }
        }

        throw new RuntimeException("Product not found on page: " + itemName);
    }

    public CartPage goToCart() {
        log.info("Navigating to cart");
        click(CART_ICON);
        return new CartPage();
    }

    // ── State Queries ─────────────────────────────────────────────────────────

    public String getPageTitle() {
        return getText(PAGE_TITLE);
    }

    /**
     * Returns the cart item count shown in the badge.
     * Returns 0 if the badge isn't visible (cart is empty).
     */
    public int getCartItemCount() {
        if (isDisplayed(CART_BADGE)) {
            return Integer.parseInt(getText(CART_BADGE));
        }
        return 0;
    }

    public boolean isPageLoaded() {
        return isDisplayed(PAGE_TITLE) && isDisplayed(INVENTORY_ITEMS);
    }

    public List<String> getAllProductNames() {
        return driver.findElements(ITEM_NAME)
                     .stream()
                     .map(WebElement::getText)
                     .toList();
    }
}
