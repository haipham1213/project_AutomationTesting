package com.haipham.automation.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Confirmation page shown after an account is created ("ACCOUNT CREATED!")
 * or deleted ("ACCOUNT DELETED!").
 */
public class AccountStatusPage extends BasePage {

    private final By accountCreatedTitle = By.cssSelector("h2[data-qa='account-created']");
    private final By accountDeletedTitle = By.cssSelector("h2[data-qa='account-deleted']");
    private final By continueButton = By.cssSelector("a[data-qa='continue-button']");

    public AccountStatusPage(WebDriver driver) {
        super(driver);
    }

    public String getAccountCreatedTitle() {
        return getText(accountCreatedTitle);
    }

    public String getAccountDeletedTitle() {
        return getText(accountDeletedTitle);
    }

    @Step("Click 'Continue'")
    public HomePage clickContinue() {
        click(continueButton);
        return new HomePage(driver);
    }
}
