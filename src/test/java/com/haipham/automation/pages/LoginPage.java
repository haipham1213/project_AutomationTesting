package com.haipham.automation.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * "Signup / Login" page: contains both the login form and the new-user signup form.
 */
public class LoginPage extends BasePage {

    // Login form
    private final By loginHeading = By.cssSelector(".login-form h2");
    private final By loginEmail = By.cssSelector("input[data-qa='login-email']");
    private final By loginPassword = By.cssSelector("input[data-qa='login-password']");
    private final By loginButton = By.cssSelector("button[data-qa='login-button']");
    private final By loginError = By.cssSelector(".login-form p");

    // Signup form
    private final By signupHeading = By.cssSelector(".signup-form h2");
    private final By signupName = By.cssSelector("input[data-qa='signup-name']");
    private final By signupEmail = By.cssSelector("input[data-qa='signup-email']");
    private final By signupButton = By.cssSelector("button[data-qa='signup-button']");
    private final By signupError = By.cssSelector(".signup-form p");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open login page")
    public LoginPage open() {
        openPath("/login");
        return this;
    }

    public boolean isLoginFormDisplayed() {
        return isDisplayed(loginHeading) && isDisplayed(loginEmail);
    }

    public String getLoginHeading() {
        return getText(loginHeading);
    }

    public String getSignupHeading() {
        return getText(signupHeading);
    }

    @Step("Login with e-mail '{email}'")
    public HomePage login(String email, String password) {
        submitLogin(email, password);
        return new HomePage(driver);
    }

    /** Use when the login is expected to fail; the browser stays on this page. */
    @Step("Try to login with e-mail '{email}'")
    public LoginPage loginExpectingError(String email, String password) {
        submitLogin(email, password);
        return this;
    }

    public String getLoginErrorMessage() {
        return getText(loginError);
    }

    @Step("Start signup with name '{name}' and e-mail '{email}'")
    public SignupPage startSignup(String name, String email) {
        submitSignup(name, email);
        return new SignupPage(driver);
    }

    @Step("Try to signup with already used e-mail '{email}'")
    public LoginPage startSignupExpectingError(String name, String email) {
        submitSignup(name, email);
        return this;
    }

    public String getSignupErrorMessage() {
        return getText(signupError);
    }

    private void submitLogin(String email, String password) {
        type(loginEmail, email);
        type(loginPassword, password);
        click(loginButton);
    }

    private void submitSignup(String name, String email) {
        type(signupName, name);
        type(signupEmail, email);
        click(signupButton);
    }
}
