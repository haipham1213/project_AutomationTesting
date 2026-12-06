package com.haipham.automation.tests.api;

import com.haipham.automation.api.AccountApi;
import com.haipham.automation.models.User;
import com.haipham.automation.utils.TestDataFactory;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.path.json.JsonPath;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import static org.testng.Assert.assertEquals;

@Epic("REST API")
@Feature("Account")
public class AccountApiTest extends BaseApiTest {

    private final AccountApi accountApi = new AccountApi();

    @Test(description = "Full account lifecycle: create -> read -> verify login -> update -> delete")
    @Severity(SeverityLevel.BLOCKER)
    @Description("CRUD flow on /createAccount, /getUserDetailByEmail, /verifyLogin, /updateAccount and /deleteAccount.")
    public void accountLifecycle() {
        User user = TestDataFactory.newUser();
        try {
            assertMessage(accountApi.createAccount(user), 201, "User created!");

            JsonPath detail = assertResponseCode(accountApi.getUserDetailByEmail(user.getEmail()), 200);
            SoftAssert soft = new SoftAssert();
            soft.assertEquals(detail.getString("user.email"), user.getEmail(), "email");
            soft.assertEquals(detail.getString("user.name"), user.getName(), "name");
            soft.assertEquals(detail.getString("user.first_name"), user.getFirstName(), "first_name");
            soft.assertEquals(detail.getString("user.city"), user.getCity(), "city");
            soft.assertAll();

            assertMessage(accountApi.verifyLogin(user.getEmail(), user.getPassword()), 200, "User exists!");

            User updated = new User(user);
            updated.setCity("Ho Chi Minh City");
            assertMessage(accountApi.updateAccount(updated), 200, "User updated!");
            JsonPath afterUpdate = assertResponseCode(accountApi.getUserDetailByEmail(user.getEmail()), 200);
            assertEquals(afterUpdate.getString("user.city"), "Ho Chi Minh City", "city after update");

            assertMessage(accountApi.deleteAccount(user.getEmail(), user.getPassword()), 200, "Account deleted!");
            assertMessage(accountApi.verifyLogin(user.getEmail(), user.getPassword()), 404, "User not found!");
        } finally {
            // Clean up even if an assertion failed in the middle (ignored if already deleted)
            accountApi.deleteAccount(user.getEmail(), user.getPassword());
        }
    }

    @Test(description = "POST /verifyLogin with unknown user returns 404")
    @Severity(SeverityLevel.CRITICAL)
    public void verifyLoginWithUnknownUser() {
        assertMessage(accountApi.verifyLogin(TestDataFactory.uniqueEmail(), "wrong-password"), 404, "User not found!");
    }

    @Test(description = "POST /verifyLogin without e-mail returns 400")
    @Severity(SeverityLevel.NORMAL)
    public void verifyLoginWithoutEmail() {
        assertMessage(accountApi.verifyLoginWithoutEmail("any-password"), 400,
                "Bad request, email or password parameter is missing in POST request.");
    }

    @Test(description = "DELETE /verifyLogin is not supported")
    @Severity(SeverityLevel.NORMAL)
    public void deleteVerifyLoginIsNotAllowed() {
        assertMessage(accountApi.deleteVerifyLogin(), 405, "This request method is not supported.");
    }

    @Test(description = "GET /getUserDetailByEmail with unknown e-mail returns 404")
    @Severity(SeverityLevel.NORMAL)
    public void getUserDetailWithUnknownEmail() {
        assertMessage(accountApi.getUserDetailByEmail(TestDataFactory.uniqueEmail()), 404,
                "Account not found with this email, try another email!");
    }
}
