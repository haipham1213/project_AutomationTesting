package com.haipham.automation.driver;

import com.haipham.automation.config.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.chromium.ChromiumOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;
import java.util.List;

/**
 * Creates WebDriver instances. Drivers are resolved automatically by Selenium Manager,
 * so no chromedriver.exe needs to be committed to the repository.
 */
public final class DriverFactory {

    private static final Logger log = LogManager.getLogger(DriverFactory.class);

    /**
     * Ad/tracking hosts used by the site under test. Google "vignette" ads can cover the page
     * and intercept clicks, so we resolve them to nowhere to keep tests stable.
     */
    private static final List<String> AD_HOSTS = List.of(
            "pagead2.googlesyndication.com",
            "tpc.googlesyndication.com",
            "googleads.g.doubleclick.net",
            "fundingchoicesmessages.google.com",
            "ep1.adtrafficquality.google",
            "ep2.adtrafficquality.google");

    private DriverFactory() {
    }

    public static WebDriver createDriver() {
        BrowserType browser = BrowserType.from(ConfigReader.get("browser"));
        boolean headless = ConfigReader.getBoolean("headless");
        log.info("Starting {} (headless={})", browser, headless);

        WebDriver driver = switch (browser) {
            case CHROME -> new ChromeDriver(chromiumArgs(new ChromeOptions(), headless));
            case EDGE -> new EdgeDriver(chromiumArgs(new EdgeOptions(), headless));
            case FIREFOX -> new FirefoxDriver(firefoxOptions(headless));
        };

        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigReader.getInt("page.load.timeout")));
        if (!headless) {
            driver.manage().window().maximize();
        }
        return driver;
    }

    private static <T extends ChromiumOptions<T>> T chromiumArgs(T options, boolean headless) {
        if (headless) {
            options.addArguments("--headless=new");
        }
        String rules = String.join(", ", AD_HOSTS.stream().map(h -> "MAP " + h + " 127.0.0.1").toList());
        options.addArguments(
                "--window-size=1920,1080",
                "--disable-notifications",
                "--disable-search-engine-choice-screen",
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--host-resolver-rules=" + rules);
        return options;
    }

    private static FirefoxOptions firefoxOptions(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        if (headless) {
            options.addArguments("-headless");
        }
        options.addArguments("--width=1920", "--height=1080");
        // Resolve ad hosts to localhost (same idea as the Chromium host-resolver rule)
        options.addPreference("network.dns.localDomains", String.join(",", AD_HOSTS));
        options.addPreference("dom.webnotifications.enabled", false);
        return options;
    }
}
