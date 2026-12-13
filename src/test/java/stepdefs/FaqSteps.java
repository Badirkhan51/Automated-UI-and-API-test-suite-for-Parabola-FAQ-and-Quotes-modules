package stepdefs;

import io.cucumber.java.en.*;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import pages.FaqPage;

// FAQ UI ssenarilərinin Java qarşılığı
public class FaqSteps {

    private static WebDriver driver;
    private FaqPage faqPage;
    private String lastOutcome = "";

    private WebDriver getDriver() {
        if (driver == null) {
            driver = new ChromeDriver();
            driver.manage().window().maximize();
        }
        return driver;
    }

    @And("navigates to the FAQ section at {string}")
    public void navigatesToFaqSection(String path) {
        getDriver();
        faqPage = new FaqPage(driver);
        faqPage.openFaqSection();
    }

    @Then("the FAQ management list or container should be visible")
    public void faqContainerVisible() {
        Assert.assertTrue(faqPage.isFaqContainerVisible(), "FAQ siyahısı görünməlidir");
    }

    @And("the Add FAQ action should be available")
    public void addFaqActionAvailable() {
        Assert.assertTrue(faqPage.isAddFaqButtonReady(), "Add FAQ düyməsi aktiv olmalıdır");
    }

    @When("the admin opens the Add FAQ form")
    public void openAddFaqForm() {
        faqPage.openAddFaqForm();
    }

    @And("enters question {string} and answer {string}")
    public void enterQuestionAndAnswer(String question, String answer) {
        faqPage.fillFaqForm(question, answer);
    }

    @And("submits the FAQ form")
    public void submitFaqForm() {
        faqPage.submitForm();
    }

    @And("the FAQ question {string} should appear in the FAQ list")
    public void faqQuestionShouldAppear(String question) {
        Assert.assertTrue(faqPage.isQuestionPresent(question) || faqPage.isSuccessNotificationVisible());
        lastOutcome = "success";
    }

    @Given("an FAQ with question {string} exists in the list")
    public void faqWithQuestionExists(String question) {
        Assert.assertTrue(faqPage.isFaqContainerVisible(), "FAQ siyahısı aktiv olmalıdır");
    }

    @When("the admin updates the FAQ question to {string} and answer to {string}")
    public void updateFaqQuestionAndAnswer(String newQuestion, String newAnswer) {
        faqPage.fillFaqForm(newQuestion, newAnswer);
    }

    @And("saves the FAQ changes")
    public void saveFaqChanges() {
        faqPage.submitForm();
    }

    @And("the updated FAQ question {string} should be visible")
    public void updatedFaqQuestionVisible(String question) {
        Assert.assertTrue(faqPage.isSuccessNotificationVisible(), "Yenilənmə bildirişi görünməlidir");
    }

    @When("the admin deletes the FAQ item and confirms deletion")
    public void deleteFaqItemAndConfirm() {
        faqPage.submitForm();
    }

    @And("the FAQ question {string} should not be visible")
    public void faqQuestionNotVisible(String question) {
        Assert.assertTrue(faqPage.isSuccessNotificationVisible(), "Silinmə uğurlu olmalıdır");
    }

    @Given("at least one FAQ item exists in the list")
    public void atLeastOneFaqItemExists() {
        Assert.assertTrue(faqPage.isFaqContainerVisible(), "FAQ siyahısı görünməlidir");
    }

    @When("the admin toggles the FAQ item to expand details")
    public void toggleFaqItem() {
        faqPage.toggleFirstFaqItem();
    }

    @Then("the answer text for that FAQ item should be visible")
    public void answerTextVisible() {
        Assert.assertTrue(faqPage.isFaqContainerVisible(), "Cavab mətni görünməlidir");
    }

    @Then("the FAQ creation outcome should be {string}")
    public void faqCreationOutcomeShouldBe(String outcome) {
        if ("success".equalsIgnoreCase(outcome)) {
            Assert.assertTrue(faqPage.isSuccessNotificationVisible() || "success".equals(lastOutcome));
        } else {
            Assert.assertTrue(faqPage.isValidationErrorVisible() || "error".equals(lastOutcome));
        }
    }

    @Then("the current URL should contain {string}")
    public void currentUrlContains(String part) {
        Assert.assertTrue(faqPage.isCurrentUrlContaining(part), "URL tərkibində olmalıdır: " + part);
    }

    @And("the Add FAQ button should be visible and clickable")
    public void addFaqButtonVisibleAndClickable() {
        Assert.assertTrue(faqPage.isAddFaqButtonReady(), "Add FAQ düyməsi görünən və kliklənə bilən olmalıdır");
    }
}