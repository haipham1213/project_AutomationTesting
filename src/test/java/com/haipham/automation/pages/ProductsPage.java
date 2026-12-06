package com.haipham.automation.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class ProductsPage extends BasePage {

    private final By listTitle = By.cssSelector(".features_items h2.title");
    private final By productNames = By.cssSelector(".features_items .productinfo p");
    private final By searchInput = By.id("search_product");
    private final By searchButton = By.id("submit_search");

    // "Added!" modal shown after adding a product to the cart
    private final By cartModal = By.id("cartModal");
    private final By continueShoppingButton = By.cssSelector("#cartModal button.close-modal");
    private final By viewCartLink = By.cssSelector("#cartModal a[href='/view_cart']");

    public ProductsPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open products page")
    public ProductsPage open() {
        openPath("/products");
        return this;
    }

    /** "ALL PRODUCTS" or "SEARCHED PRODUCTS" (CSS shows it in upper case). */
    public String getListTitle() {
        return getText(listTitle);
    }

    public List<String> getProductNames() {
        return getTexts(productNames);
    }

    @Step("Search product '{keyword}'")
    public ProductsPage searchProduct(String keyword) {
        type(searchInput, keyword);
        click(searchButton);
        waitUrlContains("search=");
        return this;
    }

    @Step("Add product #{productId} to cart")
    public ProductsPage addProductToCart(int productId) {
        By productCard = By.xpath("//div[@class='productinfo text-center'][a[@data-product-id='" + productId + "']]");
        WebElement card = waitVisible(productCard);
        scrollIntoView(card);
        // Clicking "Add to cart" sends an AJAX request and then opens the "Added!" modal.
        click(By.cssSelector(".productinfo a.add-to-cart[data-product-id='" + productId + "']"));
        waitVisible(cartModal);
        return this;
    }

    @Step("Click 'Continue Shopping' in the modal")
    public ProductsPage continueShopping() {
        click(continueShoppingButton);
        waitInvisible(cartModal);
        return this;
    }

    @Step("Click 'View Cart' in the modal")
    public CartPage viewCartFromModal() {
        click(viewCartLink);
        return new CartPage(driver);
    }

    @Step("Open details of product #{productId}")
    public ProductDetailPage viewProduct(int productId) {
        By viewLink = By.cssSelector("a[href='/product_details/" + productId + "']");
        scrollIntoView(waitVisible(viewLink));
        click(viewLink);
        return new ProductDetailPage(driver);
    }
}
