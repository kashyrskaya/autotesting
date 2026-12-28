package com.autotesting.core.driver;

import io.github.bonigarcia.wdm.WebDriverManager;

import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;

/**
 * Factory class for creating and configuring WebDriver instances.
 */
public class WebDriverFactory {

    private static final Duration DEFAULT_IMPLICIT_WAIT = Duration.ofSeconds(10);
    private static final Duration DEFAULT_PAGE_LOAD_TIMEOUT = Duration.ofSeconds(30);
    private static final int DEFAULT_WINDOW_WIDTH = 1920;
    private static final int DEFAULT_WINDOW_HEIGHT = 1080;

    /**
     * Creates a WebDriver instance based on browser name.
     *
     * @param browser  "chrome" or "firefox"
     * @param headless whether to run in headless mode
     * @return configured WebDriver
     */
    public static WebDriver createDriver(String browser, boolean headless) {
        WebDriver driver;

        if (browser == null) {
            browser = "chrome";
        }

        switch (browser.toLowerCase().trim()) {
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                if (headless) {
                    firefoxOptions.addArguments("-headless");
                }
                driver = new FirefoxDriver(firefoxOptions);
                break;

            case "chrome":
            default:
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOptions = new ChromeOptions();
                if (headless) {
                    chromeOptions.addArguments("--headless=new");
                }
                chromeOptions.addArguments("--remote-allow-origins=*");
                chromeOptions.addArguments("--no-sandbox");
                chromeOptions.addArguments("--disable-dev-shm-usage");
                driver = new ChromeDriver(chromeOptions);
                break;
        }

        driver.manage().timeouts().implicitlyWait(DEFAULT_IMPLICIT_WAIT);
        driver.manage().timeouts().pageLoadTimeout(DEFAULT_PAGE_LOAD_TIMEOUT);
        if (headless) {
            driver.manage().window().setSize(getHeadlessWindowSize());
        } else {
            driver.manage().window().maximize();
        }

        return driver;
    }

    public static WebDriver createDriver() {
        // Default to chrome non-headless or via system property
        String browser = System.getProperty("browser", "chrome");
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "false"));
        return createDriver(browser, headless);
    }

    private static Dimension getHeadlessWindowSize() {
        int width = parseDimension("windowWidth", DEFAULT_WINDOW_WIDTH);
        int height = parseDimension("windowHeight", DEFAULT_WINDOW_HEIGHT);
        return new Dimension(width, height);
    }

    private static int parseDimension(String propertyName, int defaultValue) {
        String value = System.getProperty(propertyName);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            int parsed = Integer.parseInt(value.trim());
            return parsed > 0 ? parsed : defaultValue;
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
