
package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

// Quotes (/admin?section=quotes) səhifəsindəki UI əməliyyatları
public class QuotesAdminPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private static final String QUOTES_URL = "https://test.parabola.az/admin?section=quotes";

    private final By quotesTable = By.cssSelector("section#quotes table, section#quotes [data-testid='quotes-table'], table");
    private final By quoteRows = By.cssSelector("section#quotes table tbody tr, table tbody tr");
    private final By addQuoteButton = By.xpath("//section[@id='quotes']//button[contains(.,'Yeni sitat') or contains(@class,'_createBtn_')] | //button[contains(.,'Yeni sitat') or contains(.,'Add') or contains(.,'Əlavə') or contains(.,'Quote')]");
    private final By quoteTextInput = By.cssSelector("textarea[name='quote'], input[name='quote'], textarea[name='text'], input[name='text'], textarea[placeholder*='sitat' i], input[placeholder*='sitat' i], textarea[placeholder*='quote' i], input[placeholder*='quote' i]");
    private final By authorInput = By.cssSelector("input[name='author'], input[name='authorName'], input[placeholder*='müəllif' i], input[placeholder*='author' i]");
    private final By submitButton = By.cssSelector("button[type='submit'], .modal button.ds-btn-primary, [role='dialog'] button.ds-btn-primary");
    private final By searchInput = By.cssSelector("section#quotes input[type='search'], section#quotes input[placeholder*='Search' i], section#quotes input[placeholder*='Axtar' i], input[type='search'], input[placeholder*='Axtar' i]");
    private final By notificationBanner = By.cssSelector("[role='alert'], .toast, .notification, .Toastify__toast, .ds-toast");
    private final By validationError = By.cssSelector(".error, .invalid-feedback, [role='alert'], .text-danger, .field-error");

    public QuotesAdminPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void openQuotesSection() {
        driver.get(QUOTES_URL);
        wait.until(ExpectedConditions.presenceOfElementLocated(quotesTable));
    }

    public boolean isQuotesTableVisible() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(quotesTable)).isDisplayed();
    }

    public int getQuoteRowCount() {
        return driver.findElements(quoteRows).size();
    }

    public boolean isAddQuoteButtonReady() {
        WebElement btn = wait.until(ExpectedConditions.visibilityOfElementLocated(addQuoteButton));
        return btn.isDisplayed() && btn.isEnabled();
    }

    public void openAddQuoteForm() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(addQuoteButton));
        btn.click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(quoteTextInput));
    }

    public void fillQuoteForm(String quoteText, String author) {
        WebElement textField = wait.until(ExpectedConditions.visibilityOfElementLocated(quoteTextInput));
        textField.clear();
        if (quoteText != null && !quoteText.isEmpty()) {
            textField.sendKeys(quoteText);
        }

        WebElement authorField = wait.until(ExpectedConditions.visibilityOfElementLocated(authorInput));
        authorField.clear();
        if (author != null && !author.isEmpty()) {
            authorField.sendKeys(author);
        }
    }

    public void submitForm() {
        wait.until(ExpectedConditions.elementToBeClickable(submitButton)).click();
    }

    public boolean isSuccessNotificationVisible() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(notificationBanner)).isDisplayed();
    }

    public boolean isValidationErrorVisible() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(validationError)).isDisplayed();
    }

    public boolean isQuotePresentInTable(String quoteText) {
        List<WebElement> rows = driver.findElements(quoteRows);
        for (WebElement row : rows) {
            if (row.getText().contains(quoteText)) {
                return true;
            }
        }
        return false;
    }

    public void editQuote(String oldText, String newText, String newAuthor) {
        WebElement row = findRowByText(oldText);
        WebElement editBtn = row.findElement(By.xpath(".//button[contains(@aria-label,'Edit') or contains(@aria-label,'Düzəliş') or contains(.,'Edit') or contains(.,'Düzəliş')]"));
        editBtn.click();
        fillQuoteForm(newText, newAuthor);
        submitForm();
    }

    public void deleteQuote(String quoteText) {
        WebElement row = findRowByText(quoteText);
        WebElement deleteBtn = row.findElement(By.xpath(".//button[contains(@aria-label,'Delete') or contains(@aria-label,'Sil') or contains(.,'Delete') or contains(.,'Sil')]"));
        deleteBtn.click();
        By confirmBtn = By.xpath("//button[contains(.,'Confirm') or contains(.,'Delete') or contains(.,'Təsdiq') or contains(.,'Sil') or contains(.,'Bəli')]");
        wait.until(ExpectedConditions.elementToBeClickable(confirmBtn)).click();
    }

    public void searchQuote(String keyword) {
        WebElement search = wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput));
        search.clear();
        search.sendKeys(keyword);
    }

    public void toggleQuoteStatus() {
        List<WebElement> rows = driver.findElements(quoteRows);
        if (!rows.isEmpty()) {
            WebElement toggle = rows.get(0).findElement(By.cssSelector("input[type='checkbox'], button[role='switch'], .switch"));
            wait.until(ExpectedConditions.elementToBeClickable(toggle)).click();
        }
    }

    public boolean hasTableHeaders() {
        List<WebElement> headers = driver.findElements(By.cssSelector("section#quotes table thead th, table thead th"));
        return headers.size() >= 2;
    }

    private WebElement findRowByText(String text) {
        By rowLocator = By.xpath("//section[@id='quotes']//table//tbody//tr[contains(.,'" + text + "')] | //table//tbody//tr[contains(.,'" + text + "')]");
        return wait.until(ExpectedConditions.visibilityOfElementLocated(rowLocator));
    }
}