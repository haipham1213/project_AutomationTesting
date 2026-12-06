package com.haipham.automation.pages;

import com.haipham.automation.models.PaymentCard;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class PaymentPage extends BasePage {

    private final By nameOnCard = By.cssSelector("input[data-qa='name-on-card']");
    private final By cardNumber = By.cssSelector("input[data-qa='card-number']");
    private final By cvc = By.cssSelector("input[data-qa='cvc']");
    private final By expiryMonth = By.cssSelector("input[data-qa='expiry-month']");
    private final By expiryYear = By.cssSelector("input[data-qa='expiry-year']");
    private final By payButton = By.cssSelector("button[data-qa='pay-button']");

    private final By orderPlacedTitle = By.cssSelector("h2[data-qa='order-placed']");
    private final By orderConfirmation = By.xpath("//h2[@data-qa='order-placed']/following-sibling::p");

    public PaymentPage(WebDriver driver) {
        super(driver);
    }

    @Step("Enter test card details and click 'Pay and Confirm Order'")
    public PaymentPage pay(PaymentCard card) {
        type(nameOnCard, card.nameOnCard());
        type(cardNumber, card.cardNumber());
        type(cvc, card.cvc());
        type(expiryMonth, card.expiryMonth());
        type(expiryYear, card.expiryYear());
        click(payButton);
        return this;
    }

    public String getOrderPlacedTitle() {
        return getText(orderPlacedTitle);
    }

    public String getOrderConfirmationMessage() {
        return getText(orderConfirmation);
    }
}
