package com.autotesting.factory;

import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public abstract class BaseFactoryPage<T extends BaseFactoryPage<T>> {

    protected final WebDriver driver;
    protected final WebDriverWait wait;
    protected final JavascriptExecutor js;
    private final String url;

    public BaseFactoryPage(WebDriver driver, String url) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        this.js = (JavascriptExecutor) driver;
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

    public boolean waitForUrlContains(String expectedUrlFragment) {
        try {
            return wait.until(ExpectedConditions.urlContains(expectedUrlFragment));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void scrollBy(int x, int y) {
        js.executeScript("window.scrollBy(arguments[0], arguments[1]);", x, y);
    }

    /**
     * Scrolls the window to the very top.
     */
    public void scrollToTop() {
        js.executeScript("window.scrollTo(0, 0);");
    }

    public void scrollDown() {
        scrollBy(0, 1000); // Standard generic scroll down
    }

    /**
     * Instantly scrolls an element into the center of the viewport.
     */
    public void scrollIntoView(WebElement element) {
        js.executeScript("arguments[0].scrollIntoView({behavior: 'instant', block: 'center'});", element);
    }

    /**
     * Waits for an element to be visible and scrolls it into the viewport.
     */
    public void scrollToElement(WebElement element) {
        wait.until(ExpectedConditions.visibilityOf(element));
        scrollIntoView(element);
    }

    /**
     * Executes an action/assertion, retrying automatically if a DOM re-render causes a StaleElementReferenceException.
     */
    public void waitIgnoringStale(Runnable action) {
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .ignoring(StaleElementReferenceException.class)
                .until(d -> {
                    action.run();
                    return true;
                });
    }

    /**
     * Checks if a WebElement is currently within the visible browser viewport
     * boundaries.
     */
    public boolean isElementInViewport(WebElement element) {
        return (Boolean) js.executeScript(
                "var rect = arguments[0].getBoundingClientRect();" +
                        "return (rect.top >= 0 && rect.bottom <= (window.innerHeight || document.documentElement.clientHeight));",
                element);
    }

    /**
     * Scrolls to an element, waits until clickable, and clicks it.
     * Falls back to JavaScript click if intercepted by fixed headers or animations.
     */
    public void click(WebElement element) {
        scrollIntoView(element);
        try {
            wait.until(ExpectedConditions.elementToBeClickable(element)).click();
        } catch (ElementClickInterceptedException | TimeoutException e) {
            clickViaJs(element);
        }
    }

    /**
     * Direct click via JavaScript execution.
     */
    public void clickViaJs(WebElement element) {
        js.executeScript("arguments[0].click();", element);
    }
}
