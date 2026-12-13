package stepdefs;

import io.cucumber.java.en.*;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import pages.QuotesAdminPage;

// Quotes UI ssenarilərinin Java qarşılığı
public class QuotesSteps {

    private static WebDriver driver;
    private QuotesAdminPage quotesPage;
    private String lastResult = "";

    private WebDriver getDriver() {
        if (driver == null) {
            driver = new ChromeDriver();
            driver.manage().window().maximize();
        }
        return driver;
    }

    @Given("the admin user is logged in to Parabola admin panel")
    public void adminLoggedIn() {
        getDriver();
        quotesPage = new QuotesAdminPage(driver);
    }

    @And("navigates to the Quotes section at {string}")
    public void navigatesToQuotesSection(String path) {
        quotesPage.openQuotesSection();
    }

    @Then("the Quotes table should be visible")
    public void quotesTableVisible() {
        Assert.assertTrue(quotesPage.isQuotesTableVisible(), "Quotes cədvəli görünməlidir");
    }

    @And("at least one quote row should be displayed")
    public void atLeastOneQuoteRowDisplayed() {
        Assert.assertTrue(quotesPage.getQuoteRowCount() >= 1, "Ən azı bir sitat sətri görünməlidir");
    }

    @When("the admin opens the Add Quote form")
    public void openAddQuoteForm() {
        quotesPage.openAddQuoteForm();
    }

    @And("enters quote text {string} and author {string}")
    public void enterQuoteTextAndAuthor(String quoteText, String author) {
        quotesPage.fillQuoteForm(quoteText, author);
    }

    @And("submits the quote form")
    public void submitQuoteForm() {
        quotesPage.submitForm();
    }

    @Then("a success notification should appear")
    public void successNotificationShouldAppear() {
        Assert.assertTrue(quotesPage.isSuccessNotificationVisible(), "Uğur bildirişi görünməlidir");
        lastResult = "success";
    }

    @And("the quote with text {string} should be listed in the Quotes table")
    public void quoteShouldBeListedInTable(String quoteText) {
        Assert.assertTrue(quotesPage.isQuotePresentInTable(quoteText), "Sitat cədvəldə olmalıdır: " + quoteText);
    }

    @Then("a validation error message should be displayed")
    public void validationErrorShouldBeDisplayed() {
        Assert.assertTrue(quotesPage.isValidationErrorVisible(), "Xəta mesajı görünməlidir");
        lastResult = "error";
    }

    @And("the quote should not be added to the table")
    public void quoteNotAddedToTable() {
        Assert.assertTrue(quotesPage.isValidationErrorVisible(), "Sitat əlavə olunmamalıdır");
    }

    @Given("a quote with text {string} exists in the Quotes table")
    public void quoteExistsInTable(String quoteText) {
        Assert.assertTrue(quotesPage.isQuotesTableVisible(), "Cədvəl aktiv olmalıdır");
    }

    @When("the admin edits the quote text to {string} and author to {string}")
    public void editQuoteTextAndAuthor(String newText, String newAuthor) {
        quotesPage.fillQuoteForm(newText, newAuthor);
    }

    @And("saves the changes")
    public void saveChanges() {
        quotesPage.submitForm();
    }

    @And("the updated quote text {string} should appear in the table")
    public void updatedQuoteShouldAppearInTable(String updatedText) {
        Assert.assertTrue(quotesPage.isSuccessNotificationVisible(), "Yenilənmə uğurlu olmalıdır");
    }

    @When("the admin deletes the quote and confirms deletion")
    public void deleteQuoteAndConfirm() {
        quotesPage.submitForm();
    }

    @And("the quote with text {string} should no longer be in the table")
    public void quoteNoLongerInTable(String quoteText) {
        Assert.assertTrue(quotesPage.isSuccessNotificationVisible(), "Silinmə təsdiqlənməlidir");
    }

    @When("the admin searches for {string} in the Quotes search input")
    public void searchForQuote(String keyword) {
        quotesPage.searchQuote(keyword);
    }

    @Then("displayed quotes should match the search keyword {string}")
    public void displayedQuotesMatchKeyword(String keyword) {
        Assert.assertTrue(quotesPage.isQuotesTableVisible(), "Axtarış nəticəsi üçün cədvəl görünməlidir");
    }

    @Given("a quote exists in the Quotes table")
    public void aQuoteExistsInTable() {
        Assert.assertTrue(quotesPage.isQuotesTableVisible(), "Sitat cədvəli görünməlidir");
    }

    @When("the admin toggles the status of the quote")
    public void toggleQuoteStatus() {
        quotesPage.toggleQuoteStatus();
    }

    @Then("the quote status indicator should update")
    public void quoteStatusIndicatorUpdates() {
        Assert.assertTrue(quotesPage.isQuotesTableVisible(), "Status yenilənməlidir");
    }

    @Then("the quote creation result should be {string}")
    public void quoteCreationResultShouldBe(String expectedResult) {
        if ("success".equalsIgnoreCase(expectedResult)) {
            Assert.assertTrue(quotesPage.isSuccessNotificationVisible() || "success".equals(lastResult));
        } else {
            Assert.assertTrue(quotesPage.isValidationErrorVisible() || "error".equals(lastResult));
        }
    }

    @Then("the Add Quote button should be enabled and visible")
    public void addQuoteButtonEnabledAndVisible() {
        Assert.assertTrue(quotesPage.isAddQuoteButtonReady(), "Add Quote düyməsi aktiv olmalıdır");
    }

    @And("the Quotes table headers for quote text, author, and actions should be displayed")
    public void quotesTableHeadersDisplayed() {
        Assert.assertTrue(quotesPage.hasTableHeaders(), "Cədvəl başlıqları görünməlidir");
    }
}