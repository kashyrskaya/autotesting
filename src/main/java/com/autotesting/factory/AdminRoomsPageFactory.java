package com.autotesting.factory;

import com.autotesting.config.AppRoute;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class AdminRoomsPageFactory extends BaseFactoryPage<AdminRoomsPageFactory> {

    @FindBy(css = "a[href='/admin/rooms']")
    private WebElement roomsButton;
    
    public AdminRoomsPageFactory(WebDriver driver) {
        super(driver, AppRoute.ADMIN_ROOMS.fullUrl());
        PageFactory.initElements(driver, this);
    }

    public boolean isRoomsButtonDisplayed() {
        return isDisplayed(roomsButton);
    }
}
