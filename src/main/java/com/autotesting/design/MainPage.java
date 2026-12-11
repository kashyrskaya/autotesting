package com.autotesting.design;

import com.autotesting.config.AppRoute;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class MainPage extends BasePage<MainPage> {

    private final By adminButton = By.cssSelector("a[href='/admin']");

    public MainPage(WebDriver driver) {
        super(driver, AppRoute.MAIN.fullUrl());
    }

    public LoginPage clickAdminButton() {
        click(adminButton);
        return new LoginPage(driver);
    }

}
