package com.autotesting.bdd.steps;

import com.autotesting.bdd.hooks.Hooks;
import com.autotesting.factory.MainPageFactory;
import com.autotesting.factory.ReservationPageFactory;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class IndividualTaskSteps {

    private static final Logger logger = LoggerFactory.getLogger(IndividualTaskSteps.class);

    private WebDriver driver;
    private MainPageFactory mainPage;
    private ReservationPageFactory reservationPage;

    public IndividualTaskSteps() {
        this.driver = Hooks.getDriver();
        this.mainPage = new MainPageFactory(driver);
        this.reservationPage = new ReservationPageFactory(driver);
    }

    @Given("the user navigates to the hotel main page")
    public void userNavigatesToMainPage() {
        logger.info("Step: Navigating to the hotel main page...");
        mainPage.navigateTo();
        assertThat(mainPage.getCurrentUrl()).contains("automationintesting.online");
        assertThat(mainPage.isHeroBookNowButtonDisplayed()).isTrue();
    }

    @And("the user proceeds to the Our Rooms section and verifies it is displayed")
    public void proceedToBookNowSection() {
        logger.info("Step: Verifying Our Rooms section is displayed...");
        mainPage.clickHeroBookNowButton();
        assertThat(mainPage.isOurRoomsHeaderDisplayed()).isTrue();
    }

    @When("the user scrolls down until the Our Rooms section is not in view")
    public void scrollDownUntilNotVisible() {
        logger.info("Step: Scrolling down...");
        mainPage.scrollDown();
    }

    @And("verifies the Our Rooms section is out of view")
    public void verifyOurRoomsOutOfView() {
        logger.info("Step: Checking Our Rooms section is outside the viewport...");
        assertThat(mainPage.isElementInViewport(mainPage.getOurRoomsHeader())).isFalse();
    }

    @And("scrolls back up to the Our Rooms section")
    public void scrollBackUp() {
        logger.info("Step: Scrolling back up to Our Rooms section...");
        mainPage.scrollToTop();
        assertThat(mainPage.isOurRoomsHeaderDisplayed()).isTrue();
    }

    @And("randomly selects a room and clicks its Book Now button")
    public void randomlySelectRoomAndBook() {
        logger.info("Step: Randomly selecting a room and clicking Book Now...");
        reservationPage = mainPage.clickRandomRoomBookNowButton();
    }

    @Then("the user should be redirected to the reservation page with a room description and a reserve now button")
    public void verifyRedirectToReservation() {
        logger.info("Step: Verifying redirection to /reservation/...");
        assertThat(reservationPage.isUrlValid()).isTrue();
        assertThat(reservationPage.isRoomDescriptionDisplayed()).isTrue();
        assertThat(reservationPage.isReserveNowButtonDisplayed()).isTrue();
    }

    @When("the user navigates back using the browser back button")
    public void navigateBackViaBrowser() {
        logger.info("Step: Navigating back using browser navigation...");
        driver.navigate().back();
    }

    @Then("the main page and Our Rooms section should be displayed as before")
    public void verifyMainPageAndOurRooms() {
        logger.info("Step: Verifying main page and Our Rooms section are rendered properly...");
        assertThat(mainPage.getCurrentUrl()).contains("automationintesting.online");
        assertThat(mainPage.isOurRoomsHeaderDisplayed()).isTrue();
    }

    @When("the user clicks the main hotel logo")
    public void clickMainLogo() {
        logger.info("Step: Clicking on main hotel logo...");
        mainPage.clickNavbarBrand();
    }

    @Then("the main page should still be displayed")
    public void verifyMainPageDisplayed() {
        logger.info("Step: Verifying user remains on main page...");
        assertThat(mainPage.getCurrentUrl()).contains("automationintesting.online");
    }

    @When("the user clicks Contact in the top navigation")
    public void clickContactTopNav() {
        logger.info("Step: Clicking Contact link in top navigation...");
        mainPage.clickContactNavLink();
    }

    @Then("the contact section should be displayed")
    public void verifyContactSectionDisplayed() {
        logger.info("Step: Verifying Contact section is displayed...");
        assertThat(mainPage.isContactSectionDisplayed()).isTrue();
    }

    @When("the user submits the empty contact form")
    public void submitEmptyContactForm() {
        logger.info("Step: Submitting empty contact form...");
        mainPage.clickContactSubmitButton();
    }

    @Then("{int} validation messages should be displayed")
    public void verifyValidationMessagesCount(int expectedCount) {
        logger.info("Step: Checking number of validation messages...");
        List<WebElement> errors = mainPage.getValidationErrors();
        assertThat(errors).hasSize(expectedCount);
    }

    @And("the text of the last validation message should be {string}")
    public void verifyLastValidationMessageText(String expectedText) {
        logger.info("Step: Checking text of the last message...");
        assertThat(mainPage.getLastValidationMessageText()).isEqualTo(expectedText);
    }

    // --- Steps for Scenario Outline ---

    @Given("the user is in the contact section")
    public void userInContactSection() {
        mainPage.navigateTo();
        mainPage.clickContactNavLink();
        assertThat(mainPage.isContactSectionDisplayed()).isTrue();
    }

    @When("the user fills the contact form with name {string}, email {string}, phone {string}, subject {string}, message {string}")
    public void fillContactForm(String name, String email, String phone, String subject, String message) {
        mainPage.fillContactForm(name, email, phone, subject, message);
    }

    @And("submits the contact form")
    public void submitForm() {
        mainPage.clickContactSubmitButton();
    }

    @Then("a validation error containing {string} should be displayed")
    public void verifyValidationErrorContaining(String expectedError) {
        List<WebElement> errors = mainPage.getValidationErrors();
        boolean found = errors.stream().anyMatch(e -> e.getText().contains(expectedError));
        assertThat(found)
                .as("Expected error message containing: " + expectedError)
                .isTrue();
    }

}
