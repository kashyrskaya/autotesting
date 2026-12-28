package com.autotesting.factory.components;

import com.autotesting.model.RoomCardDetails;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/**
 * Component object representing a single room card in the 'Our Rooms' section.
 */
public class RoomCardComponent {

    private static final By IMAGE = By.cssSelector("img.card-img-top");
    private static final By TITLE = By.cssSelector("h5.card-title");
    private static final By DESCRIPTION = By.cssSelector("p.card-text");
    private static final By PRICE = By.cssSelector(".card-footer .fw-bold");
    private static final By BOOK_BUTTON = By.cssSelector("a[href*='/reservation/']");

    private final WebElement root;

    public RoomCardComponent(WebElement root) {
        this.root = root;
    }

    public boolean isDisplayed() {
        return root.isDisplayed();
    }

    public boolean isImageVisible() {
        return root.findElement(IMAGE).isDisplayed();
    }

    public String getTitle() {
        return root.findElement(TITLE).getText().trim();
    }

    public String getDescription() {
        return root.findElement(DESCRIPTION).getText().trim();
    }

    public String getPriceText() {
        return root.findElement(PRICE).getText().trim();
    }

    public boolean isBookButtonDisplayed() {
        return getBookButton().isDisplayed();
    }

    public boolean isBookButtonEnabled() {
        return getBookButton().isEnabled();
    }

    public String getBookButtonText() {
        return getBookButton().getText().trim();
    }

    public RoomCardDetails toDetails() {
        boolean displayed = isDisplayed();
        if (!displayed) {
            return new RoomCardDetails(false, false, "", "", "", false, false, "");
        }
        WebElement bookButton = getBookButton();
        return new RoomCardDetails(
                true,
                isImageVisible(),
                getTitle(),
                getDescription(),
                getPriceText(),
                bookButton.isDisplayed(),
                bookButton.isEnabled(),
                bookButton.getText().trim()
        );
    }

    private WebElement getBookButton() {
        return root.findElement(BOOK_BUTTON);
    }
}
