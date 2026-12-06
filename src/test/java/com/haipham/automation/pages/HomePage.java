package com.haipham.automation.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {

    private final By slider = By.id("slider");
    private final By featuresItems = By.cssSelector(".features_items");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    @Step("Open home page")
    public HomePage open() {
        openPath("/");
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(slider) && isDisplayed(featuresItems);
    }
}
