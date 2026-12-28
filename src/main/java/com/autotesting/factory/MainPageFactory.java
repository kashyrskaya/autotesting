package com.autotesting.factory;
import com.autotesting.config.AppRoute;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import io.qameta.allure.Step;

public class MainPageFactory extends BaseFactoryPage<MainPageFactory> {

    @FindBy(css = "a[href='/admin']")
    private WebElement adminButton;

    @FindBy(css = "a[href='#booking']")
    private WebElement heroBookNowButton;

    public MainPageFactory(WebDriver driver) {
        super(driver, AppRoute.MAIN.fullUrl());
        PageFactory.initElements(driver, this);
    }   

    @Step("Click the Admin button")
    public LoginPageFactory clickAdminButton() {
        adminButton.click();
        return new LoginPageFactory(driver);
    }

    public boolean isMainPageDisplayed() {
        return waitForUrl(getUrl()) && isDisplayed(heroBookNowButton);
    }
}
