package com.haipham.automation.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckoutPage extends BasePage {

    private final By deliveryAddress = By.id("address_delivery");
    private final By billingAddress = By.id("address_invoice");
    private final By commentBox = By.cssSelector("textarea[name='message']");
    private final By placeOrderButton = By.cssSelector("a[href='/payment']");

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    public String getDeliveryAddress() {
        return getText(deliveryAddress);
    }

    public String getBillingAddress() {
        return getText(billingAddress);
    }

    @Step("Add order comment")
    public CheckoutPage enterComment(String comment) {
        type(commentBox, comment);
        return this;
    }

    @Step("Click 'Place Order'")
    public PaymentPage placeOrder() {
        click(placeOrderButton);
        return new PaymentPage(driver);
    }
}
