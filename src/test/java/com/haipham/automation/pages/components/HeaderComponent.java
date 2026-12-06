package com.haipham.automation.pages.components;

import com.haipham.automation.pages.AccountStatusPage;
import com.haipham.automation.pages.BasePage;
import com.haipham.automation.pages.CartPage;
import com.haipham.automation.pages.ContactUsPage;
import com.haipham.automation.pages.LoginPage;
import com.haipham.automation.pages.ProductsPage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Top navigation bar. It is a component (not a page) because it appears on every page.
 */
public class HeaderComponent extends BasePage {

    private final By productsLink = By.cssSelector(".shop-menu a[href='/products']");
    private final By cartLink = By.cssSelector(".shop-menu a[href='/view_cart']");
    private final By loginLink = By.cssSelector(".shop-menu a[href='/login']");
    private final By logoutLink = By.cssSelector(".shop-menu a[href='/logout']");
    private final By deleteAccountLink = By.cssSelector(".shop-menu a[href='/delete_account']");
    private final By contactUsLink = By.cssSelector(".shop-menu a[href='/contact_us']");
    private final By loggedInAsUsername = By.xpath("//a[contains(., 'Logged in as')]/b");

    public HeaderComponent(WebDriver driver) {
        super(driver);
    }

    @Step("Go to 'Signup / Login' page")
    public LoginPage goToLogin() {
        click(loginLink);
        return new LoginPage(driver);
    }

    @Step("Go to 'Products' page")
    public ProductsPage goToProducts() {
        click(productsLink);
        return new ProductsPage(driver);
    }

    @Step("Go to 'Cart' page")
    public CartPage goToCart() {
        click(cartLink);
        return new CartPage(driver);
    }

    @Step("Go to 'Contact us' page")
    public ContactUsPage goToContactUs() {
        click(contactUsLink);
        return new ContactUsPage(driver);
    }

    public boolean isLoggedIn() {
        return isDisplayed(loggedInAsUsername);
    }

    public String getLoggedInUsername() {
        return getText(loggedInAsUsername);
    }

    @Step("Logout")
    public LoginPage logout() {
        click(logoutLink);
        return new LoginPage(driver);
    }

    @Step("Delete account from the header")
    public AccountStatusPage deleteAccount() {
        click(deleteAccountLink);
        return new AccountStatusPage(driver);
    }
}
