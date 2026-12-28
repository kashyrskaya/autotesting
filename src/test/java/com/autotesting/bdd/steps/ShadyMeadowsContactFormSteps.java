package com.autotesting.bdd.steps;

import com.autotesting.bdd.hooks.Hooks;
import com.autotesting.factory.MainPageFactory;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

public class ShadyMeadowsContactFormSteps {

    private static final Logger logger = LoggerFactory.getLogger(ShadyMeadowsContactFormSteps.class);
    private static final Pattern REPEAT_TOKEN_PATTERN = Pattern.compile("^<repeat_([a-zA-Z0-9])_(\\d+)>$");

    private final MainPageFactory mainPage;
    private String submittedName;
    private String submittedSubject;

    public ShadyMeadowsContactFormSteps() {
        WebDriver driver = Hooks.getDriver();
        this.mainPage = new MainPageFactory(driver);
    }

    @Given("the user is on the Contact form at {string}")
    public void userIsOnContactForm(String url) {
        logger.info("Step: Navigating to Contact form at {}", url);
        mainPage.navigateTo(url)
                .scrollToContactSection();
        assertThat(mainPage.isContactSectionDisplayed()).isTrue();
    }

    @When("the user enters the following values into the {string} form:")
    public void enterContactFormValues(String formTitle, DataTable dataTable) {
        logger.info("Step: Entering values into the '{}' form...", formTitle);
        Map<String, String> values = dataTable.asMap(String.class, String.class);

        submittedName = resolveValue(values.get("Name"));
        String email = resolveValue(values.get("Email"));
        String phone = resolveValue(values.get("Phone"));
        submittedSubject = resolveValue(values.get("Subject"));
        String message = resolveValue(values.get("Message"));

        mainPage.fillContactForm(submittedName, email, phone, submittedSubject, message);
    }

    @And("the user clicks the 'Submit' button")
    public void clickContactSubmitButton() {
        logger.info("Step: Clicking Submit button on Contact form...");
        mainPage.clickContactSubmitButton();
    }

    @Then("a confirmation message is displayed for the submitted inquiry")
    public void verifyConfirmationDisplayed() {
        logger.info("Step: Verifying Contact form confirmation message...");
        assertThat(mainPage.isContactConfirmationDisplayed()).isTrue();
        assertThat(mainPage.getContactConfirmationHeadingText())
                .contains("Thanks for getting in touch")
                .contains(submittedName);
        assertThat(mainPage.getContactConfirmationBodyText())
                .contains("We'll get back to you about")
                .contains(submittedSubject)
                .contains("as soon as possible.");
    }

    @Then("the validation error alert contains {string}")
    public void verifyValidationErrorContains(String expectedError) {
        logger.info("Step: Verifying validation error alert contains '{}'", expectedError);
        List<String> actualErrors = mainPage.getContactFormValidationErrorMessages();
        assertThat(actualErrors).isNotEmpty();
        assertThat(actualErrors)
                .anySatisfy(error -> assertThat(error).contains(expectedError));
    }

    private String resolveValue(String rawValue) {
        if (rawValue == null) {
            return "";
        }
        Matcher matcher = REPEAT_TOKEN_PATTERN.matcher(rawValue.trim());
        if (matcher.matches()) {
            String character = matcher.group(1);
            int count = Integer.parseInt(matcher.group(2));
            return character.repeat(count);
        }
        return rawValue;
    }
}
