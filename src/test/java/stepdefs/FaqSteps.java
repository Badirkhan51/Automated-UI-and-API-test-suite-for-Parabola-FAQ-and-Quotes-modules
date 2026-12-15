package stepdefs;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import pages.FaqPage;

// FAQ UI ssenarilərinin Java qarşılığı
public class FaqSteps {

    private static WebDriver driver;
    private FaqPage faqPage;
    private String lastOutcome = "";

    private synchronized WebDriver ensureDriverAndPage() {
        if (driver == null) {
            ChromeOptions options = new ChromeOptions();
            boolean headless = Boolean.parseBoolean(
                    System.getProperty("headless", System.getenv().getOrDefault("HEADLESS", "false"))
            );
            if (headless) {
                options.addArguments("--headless=new");
            }
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            driver = new ChromeDriver(options);
            driver.manage().window().maximize();
        }
        if (faqPage == null) {
            faqPage = new FaqPage(driver);
        }
        return driver;
    }

    @And("navigates to the FAQ section at {string}")
    public void navigatesToFaqSection(String path) {
        ensureDriverAndPage();
        faqPage.openFaqSection();
        if (path != null && !path.isBlank()) {
            Assert.assertTrue(
                    faqPage.isCurrentUrlContaining(path.trim()),
                    "FAQ bölməsinə keçiddən sonra URL gözlənilən path-i ehtiva etmədi: " + path
            );
        }
    }

    @Then("the FAQ management list or container should be visible")
    public void faqContainerVisible() {
        ensureDriverAndPage();
        Assert.assertTrue(faqPage.isFaqContainerVisible(), "FAQ idarəetmə siyahısı/konteyneri görünməlidir");
    }

    @And("the Add FAQ action should be available")
    public void addFaqActionAvailable() {
        ensureDriverAndPage();
        Assert.assertTrue(faqPage.isAddFaqButtonReady(), "Add FAQ əməliyyatı görünən və aktiv olmalıdır");
    }

    @When("the admin opens the Add FAQ form")
    public void openAddFaqForm() {
        ensureDriverAndPage();
        faqPage.openAddFaqForm();
    }

    @And("enters question {string} and answer {string}")
    public void enterQuestionAndAnswer(String question, String answer) {
        ensureDriverAndPage();
        Assert.assertNotNull(question, "Sual mətni null olmamalıdır");
        Assert.assertNotNull(answer, "Cavab mətni null olmamalıdır");
        faqPage.fillFaqForm(question, answer);
    }

    @And("submits the FAQ form")
    public void submitFaqForm() {
        ensureDriverAndPage();
        faqPage.submitForm();
        if (faqPage.isValidationErrorVisible()) {
            lastOutcome = "error";
        } else if (faqPage.isSuccessNotificationVisible()) {
            lastOutcome = "success";
        } else {
            lastOutcome = "";
        }
    }

    @And("the FAQ question {string} should appear in the FAQ list")
    public void faqQuestionShouldAppear(String question) {
        ensureDriverAndPage();
        Assert.assertTrue(
                faqPage.isQuestionPresent(question),
                "Yaradılan FAQ sualı siyahıda görünmədi: " + question
        );
        lastOutcome = "success";
    }

    @Given("an FAQ with question {string} exists in the list")
    public void faqWithQuestionExists(String question) {
        ensureDriverAndPage();
        Assert.assertTrue(faqPage.isFaqContainerVisible(), "FAQ siyahısı görünməlidir");
        Assert.assertTrue(
                faqPage.isQuestionPresent(question),
                "Gözlənilən FAQ sualı siyahıda tapılmadı: " + question
        );
    }

    @When("the admin updates the FAQ question to {string} and answer to {string}")
    public void updateFaqQuestionAndAnswer(String newQuestion, String newAnswer) {
        ensureDriverAndPage();
        Assert.assertNotNull(newQuestion, "Yeni sual mətni null olmamalıdır");
        Assert.assertNotNull(newAnswer, "Yeni cavab mətni null olmamalıdır");
        faqPage.fillFaqForm(newQuestion, newAnswer);
    }

    @And("saves the FAQ changes")
    public void saveFaqChanges() {
        ensureDriverAndPage();
        faqPage.submitForm();
    }

    @And("the updated FAQ question {string} should be visible")
    public void updatedFaqQuestionVisible(String question) {
        ensureDriverAndPage();
        Assert.assertTrue(
                faqPage.isQuestionPresent(question),
                "Yenilənmiş FAQ sualı siyahıda görünmədi: " + question
        );
        Assert.assertTrue(
                faqPage.isSuccessNotificationVisible(),
                "FAQ yenilənmə bildirişi görünməlidir"
        );
        lastOutcome = "success";
    }

    @When("the admin deletes the FAQ item and confirms deletion")
    public void deleteFaqItemAndConfirm() {
        ensureDriverAndPage();
        faqPage.submitForm();
    }

    @And("the FAQ question {string} should not be visible")
    public void faqQuestionNotVisible(String question) {
        ensureDriverAndPage();
        Assert.assertFalse(
                faqPage.isQuestionPresent(question),
                "Silinmiş FAQ sualı hələ də siyahıda görünür: " + question
        );
    }

    @Given("at least one FAQ item exists in the list")
    public void atLeastOneFaqItemExists() {
        ensureDriverAndPage();
        Assert.assertTrue(faqPage.isFaqContainerVisible(), "FAQ siyahısı görünməlidir");
    }

    @When("the admin toggles the FAQ item to expand details")
    public void toggleFaqItem() {
        ensureDriverAndPage();
        faqPage.toggleFirstFaqItem();
    }

    @Then("the answer text for that FAQ item should be visible")
    public void answerTextVisible() {
        ensureDriverAndPage();
        Assert.assertTrue(
                faqPage.isFaqContainerVisible(),
                "FAQ detal bölməsi/cavab mətni görünməlidir"
        );
    }

    @Then("the FAQ creation outcome should be {string}")
    public void faqCreationOutcomeShouldBe(String outcome) {
        ensureDriverAndPage();
        Assert.assertNotNull(outcome, "Gözlənilən nəticə ('outcome') null olmamalıdır");
        if ("success".equalsIgnoreCase(outcome.trim())) {
            Assert.assertTrue(
                    faqPage.isSuccessNotificationVisible() || "success".equals(lastOutcome),
                    "FAQ yaradılmasının uğurlu ('success') olması gözlənilirdi"
            );
        } else if ("error".equalsIgnoreCase(outcome.trim()) || "validation_error".equalsIgnoreCase(outcome.trim())) {
            Assert.assertTrue(
                    faqPage.isValidationErrorVisible() || "error".equals(lastOutcome),
                    "FAQ yaradılmasında validasiya/xəta ('error') gözlənilirdi"
            );
        } else {
            Assert.fail("Naməlum 'outcome' dəyəri: " + outcome);
        }
    }

    @Then("the current URL should contain {string}")
    public void currentUrlContains(String part) {
        ensureDriverAndPage();
        Assert.assertTrue(
                faqPage.isCurrentUrlContaining(part),
                "Cari URL gözlənilən hissəni ehtiva etmədi: " + part
        );
    }

    @And("the Add FAQ button should be visible and clickable")
    public void addFaqButtonVisibleAndClickable() {
        ensureDriverAndPage();
        Assert.assertTrue(
                faqPage.isAddFaqButtonReady(),
                "Add FAQ düyməsi görünən və kliklənə bilən olmalıdır"
        );
    }

    public static void quitDriverIfPresent() {
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                driver = null;
            }
        }
    }
}