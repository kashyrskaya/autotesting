package com.autotesting.factory;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.NoSuchElementException;

import java.time.Duration;

public abstract class BaseFactoryPage<T extends BaseFactoryPage<T>> {

    protected final WebDriver driver;
    protected final WebDriverWait wait;
    private final String url;

    public BaseFactoryPage(WebDriver driver, String url) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        this.url = url;
    }

    @SuppressWarnings("unchecked")
    public T navigateTo() {
        if (!driver.getCurrentUrl().equals(url)) {
            driver.get(url);
        }
        return (T) this;
    }

    public boolean isDisplayed(WebElement element) {
        try {
            return wait.until(ExpectedConditions.visibilityOf(element)).isDisplayed();
        } catch (NoSuchElementException | TimeoutException e) {
            return false;
        }
    }

    public boolean isEnabled(WebElement element) {
        try {
            return wait.until(ExpectedConditions.elementToBeClickable(element)).isEnabled();
        } catch (NoSuchElementException | TimeoutException e) {
            return false;
        }
    }

    public boolean waitForUrl(String expectedUrl) {
        try {
            return wait.until(ExpectedConditions.urlToBe(expectedUrl));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String getUrl() {
        return url;
    }

    public String getCurrentUrl() {
        waitForUrl(url);
        return driver.getCurrentUrl();
    }
}
