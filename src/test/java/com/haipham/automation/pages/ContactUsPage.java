package com.haipham.automation.pages;

import com.haipham.automation.models.ContactMessage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class ContactUsPage extends BasePage {

    private final By heading = By.xpath("//h2[contains(., 'Get In Touch')]");
    private final By name = By.cssSelector("input[data-qa='name']");
    private final By email = By.cssSelector("input[data-qa='email']");
    private final By subject = By.cssSelector("input[data-qa='subject']");
    private final By message = By.cssSelector("textarea[data-qa='message']");
    private final By uploadFile = By.name("upload_file");
    private final By submitButton = By.cssSelector("input[data-qa='submit-button']");
    private final By successMessage = By.cssSelector("div.status.alert-success");

    public ContactUsPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open 'Contact us' page")
    public ContactUsPage open() {
        openPath("/contact_us");
        return this;
    }

    public String getHeading() {
        return getText(heading);
    }

    @Step("Fill contact form")
    public ContactUsPage fillForm(ContactMessage data) {
        type(name, data.name());
        type(email, data.email());
        type(subject, data.subject());
        type(message, data.message());
        return this;
    }

    @Step("Attach file {absolutePath}")
    public ContactUsPage attachFile(String absolutePath) {
        // sendKeys on <input type=file> uploads without opening the OS dialog (no Robot API needed)
        driver.findElement(uploadFile).sendKeys(absolutePath);
        return this;
    }

    @Step("Submit form and accept the confirmation dialog")
    public ContactUsPage submit() {
        // Plain click here: the submit opens a JS confirm(), and BasePage.click() reads the URL afterwards,
        // which is not allowed while a browser dialog is open.
        waitClickable(submitButton).click();
        wait.until(ExpectedConditions.alertIsPresent()).accept();
        return this;
    }

    public String getSuccessMessage() {
        return getText(successMessage);
    }
}
