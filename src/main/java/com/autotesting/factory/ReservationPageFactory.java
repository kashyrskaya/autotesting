package com.autotesting.factory;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class ReservationPageFactory extends BaseFactoryPage<ReservationPageFactory> {

    public static final String URL = "https://automationintesting.online/reservation/";

    @FindBy(xpath = "//h2[contains(text(),'Room Description')]/following-sibling::p")
    private WebElement roomDescriptionParagraph;

    @FindBy(id = "doReservation")
    private WebElement ReserveNowButton;

    public ReservationPageFactory(WebDriver driver) {
        super(driver, "https://automationintesting.online/reservation/");
        PageFactory.initElements(driver, this);
    }

    public boolean isUrlValid() {
        return waitForUrlContains(URL);
    }

    public boolean isRoomDescriptionDisplayed() {
        return isDisplayed(roomDescriptionParagraph);
    }

    public boolean isReserveNowButtonDisplayed() {
        return isDisplayed(ReserveNowButton);
    }

}
