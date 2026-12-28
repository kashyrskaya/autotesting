package com.autotesting.bdd.steps;

import com.autotesting.bdd.hooks.Hooks;
import com.autotesting.factory.MainPageFactory;
import com.autotesting.factory.ReservationPageFactory;
import com.autotesting.model.RoomCardDetails;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

public class ShadyMeadowsUserFlowSteps {

    private static final Logger logger = LoggerFactory.getLogger(ShadyMeadowsUserFlowSteps.class);

    private static final Map<String, Consumer<RoomCardDetails>> ROOM_CARD_CHECKS = Map.of(
            "Image", card -> assertThat(card.imageVisible()).isTrue(),
            "Title", card -> assertThat(card.title()).isNotBlank(),
            "Description", card -> assertThat(card.description()).isNotBlank(),
            "Price", card -> assertThat(card.priceText()).matches("^£\\d+(?:\\.\\d+)?\\s+per night$"),
            "Book button", card -> {
                assertThat(card.bookButtonDisplayed()).isTrue();
                assertThat(card.bookButtonEnabled()).isTrue();
                assertThat(card.bookButtonText()).isEqualTo("Book now");
            }
    );

    private WebDriver driver;
    private MainPageFactory mainPage;
    private ReservationPageFactory reservationPage;
    private String initialWindowHandle;
    private int initialWindowCount;

    public ShadyMeadowsUserFlowSteps() {
        this.driver = Hooks.getDriver();
        this.mainPage = new MainPageFactory(driver);
        this.reservationPage = new ReservationPageFactory(driver);
    }

    @Given("the user is on the Shady Meadows B&B main page")
    public void userNavigatesToMainPage() {
        logger.info("Step: Navigating to the hotel main page...");
        mainPage.navigateTo();
        assertThat(mainPage.getCurrentUrl()).contains("automationintesting.online");
        assertThat(mainPage.isHeroBookNowButtonDisplayed()).isTrue();
    }

    @When("the user clicks the 'Book Now' button")
    public void proceedToBookNowSection() {
        logger.info("Step: Verifying Our Rooms section is displayed...");
        mainPage.clickHeroBookNowButton();
    }

    @Then("the page state changes to show the booking section")
    public void verifyBookingSectionDisplayed() {
        logger.info("Step: Verifying booking section is displayed...");
        assertThat(mainPage.isCheckAvailabilityButtonDisplayed()).isTrue();
    }

    @When("the user clicks the 'Check Availability' button")
    public void clickCheckAvailability() {
        logger.info("Step: Clicking Check Availability button...");
        mainPage.clickCheckAvailabilityButton();
    }

    @Then("the 'Our Rooms' section displays at least {int} available room card")
    public void verifyAvailableRoomCards(int expectedCount) {
        logger.info("Step: Verifying available room cards...");
        List<WebElement> roomCards = mainPage.getRoomCards();
        assertThat(roomCards).hasSizeGreaterThanOrEqualTo(expectedCount);
    }

    @And("each displayed room card contains:")
    public void verifyRoomCardElements(DataTable dataTable) {
        logger.info("Step: Verifying elements of each room card...");
        List<String> expectedElements = dataTable.asMaps(String.class, String.class)
                .stream()
                .map(row -> row.get("Element"))
                .toList();

        List<RoomCardDetails> roomCards = mainPage.getRoomCardsDetails();
        assertThat(roomCards).isNotEmpty();

        for (RoomCardDetails card : roomCards) {
            assertThat(card.cardDisplayed()).isTrue();
            for (String element : expectedElements) {
                Consumer<RoomCardDetails> check = ROOM_CARD_CHECKS.get(element);
                if (check == null) {
                    throw new IllegalArgumentException("Unexpected room card element: " + element);
                }
                check.accept(card);
            }
        }
    }

    @When("the user scrolls down to the 'Our Location' section")
    public void scrollDownUntilNotVisible() {
        logger.info("Step: Scrolling down to Our Location section...");
        mainPage.scrollToElement(mainPage.getOurLocationHeader());
    }

    @Then("the 'Our Rooms' section is no longer visible in the viewport")
    public void verifyOurRoomsOutOfView() {
        logger.info("Step: Checking Our Rooms section is outside the viewport...");
        assertThat(mainPage.isElementInViewport(mainPage.getOurRoomsHeader())).isFalse();
    }

    @When("the user scrolls back up")
    public void scrollBackUp() {
        logger.info("Step: Scrolling back up to Our Rooms section...");
        mainPage.scrollToElement(mainPage.getOurRoomsHeader());
    }

    @Then("the 'Our Rooms' section is visible in the viewport again")
    public void verifyOurRoomsInView() {
        logger.info("Step: Checking Our Rooms section is back in the viewport...");
        assertThat(mainPage.isElementInViewport(mainPage.getOurRoomsHeader())).isTrue();
    }

    @When("the user clicks 'Book now' on a randomly selected room card")
    public void randomlySelectRoomAndBook() {
        logger.info("Step: Randomly selecting a room and clicking Book Now...");
        initialWindowHandle = driver.getWindowHandle();
        initialWindowCount = driver.getWindowHandles().size();
        reservationPage = mainPage.clickRandomRoomBookNowButton();
    }

    @Then("the browser remains in the same window\\/tab")
    public void verifySameWindowTab() {
        logger.info("Step: Verifying browser remains in the same window/tab...");
        assertThat(driver.getWindowHandles()).hasSize(initialWindowCount);
        assertThat(driver.getWindowHandle()).isEqualTo(initialWindowHandle);
        assertThat(driver.getCurrentUrl()).contains("automationintesting.online");
    }

    @And("the user is redirected to the reservation page with a room description and a reserve now button")
    public void verifyRedirectToReservation() {
        logger.info("Step: Verifying redirection to /reservation/...");
        assertThat(reservationPage.isUrlValid()).isTrue();
        assertThat(reservationPage.isRoomDescriptionDisplayed()).isTrue();
        assertThat(reservationPage.isReserveNowButtonDisplayed()).isTrue();
    }

    @When("the user navigates back using the browser Back button")
    public void navigateBackViaBrowser() {
        logger.info("Step: Navigating back using browser navigation...");
        driver.navigate().back();
    }

    @Then("the user returns to booking section of the main page")
    public void verifyMainPageAndOurRooms() {
        logger.info("Step: Verifying main page and Our Rooms section are rendered properly...");
        assertThat(mainPage.waitForUrlContains("#booking")).isTrue();
        assertThat(mainPage.getCurrentUrl())
                .contains("automationintesting.online")
                .contains("#booking");
        assertThat(mainPage.isOurRoomsHeaderDisplayed()).isTrue();
    }

    @And("the 'Our Rooms' section remains available and visible")
    public void verifyOurRoomsRemainsVisible() {
        logger.info("Step: Verifying Our Rooms section remains visible...");
        assertThat(mainPage.isOurRoomsHeaderDisplayed()).isTrue();
    }

    @When("the user clicks the 'Shady Meadows B&B' logo in the header")
    public void clickMainLogo() {
        logger.info("Step: Clicking on main hotel logo...");
        mainPage.clickNavbarBrand();
    }

    @Then("the page state returns to the main page with its expected elements visible")
    public void verifyMainPageDisplayed() {
        logger.info("Step: Verifying user remains on main page...");
        assertThat(mainPage.waitForMainPageUrl()).isTrue();
        assertThat(mainPage.getCurrentUrl()).isEqualTo(mainPage.getUrl());
        assertThat(mainPage.isHeroBookNowButtonDisplayed()).isTrue();
        assertThat(mainPage.isCheckAvailabilityButtonDisplayed()).isTrue();
        assertThat(mainPage.isOurRoomsHeaderDisplayed()).isTrue();
    }

    @When("the user clicks 'Contact' in the top navigation menu")
    public void clickContactTopNav() {
        logger.info("Step: Clicking Contact link in top navigation...");
        mainPage.clickContactNavLink();
    }

    @Then("the Contact form \\('Send Us a Message'\\) is visible")
    public void verifyContactSectionDisplayed() {
        logger.info("Step: Verifying Contact section is displayed...");
        assertThat(mainPage.isContactSectionDisplayed()).isTrue();
    }

    @When("the user clicks 'Submit' with all Contact form fields empty")
    public void submitEmptyContactForm() {
        logger.info("Step: Submitting empty contact form...");
        mainPage.clickContactSubmitButton();
    }

    @And("the user scrolls down to the validation error alert")
    public void scrollToValidationAlert() {
        logger.info("Step: Scrolling to validation error alert...");
        mainPage.scrollToElement(mainPage.getContactValidationAlert());
    }

    @Then("the last displayed validation message is non-empty and belongs to the expected validation message set:")
    public void verifyLastValidationMessageText(DataTable dataTable) {
        logger.info("Step: Checking text of the last validation message...");
        Set<String> expectedMessages = dataTable.asMaps(String.class, String.class)
                .stream()
                .map(row -> row.get("Message").trim())
                .collect(Collectors.toSet());

        String lastMessage = mainPage.getLastContactFormValidationMessageText();
        assertThat(lastMessage).isNotNull().isNotBlank();
        assertThat(expectedMessages).contains(lastMessage);
    }

    @And("{int} validation messages are displayed")
    public void verifyValidationMessagesCount(int expectedCount) {
        logger.info("Step: Checking number of validation messages...");
        List<WebElement> errors = mainPage.getContactFormValidationErrors();
        assertThat(errors)
                .as("Known issue: live contact form returns 8 validation messages while scenario expects %d", expectedCount)
                .hasSize(expectedCount);
    }
}
