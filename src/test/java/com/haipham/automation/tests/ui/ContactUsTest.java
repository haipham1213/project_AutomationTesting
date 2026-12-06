package com.haipham.automation.tests.ui;

import com.haipham.automation.base.BaseTest;
import com.haipham.automation.models.ContactMessage;
import com.haipham.automation.pages.ContactUsPage;
import com.haipham.automation.pages.HomePage;
import com.haipham.automation.utils.JsonDataReader;
import com.haipham.automation.utils.ResourceUtils;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;

@Epic("Web UI")
@Feature("Contact us")
public class ContactUsTest extends BaseTest {

    @Test(description = "Submit the contact form with a file attachment")
    @Severity(SeverityLevel.NORMAL)
    public void submitContactFormWithAttachment() {
        ContactMessage data = JsonDataReader.read("contact-message.json", ContactMessage.class);

        ContactUsPage contactUs = new HomePage(driver()).header().goToContactUs();
        assertEquals(contactUs.getHeading().toUpperCase(), "GET IN TOUCH");

        contactUs.fillForm(data)
                .attachFile(ResourceUtils.absolutePath(data.attachment()))
                .submit();

        assertEquals(contactUs.getSuccessMessage(), "Success! Your details have been submitted successfully.");
    }
}
