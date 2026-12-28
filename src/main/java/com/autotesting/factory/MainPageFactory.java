package com.autotesting.factory;

import com.autotesting.config.AppRoute;
import com.autotesting.factory.components.RoomCardComponent;
import com.autotesting.model.RoomCardDetails;

import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;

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

    @FindBy(xpath = "//button[contains(text(), 'Check Availability')]")
    private WebElement checkAvailabilityButton;

    @FindBy(css = ".room-card")
    private List<WebElement> roomCards;

    @FindBy(css = "a[href*='/reservation/']")
    private List<WebElement> roomBookNowButtons;

    @FindBy(xpath = "//h2[contains(text(), 'Our Location')]")
    private WebElement ourLocationHeader;

    @FindBy (css = "div.alert.alert-danger")
    private WebElement contactValidationAlert;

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

    @FindBy(xpath = "//section[@id='contact']//button[contains(text(), 'Submit')]")
    private WebElement contactSubmitButton;

    @FindBy(css = "#contact .card-body")
    private WebElement contactCardBody;

    @FindBy(xpath = "//section[@id='contact']//h3[contains(text(), 'Thanks for getting in touch')]")
    private WebElement contactConfirmationHeading;

    @FindBy(css = ".alert.alert-danger p")
    private List<WebElement> contactValidationMessages;

    public MainPageFactory(WebDriver driver) {
        super(driver, AppRoute.MAIN.fullUrl());
        PageFactory.initElements(driver, this);
    }

    @Step("Navigate to URL: {url}")
    public MainPageFactory navigateTo(String url) {
        driver.get(url);
        return this;
    }

    @Step("Scroll to the Contact section")
    public MainPageFactory scrollToContactSection() {
        scrollToElement(contactSection);
        return this;
    }

    @Step("Click the 'Check Availability' button")
    public MainPageFactory clickCheckAvailabilityButton() {
        click(checkAvailabilityButton);
        return this;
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

    public boolean isCheckAvailabilityButtonDisplayed() {
        return isDisplayed(checkAvailabilityButton);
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

    public boolean isContactConfirmationDisplayed() {
        return isDisplayed(contactConfirmationHeading);
    }

    public String getContactConfirmationHeadingText() {
        return wait.until(ExpectedConditions.visibilityOf(contactConfirmationHeading)).getText().trim();
    }

    public String getContactConfirmationBodyText() {
        wait.until(ExpectedConditions.visibilityOf(contactConfirmationHeading));
        return contactCardBody.getText().trim();
    }

    public List<String> getValidationErrorMessages() {
        return getValidationErrors().stream()
                .map(error -> error.getText().trim())
                .toList();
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

    public List<WebElement> getRoomBookNowButtons() {
        return roomBookNowButtons;
    }

    public List<WebElement> getRoomCards() {
        wait.until(ExpectedConditions.visibilityOfAllElements(roomCards));
        return roomCards;
    }

    /**
     * Captures the displayed room cards as immutable data snapshots, retrying if a re-render occurs.
     */
    @Step("Read displayed room card details")
    public List<RoomCardDetails> getRoomCardsDetails() {
        AtomicReference<List<RoomCardDetails>> detailsRef = new AtomicReference<>(List.of());
        waitIgnoringStale(() -> detailsRef.set(
                getRoomCards().stream()
                        .map(card -> new RoomCardComponent(card).toDetails())
                        .toList()
        ));
        return detailsRef.get();
    }

    public WebElement getOurLocationHeader() {
        return ourLocationHeader;
    }

    public WebElement getContactValidationAlert() {
        return contactValidationAlert;
    }
}
