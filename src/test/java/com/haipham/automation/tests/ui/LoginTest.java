package com.haipham.automation.tests.ui;

import com.haipham.automation.base.BaseTest;
import com.haipham.automation.dataproviders.TestDataProviders;
import com.haipham.automation.models.LoginData;
import com.haipham.automation.models.User;
import com.haipham.automation.pages.HomePage;
import com.haipham.automation.pages.LoginPage;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

@Epic("Web UI")
@Feature("Login")
public class LoginTest extends BaseTest {

    @Test(description = "User can log in with valid credentials")
    @Severity(SeverityLevel.BLOCKER)
    @Description("User is created through the API, then logs in through the UI. Header must show 'Logged in as <name>'.")
    public void loginWithValidCredentials() {
        User user = createUserViaApi();

        HomePage home = new LoginPage(driver()).open().login(user.getEmail(), user.getPassword());

        assertTrue(home.header().isLoggedIn(), "User should be logged in");
        assertEquals(home.header().getLoggedInUsername(), user.getName(), "Logged-in username");
    }

    @Test(description = "Login fails with invalid credentials",
            dataProvider = "invalidLogins", dataProviderClass = TestDataProviders.class)
    @Severity(SeverityLevel.CRITICAL)
    public void loginWithInvalidCredentials(LoginData data) {
        LoginPage loginPage = new LoginPage(driver()).open()
                .loginExpectingError(data.email(), data.password());

        assertEquals(loginPage.getLoginErrorMessage(), data.expectedError(), "Error message");
        assertTrue(loginPage.getCurrentUrl().contains("/login"), "User should stay on the login page");
    }

    @Test(description = "Logged-in user can log out")
    @Severity(SeverityLevel.NORMAL)
    public void logout() {
        User user = createUserViaApi();
        HomePage home = new LoginPage(driver()).open().login(user.getEmail(), user.getPassword());

        LoginPage loginPage = home.header().logout();

        assertTrue(loginPage.isLoginFormDisplayed(), "Login form should be displayed after logout");
        assertTrue(loginPage.getCurrentUrl().contains("/login"), "URL after logout");
    }
}
