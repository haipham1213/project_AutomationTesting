package com.haipham.automation.pages;

import com.haipham.automation.models.Product;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ProductDetailPage extends BasePage {

    private final By name = By.cssSelector(".product-information h2");
    private final By price = By.cssSelector(".product-information > span > span");
    private final By category = By.xpath("//div[@class='product-information']/p[contains(., 'Category')]");
    private final By availability = By.xpath("//div[@class='product-information']/p[b[contains(., 'Availability')]]");
    private final By brand = By.xpath("//div[@class='product-information']/p[b[contains(., 'Brand')]]");
    private final By quantity = By.id("quantity");
    private final By addToCartButton = By.cssSelector(".product-information button.cart");

    private final By cartModal = By.id("cartModal");
    private final By viewCartLink = By.cssSelector("#cartModal a[href='/view_cart']");

    public ProductDetailPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open product details #{productId}")
    public ProductDetailPage open(int productId) {
        openPath("/product_details/" + productId);
        return this;
    }

    /** Reads the product block, removing labels such as "Category: " and "Brand: ". */
    public Product getProduct() {
        return new Product(
                getText(name),
                getText(price),
                stripLabel(getText(category)),
                stripLabel(getText(brand)),
                stripLabel(getText(availability)));
    }

    @Step("Set quantity to {qty}")
    public ProductDetailPage setQuantity(int qty) {
        type(quantity, String.valueOf(qty));
        return this;
    }

    @Step("Click 'Add to cart'")
    public ProductDetailPage addToCart() {
        click(addToCartButton);
        waitVisible(cartModal);
        return this;
    }

    @Step("Click 'View Cart' in the modal")
    public CartPage viewCartFromModal() {
        click(viewCartLink);
        return new CartPage(driver);
    }

    private static String stripLabel(String text) {
        int colon = text.indexOf(':');
        return colon >= 0 ? text.substring(colon + 1).trim() : text;
    }
}
