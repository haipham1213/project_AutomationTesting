package com.haipham.automation.pages;

import com.haipham.automation.models.CartItem;
import com.haipham.automation.utils.PriceUtils;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class CartPage extends BasePage {

    private final By cartRows = By.cssSelector("#cart_info_table tbody tr[id^='product-']");
    private final By emptyCartMessage = By.id("empty_cart");
    private final By proceedToCheckoutButton = By.cssSelector("a.check_out");

    // Modal shown to guests who click "Proceed To Checkout"
    private final By checkoutModalMessage = By.cssSelector("#checkoutModal .modal-body p");
    private final By registerLoginLink = By.cssSelector("#checkoutModal a[href='/login']");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open cart page")
    public CartPage open() {
        openPath("/view_cart");
        return this;
    }

    /** Cart rows are rendered by the server, so they are present as soon as the page has loaded. */
    public List<CartItem> getItems() {
        return driver.findElements(cartRows).stream()
                .filter(WebElement::isDisplayed)
                .map(CartPage::toCartItem)
                .toList();
    }

    public CartItem getItem(int productId) {
        return getItems().stream()
                .filter(item -> item.productId() == productId)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Product #" + productId + " is not in the cart"));
    }

    public boolean isCartEmpty() {
        return isDisplayed(emptyCartMessage);
    }

    @Step("Remove product #{productId} from cart")
    public CartPage removeProduct(int productId) {
        By row = By.id("product-" + productId);
        click(By.cssSelector("a.cart_quantity_delete[data-product-id='" + productId + "']"));
        waitInvisible(row);
        return this;
    }

    @Step("Click 'Proceed To Checkout' (logged-in user)")
    public CheckoutPage proceedToCheckout() {
        click(proceedToCheckoutButton);
        return new CheckoutPage(driver);
    }

    @Step("Click 'Proceed To Checkout' as a guest")
    public CartPage proceedToCheckoutAsGuest() {
        click(proceedToCheckoutButton);
        waitVisible(registerLoginLink);
        return this;
    }

    public String getCheckoutModalMessage() {
        return getText(checkoutModalMessage);
    }

    private static CartItem toCartItem(WebElement row) {
        int productId = Integer.parseInt(row.getDomAttribute("id").replace("product-", ""));
        String name = row.findElement(By.cssSelector(".cart_description h4 a")).getText().trim();
        int price = PriceUtils.parse(row.findElement(By.cssSelector(".cart_price p")).getText());
        int quantity = Integer.parseInt(row.findElement(By.cssSelector(".cart_quantity button")).getText().trim());
        int total = PriceUtils.parse(row.findElement(By.cssSelector(".cart_total_price")).getText());
        return new CartItem(productId, name, price, quantity, total);
    }
}
