package com.haipham.automation.pages;

import com.haipham.automation.config.ConfigReader;
import com.haipham.automation.pages.components.HeaderComponent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Parent of every Page Object. Wraps Selenium calls with explicit waits,
 * so page classes never need Thread.sleep().
 */
public abstract class BasePage {

    private static final String AD_VIGNETTE_FRAGMENT = "#google_vignette";

    protected final WebDriver driver;
    protected final WebDriverWait wait;
    protected final Logger log = LogManager.getLogger(getClass());

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicit.wait")));
    }

    /** Navigation bar shared by all pages. */
    public HeaderComponent header() {
        return new HeaderComponent(driver);
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    // ------------------------------------------------------------------ navigation

    protected void openPath(String path) {
        String url = ConfigReader.baseUrl() + path;
        log.info("Open {}", url);
        driver.get(url);
    }

    // ------------------------------------------------------------------ waits

    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected List<WebElement> waitAllVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    protected void waitInvisible(By locator) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    protected void waitUrlContains(String fragment) {
        wait.until(ExpectedConditions.urlContains(fragment));
    }

    // ------------------------------------------------------------------ actions

    protected void click(By locator) {
        WebElement element = waitClickable(locator);
        try {
            element.click();
        } catch (ElementClickInterceptedException e) {
            // Something (sticky banner, ad, animation) is on top of the element: fall back to a JS click.
            log.warn("Click intercepted on {}, retrying with JavaScript", locator);
            jsClick(element);
        }
        closeAdVignetteIfPresent();
    }

    protected void jsClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    protected void type(By locator, String text) {
        WebElement element = waitVisible(locator);
        element.clear();
        element.sendKeys(text);
    }

    protected String getText(By locator) {
        return waitVisible(locator).getText().trim();
    }

    protected List<String> getTexts(By locator) {
        return waitAllVisible(locator).stream().map(e -> e.getText().trim()).toList();
    }

    protected boolean isDisplayed(By locator) {
        return isDisplayed(locator, Duration.ofSeconds(3));
    }

    protected boolean isDisplayed(By locator, Duration timeout) {
        try {
            new WebDriverWait(driver, timeout).until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected void selectByVisibleText(By locator, String text) {
        new Select(waitVisible(locator)).selectByVisibleText(text);
    }

    protected void selectByValue(By locator, String value) {
        new Select(waitVisible(locator)).selectByValue(value);
    }

    protected void scrollIntoView(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
    }

    protected void hover(WebElement element) {
        new Actions(driver).moveToElement(element).perform();
    }

    /**
     * The site sometimes shows a full-page Google ad and appends #google_vignette to the URL.
     * Ad hosts are blocked in DriverFactory; this is a last safety net.
     */
    private void closeAdVignetteIfPresent() {
        String url = driver.getCurrentUrl();
        if (url != null && url.endsWith(AD_VIGNETTE_FRAGMENT)) {
            log.warn("Ad vignette detected, reloading page without it");
            driver.get(url.replace(AD_VIGNETTE_FRAGMENT, ""));
        }
    }
}
