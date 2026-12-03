package com.autotesting.factory;

import com.autotesting.config.AppRoute;

import java.util.List;
import java.util.Random;

import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.qameta.allure.Step;

public class MainPageFactory extends BaseFactoryPage<MainPageFactory> {

    @FindBy(css = "a[href='#booking']")
    private WebElement heroBookNowButton;

    @FindBy(xpath = "//h2[contains(text(), 'Our Rooms')]")
    private WebElement ourRoomsHeader;

    @FindBy(css = "a[href*='/reservation/']")
    private List<WebElement> roomBookNowButtons;

    // Nav bar elements
    @FindBy(css = "a.navbar-brand")
    private WebElement navbarBrandLogo;

    @FindBy(css = "a[href='/admin']")
    private WebElement adminButton;

    @FindBy(xpath = "//nav//a[contains(@href, 'contact') or contains(text(), 'Contact')]")
    private WebElement contactNavLink;

    // Contact form
    @FindBy(id = "contact")
    private WebElement contactSection;

    @FindBy(id = "name")
    private WebElement contactNameInput;

    @FindBy(id = "email")
    private WebElement contactEmailInput;

    @FindBy(id = "phone")
    private WebElement contactPhoneInput;

    @FindBy(id = "subject")
    private WebElement contactSubjectInput;

    @FindBy(id = "description")
    private WebElement contactMessageInput;

    @FindBy(id = "submitContact")
    private WebElement contactSubmitButton;

    @FindBy(css = ".alert.alert-danger p")
    private List<WebElement> contactValidationMessages;

    public MainPageFactory(WebDriver driver) {
        super(driver, AppRoute.MAIN.fullUrl());
        PageFactory.initElements(driver, this);
    }

    @Step("Click the Admin button")
    public LoginPageFactory clickAdminButton() {
        click(adminButton);
        return new LoginPageFactory(driver);
    }

    public boolean isMainPageDisplayed() {
        return waitForUrl(getUrl()) && isDisplayed(heroBookNowButton);
    }

    @Step("Click Navbar Brand Logo")
    public MainPageFactory clickNavbarBrand() {
        click(navbarBrandLogo);
        return this;
    }

    @Step("Click Contact Nav Link")
    public MainPageFactory clickContactNavLink() {
        click(contactNavLink);
        return this;
    }

    @Step("Click Contact Submit Button")
    public MainPageFactory clickContactSubmitButton() {
        click(contactSubmitButton);
        return this;
    }

    public String getCurrentUrl() {
        waitForUrlContains("automationintesting.online");
        return driver.getCurrentUrl();
    }

    public MainPageFactory clickHeroBookNowButton() {
        click(heroBookNowButton);
        return this;
    }

    public boolean isOurRoomsHeaderDisplayed() {
        return isDisplayed(ourRoomsHeader);
    }

    public boolean isContactSectionDisplayed() {
        return isDisplayed(contactSection);
    }

    public boolean isHeroBookNowButtonDisplayed() {
        return isDisplayed(heroBookNowButton);
    }

    public WebElement getOurRoomsHeader() {
        return ourRoomsHeader;
    }

    public List<WebElement> getValidationErrors() {
        try {
            wait.until(driver -> !contactValidationMessages.isEmpty());
        } catch (TimeoutException e) {
            // In case no validation messages appeared within timeout
        }
        return contactValidationMessages;
    }

    public String getLastValidationMessageText() {
        List<WebElement> errors = getValidationErrors();
        if (errors.isEmpty()) {
            return null;
        }
        return errors.get(errors.size() - 1).getText().trim();
    }

    @Step("Click a random 'Book Now' button for available rooms")
    public ReservationPageFactory clickRandomRoomBookNowButton() {
        wait.until(ExpectedConditions.visibilityOfAllElements(roomBookNowButtons));
        if (roomBookNowButtons.isEmpty()) {
            throw new IllegalStateException("No rooms available to book!");
        }
        int randomIndex = new Random().nextInt(roomBookNowButtons.size());
        WebElement selectedButton = roomBookNowButtons.get(randomIndex);

        click(selectedButton);
        return new ReservationPageFactory(driver);
    }

    @Step("Fill in the contact form with name: {name}, email: {email}, phone: {phone}, subject: {subject}, message: {message}")
    public MainPageFactory fillContactForm(String name, String email, String phone, String subject, String message) {
        scrollIntoView(contactNameInput);
        if (name != null) {
            contactNameInput.clear();
            contactNameInput.sendKeys(name);
        }
        if (email != null) {
            contactEmailInput.clear();
            contactEmailInput.sendKeys(email);
        }
        if (phone != null) {
            contactPhoneInput.clear();
            contactPhoneInput.sendKeys(phone);
        }
        if (subject != null) {
            contactSubjectInput.clear();
            contactSubjectInput.sendKeys(subject);
        }
        if (message != null) {
            contactMessageInput.clear();
            contactMessageInput.sendKeys(message);
        }
        return this;
    }
}
