package com.autotesting.design;

import com.autotesting.config.AppRoute;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AdminRoomsPage extends BasePage<AdminRoomsPage> {

    private final By roomsButton = By.cssSelector("a[href='/admin/rooms']");

    public AdminRoomsPage(WebDriver driver) {
        super(driver, AppRoute.ADMIN_ROOMS.fullUrl());
    }

    public boolean isRoomsButtonDisplayed() {
        return isDisplayed(roomsButton);
    }
}
