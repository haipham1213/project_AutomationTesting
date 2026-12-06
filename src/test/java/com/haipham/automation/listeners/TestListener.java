package com.haipham.automation.listeners;

import com.haipham.automation.config.ConfigReader;
import com.haipham.automation.driver.DriverManager;
import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * - Logs the start/result of every test.
 * - Attaches a screenshot, the current URL and the page source to Allure when a UI test fails.
 *   This runs right after the test method (before @AfterMethod closes the browser).
 * - Writes environment.properties so the Allure report shows browser and URL.
 */
public class TestListener implements ITestListener, IInvokedMethodListener, ISuiteListener {

    private static final Logger log = LogManager.getLogger(TestListener.class);

    @Override
    public void onStart(ISuite suite) {
        writeAllureEnvironment();
    }

    @Override
    public void onTestStart(ITestResult result) {
        log.info("START  {}", testName(result));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        log.info("PASS   {}", testName(result));
    }

    @Override
    public void onTestFailure(ITestResult result) {
        log.error("FAIL   {} -> {}", testName(result), String.valueOf(result.getThrowable()));
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("SKIP   {}", testName(result));
    }

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult result) {
        if (method.isTestMethod() && result.getStatus() == ITestResult.FAILURE && DriverManager.hasDriver()) {
            attachBrowserState(DriverManager.getDriver());
        }
    }

    private void attachBrowserState(WebDriver driver) {
        try {
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment("Screenshot on failure", "image/png", new ByteArrayInputStream(png), "png");
            Allure.addAttachment("URL", driver.getCurrentUrl());
            Allure.addAttachment("Page source", "text/html", driver.getPageSource(), "html");
        } catch (Exception e) {
            log.warn("Could not capture browser state: {}", e.getMessage());
        }
    }

    private void writeAllureEnvironment() {
        Path dir = Paths.get(System.getProperty("allure.results.directory", "target/allure-results"));
        Properties env = new Properties();
        env.setProperty("Browser", ConfigReader.get("browser"));
        env.setProperty("Headless", ConfigReader.get("headless"));
        env.setProperty("Base URL", ConfigReader.baseUrl());
        env.setProperty("API URL", ConfigReader.apiBaseUrl());
        env.setProperty("Java", System.getProperty("java.version"));
        env.setProperty("OS", System.getProperty("os.name"));
        try {
            Files.createDirectories(dir);
            try (OutputStream out = Files.newOutputStream(dir.resolve("environment.properties"))) {
                env.store(out, "Allure environment");
            }
        } catch (IOException e) {
            log.warn("Could not write Allure environment file: {}", e.getMessage());
        }
    }

    private static String testName(ITestResult result) {
        return result.getTestClass().getRealClass().getSimpleName() + "." + result.getMethod().getMethodName();
    }
}
