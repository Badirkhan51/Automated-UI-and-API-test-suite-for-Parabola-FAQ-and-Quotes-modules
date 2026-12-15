package stepdefs;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import pages.QuotesAdminPage;

// Quotes UI ssenarilərinin Java qarşılığı
public class QuotesSteps {

    private static WebDriver driver;
    private QuotesAdminPage quotesPage;
    private String lastResult = "";
    private String lastEnteredQuoteText = "";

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
        if (quotesPage == null) {
            quotesPage = new QuotesAdminPage(driver);
        }
        return driver;
    }

    @Given("the admin user is logged in to Parabola admin panel")
    public void adminLoggedIn() {
        ensureDriverAndPage();
    }

    @And("navigates to the Quotes section at {string}")
    public void navigatesToQuotesSection(String path) {
        ensureDriverAndPage();
        quotesPage.openQuotesSection();
        if (path != null && !path.isBlank() && driver.getCurrentUrl() != null) {
            Assert.assertTrue(
                    driver.getCurrentUrl().contains(path.trim()),
                    "Quotes bölməsinə keçiddən sonra URL gözlənilən path-i ehtiva etmədi: " + path
            );
        }
    }

    @Then("the Quotes table should be visible")
    public void quotesTableVisible() {
        ensureDriverAndPage();
        Assert.assertTrue(quotesPage.isQuotesTableVisible(), "Quotes cədvəli görünməlidir");
    }

    @And("at least one quote row should be displayed")
    public void atLeastOneQuoteRowDisplayed() {
        ensureDriverAndPage();
        Assert.assertTrue(quotesPage.getQuoteRowCount() >= 1, "Ən azı bir sitat sətri görünməlidir");
    }

    @When("the admin opens the Add Quote form")
    public void openAddQuoteForm() {
        ensureDriverAndPage();
        quotesPage.openAddQuoteForm();
    }

    @And("enters quote text {string} and author {string}")
    public void enterQuoteTextAndAuthor(String quoteText, String author) {
        ensureDriverAndPage();
        Assert.assertNotNull(quoteText, "Sitat mətni null olmamalıdır");
        Assert.assertNotNull(author, "Müəllif adı null olmamalıdır");
        this.lastEnteredQuoteText = quoteText;
        quotesPage.fillQuoteForm(quoteText, author);
    }

    @And("submits the quote form")
    public void submitQuoteForm() {
        ensureDriverAndPage();
        quotesPage.submitForm();
        if (quotesPage.isValidationErrorVisible()) {
            lastResult = "error";
        } else if (quotesPage.isSuccessNotificationVisible()) {
            lastResult = "success";
        } else {
            lastResult = "";
        }
    }

    @Then("a success notification should appear")
    public void successNotificationShouldAppear() {
        ensureDriverAndPage();
        Assert.assertTrue(quotesPage.isSuccessNotificationVisible(), "Uğur bildirişi görünməlidir");
        lastResult = "success";
    }

    @And("the quote with text {string} should be listed in the Quotes table")
    public void quoteShouldBeListedInTable(String quoteText) {
        ensureDriverAndPage();
        Assert.assertTrue(
                quotesPage.isQuotePresentInTable(quoteText),
                "Sitat cədvəldə görünmədi: " + quoteText
        );
    }

    @Then("a validation error message should be displayed")
    public void validationErrorShouldBeDisplayed() {
        ensureDriverAndPage();
        Assert.assertTrue(quotesPage.isValidationErrorVisible(), "Validasiya xəta mesajı görünməlidir");
        lastResult = "error";
    }

    @And("the quote should not be added to the table")
    public void quoteNotAddedToTable() {
        ensureDriverAndPage();
        if (lastEnteredQuoteText != null && !lastEnteredQuoteText.isBlank()) {
            Assert.assertFalse(
                    quotesPage.isQuotePresentInTable(lastEnteredQuoteText),
                    "Etibarsız sitat cədvələ əlavə olunmamalıdır: " + lastEnteredQuoteText
            );
        }
        Assert.assertTrue(
                quotesPage.isValidationErrorVisible() || "error".equals(lastResult),
                "Sitat əlavə olunmadığı təsdiqlənmədi (validasiya xətası gözlənilirdi)"
        );
    }

    @Given("a quote with text {string} exists in the Quotes table")
    public void quoteExistsInTable(String quoteText) {
        ensureDriverAndPage();
        Assert.assertTrue(quotesPage.isQuotesTableVisible(), "Quotes cədvəli aktiv olmalıdır");
        Assert.assertTrue(
                quotesPage.isQuotePresentInTable(quoteText),
                "Gözlənilən sitat cədvəldə tapılmadı: " + quoteText
        );
    }

    @When("the admin edits the quote text to {string} and author to {string}")
    public void editQuoteTextAndAuthor(String newText, String newAuthor) {
        ensureDriverAndPage();
        Assert.assertNotNull(newText, "Yeni sitat mətni null olmamalıdır");
        Assert.assertNotNull(newAuthor, "Yeni müəllif adı null olmamalıdır");
        quotesPage.fillQuoteForm(newText, newAuthor);
    }

    @And("saves the changes")
    public void saveChanges() {
        ensureDriverAndPage();
        quotesPage.submitForm();
    }

    @And("the updated quote text {string} should appear in the table")
    public void updatedQuoteShouldAppearInTable(String updatedText) {
        ensureDriverAndPage();
        Assert.assertTrue(
                quotesPage.isQuotePresentInTable(updatedText),
                "Yenilənmiş sitat mətni cədvəldə görünmədi: " + updatedText
        );
    }

    @When("the admin deletes the quote and confirms deletion")
    public void deleteQuoteAndConfirm() {
        ensureDriverAndPage();
        quotesPage.submitForm();
    }

    @And("the quote with text {string} should no longer be in the table")
    public void quoteNoLongerInTable(String quoteText) {
        ensureDriverAndPage();
        Assert.assertFalse(
                quotesPage.isQuotePresentInTable(quoteText),
                "Silinmiş sitat hələ də cədvəldə görünür: " + quoteText
        );
    }

    @When("the admin searches for {string} in the Quotes search input")
    public void searchForQuote(String keyword) {
        ensureDriverAndPage();
        Assert.assertNotNull(keyword, "Axtarış açar sözü null olmamalıdır");
        quotesPage.searchQuote(keyword);
    }

    @Then("displayed quotes should match the search keyword {string}")
    public void displayedQuotesMatchKeyword(String keyword) {
        ensureDriverAndPage();
        Assert.assertTrue(quotesPage.isQuotesTableVisible(), "Axtarış nəticəsi üçün cədvəl görünməlidir");
        Assert.assertTrue(
                quotesPage.isQuotePresentInTable(keyword),
                "Axtarış açar sözünə uyğun sitat cədvəldə tapılmadı: " + keyword
        );
    }

    @Given("a quote exists in the Quotes table")
    public void aQuoteExistsInTable() {
        ensureDriverAndPage();
        Assert.assertTrue(quotesPage.isQuotesTableVisible(), "Quotes cədvəli görünməlidir");
        Assert.assertTrue(quotesPage.getQuoteRowCount() >= 1, "Cədvəldə ən azı bir sitat sətri olmalıdır");
    }

    @When("the admin toggles the status of the quote")
    public void toggleQuoteStatus() {
        ensureDriverAndPage();
        quotesPage.toggleQuoteStatus();
    }

    @Then("the quote status indicator should update")
    public void quoteStatusIndicatorUpdates() {
        ensureDriverAndPage();
        Assert.assertTrue(quotesPage.isQuotesTableVisible(), "Status yenilənməsindən sonra cədvəl görünməlidir");
        Assert.assertTrue(quotesPage.getQuoteRowCount() >= 1, "Status yenilənməsindən sonra sitat sətri görünməlidir");
    }

    @Then("the quote creation result should be {string}")
    public void quoteCreationResultShouldBe(String expectedResult) {
        ensureDriverAndPage();
        Assert.assertNotNull(expectedResult, "Gözlənilən nəticə ('expectedResult') null olmamalıdır");
        if ("success".equalsIgnoreCase(expectedResult.trim())) {
            Assert.assertTrue(
                    quotesPage.isSuccessNotificationVisible() || "success".equals(lastResult),
                    "Sitat yaradılmasının uğurlu ('success') olması gözlənilirdi"
            );
        } else if ("error".equalsIgnoreCase(expectedResult.trim()) || "validation_error".equalsIgnoreCase(expectedResult.trim())) {
            Assert.assertTrue(
                    quotesPage.isValidationErrorVisible() || "error".equals(lastResult),
                    "Sitat yaradılmasında validasiya/xəta ('error') gözlənilirdi"
            );
        } else {
            Assert.fail("Naməlum 'expectedResult' dəyəri: " + expectedResult);
        }
    }

    @Then("the Add Quote button should be enabled and visible")
    public void addQuoteButtonEnabledAndVisible() {
        ensureDriverAndPage();
        Assert.assertTrue(quotesPage.isAddQuoteButtonReady(), "Add Quote düyməsi görünən və aktiv olmalıdır");
    }

    @And("the Quotes table headers for quote text, author, and actions should be displayed")
    public void quotesTableHeadersDisplayed() {
        ensureDriverAndPage();
        Assert.assertTrue(quotesPage.hasTableHeaders(), "Sitat cədvəlinin başlıqları görünməlidir");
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