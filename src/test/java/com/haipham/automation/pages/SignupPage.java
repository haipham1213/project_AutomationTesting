package com.haipham.automation.pages;

import com.haipham.automation.models.User;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * "Enter Account Information" page, shown after submitting the signup form.
 */
public class SignupPage extends BasePage {

    private final By pageHeading = By.xpath("//h2[contains(.,'Enter Account Information')]");
    private final By titleMr = By.id("id_gender1");
    private final By titleMrs = By.id("id_gender2");
    private final By nameInput = By.cssSelector("input[data-qa='name']");
    private final By emailInput = By.cssSelector("input[data-qa='email']");
    private final By password = By.cssSelector("input[data-qa='password']");
    private final By birthDay = By.cssSelector("select[data-qa='days']");
    private final By birthMonth = By.cssSelector("select[data-qa='months']");
    private final By birthYear = By.cssSelector("select[data-qa='years']");
    private final By newsletter = By.id("newsletter");
    private final By specialOffers = By.id("optin");

    private final By firstName = By.cssSelector("input[data-qa='first_name']");
    private final By lastName = By.cssSelector("input[data-qa='last_name']");
    private final By company = By.cssSelector("input[data-qa='company']");
    private final By address1 = By.cssSelector("input[data-qa='address']");
    private final By address2 = By.cssSelector("input[data-qa='address2']");
    private final By country = By.cssSelector("select[data-qa='country']");
    private final By state = By.cssSelector("input[data-qa='state']");
    private final By city = By.cssSelector("input[data-qa='city']");
    private final By zipcode = By.cssSelector("input[data-qa='zipcode']");
    private final By mobileNumber = By.cssSelector("input[data-qa='mobile_number']");
    private final By createAccountButton = By.cssSelector("button[data-qa='create-account']");

    public SignupPage(WebDriver driver) {
        super(driver);
    }

    public boolean isLoaded() {
        return isDisplayed(pageHeading);
    }

    /** Name and e-mail are pre-filled from the previous step. */
    public String getPrefilledName() {
        return waitVisible(nameInput).getDomProperty("value");
    }

    public String getPrefilledEmail() {
        return waitVisible(emailInput).getDomProperty("value");
    }

    @Step("Fill account information")
    public SignupPage fillAccountInformation(User user) {
        click("Mrs".equalsIgnoreCase(user.getTitle()) ? titleMrs : titleMr);
        type(password, user.getPassword());
        selectByValue(birthDay, user.getBirthDay());
        selectByValue(birthMonth, user.getBirthMonth());
        selectByValue(birthYear, user.getBirthYear());
        click(newsletter);
        click(specialOffers);
        return this;
    }

    @Step("Fill address information")
    public SignupPage fillAddressInformation(User user) {
        type(firstName, user.getFirstName());
        type(lastName, user.getLastName());
        type(company, user.getCompany());
        type(address1, user.getAddress1());
        type(address2, user.getAddress2());
        selectByVisibleText(country, user.getCountry());
        type(state, user.getState());
        type(city, user.getCity());
        type(zipcode, user.getZipcode());
        type(mobileNumber, user.getMobileNumber());
        return this;
    }

    @Step("Click 'Create Account'")
    public AccountStatusPage clickCreateAccount() {
        click(createAccountButton);
        return new AccountStatusPage(driver);
    }
}
