package com.haipham.automation.base;

import com.haipham.automation.api.AccountApi;
import com.haipham.automation.config.ConfigReader;
import com.haipham.automation.driver.DriverManager;
import com.haipham.automation.models.User;
import com.haipham.automation.utils.TestDataFactory;
import io.qameta.allure.Allure;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.util.ArrayList;
import java.util.List;

/**
 * Parent of all UI tests: opens a fresh browser before each test and closes it afterwards.
 * <p>
 * UI tests that need a registered user create it through the API ({@link #createUserViaApi()}),
 * which is much faster and more reliable than registering through the UI every time.
 * Users created this way are deleted automatically after the test.
 * <p>
 * The UI suite runs with parallel="classes": each test class runs in a single thread,
 * so instance fields such as {@link #usersToCleanUp} are never shared between threads.
 */
public abstract class BaseTest {

    protected final Logger log = LogManager.getLogger(getClass());
    protected final AccountApi accountApi = new AccountApi();
    private final List<User> usersToCleanUp = new ArrayList<>();

    @BeforeMethod(alwaysRun = true)
    public void setUpBrowser() {
        DriverManager.initDriver();
        driver().get(ConfigReader.baseUrl());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownBrowser() {
        DriverManager.quitDriver();
        cleanUpUsers();
    }

    protected WebDriver driver() {
        return DriverManager.getDriver();
    }

    /** Registers a brand new user through the API and schedules it for deletion after the test. */
    protected User createUserViaApi() {
        User user = TestDataFactory.newUser();
        Response response = accountApi.createAccount(user);
        int code = response.jsonPath().getInt("responseCode");
        if (code != 201) {
            throw new IllegalStateException("Test setup failed, could not create user via API: " + response.asString());
        }
        registerForCleanUp(user);
        Allure.parameter("Test user", user.getEmail());
        log.info("Created test user {} via API", user.getEmail());
        return user;
    }

    /** For users created through the UI: make sure they are removed even if the test fails half-way. */
    protected void registerForCleanUp(User user) {
        usersToCleanUp.add(user);
    }

    private void cleanUpUsers() {
        for (User user : usersToCleanUp) {
            try {
                accountApi.deleteAccount(user.getEmail(), user.getPassword());
            } catch (Exception e) {
                log.warn("Could not delete test user {}: {}", user.getEmail(), e.getMessage());
            }
        }
        usersToCleanUp.clear();
    }
}
