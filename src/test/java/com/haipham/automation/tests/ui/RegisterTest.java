package com.haipham.automation.tests.ui;

import com.haipham.automation.base.BaseTest;
import com.haipham.automation.models.User;
import com.haipham.automation.pages.AccountStatusPage;
import com.haipham.automation.pages.HomePage;
import com.haipham.automation.pages.LoginPage;
import com.haipham.automation.pages.SignupPage;
import com.haipham.automation.utils.TestDataFactory;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

@Epic("Web UI")
@Feature("Register")
public class RegisterTest extends BaseTest {

    @Test(description = "New user can register, then delete the account (end-to-end)")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Full registration through the UI, verifies the user is logged in, then deletes the account through the UI.")
    public void registerNewUserAndDeleteAccount() {
        User user = TestDataFactory.newUser();
        registerForCleanUp(user); // safety net if the test fails before the UI deletion

        LoginPage loginPage = new LoginPage(driver()).open();
        assertEquals(loginPage.getSignupHeading().toLowerCase(), "new user signup!");

        SignupPage signupPage = loginPage.startSignup(user.getName(), user.getEmail());
        assertTrue(signupPage.isLoaded(), "'Enter Account Information' page should be shown");
        assertEquals(signupPage.getPrefilledName(), user.getName(), "Pre-filled name");
        assertEquals(signupPage.getPrefilledEmail(), user.getEmail(), "Pre-filled e-mail");

        AccountStatusPage created = signupPage
                .fillAccountInformation(user)
                .fillAddressInformation(user)
                .clickCreateAccount();
        assertEquals(created.getAccountCreatedTitle().toUpperCase(), "ACCOUNT CREATED!");

        HomePage home = created.clickContinue();
        assertEquals(home.header().getLoggedInUsername(), user.getName(), "Logged-in username");

        AccountStatusPage deleted = home.header().deleteAccount();
        assertEquals(deleted.getAccountDeletedTitle().toUpperCase(), "ACCOUNT DELETED!");
    }

    @Test(description = "Signup is rejected when the e-mail is already registered")
    @Severity(SeverityLevel.CRITICAL)
    public void registerWithExistingEmail() {
        User existing = createUserViaApi();

        LoginPage loginPage = new LoginPage(driver()).open()
                .startSignupExpectingError("Another Name", existing.getEmail());

        assertEquals(loginPage.getSignupErrorMessage(), "Email Address already exist!");
    }
}
