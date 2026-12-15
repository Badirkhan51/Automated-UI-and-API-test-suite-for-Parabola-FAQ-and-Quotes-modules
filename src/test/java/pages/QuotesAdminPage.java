package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.Objects;

// Quotes (/admin?section=quotes) səhifəsindəki UI əməliyyatları
public class QuotesAdminPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private static final String BASE_URL = System.getProperty(
            "parabola.base.url",
            System.getenv().getOrDefault("PARABOLA_BASE_URL", "https://test.parabola.az")
    );
    private static final String QUOTES_URL = BASE_URL + "/admin?section=quotes";

    private final By quotesTable = By.cssSelector("section#quotes table, section#quotes [data-testid='quotes-table'], table");
    private final By quoteRows = By.cssSelector("section#quotes table tbody tr, table tbody tr");
    private final By addQuoteButton = By.xpath(
            "//section[@id='quotes']//button[contains(.,'Yeni sitat') or contains(@class,'_createBtn_')] " +
                    "| //button[contains(.,'Yeni sitat') or contains(.,'Add') or contains(.,'Əlavə') or contains(.,'Quote')]"
    );
    private final By quoteTextInput = By.cssSelector(
            "textarea[name='quote'], input[name='quote'], textarea[name='text'], input[name='text'], " +
                    "textarea[placeholder*='sitat' i], input[placeholder*='sitat' i], " +
                    "textarea[placeholder*='quote' i], input[placeholder*='quote' i]"
    );
    private final By authorInput = By.cssSelector(
            "input[name='author'], input[name='authorName'], input[placeholder*='müəllif' i], input[placeholder*='author' i]"
    );
    private final By submitButton = By.cssSelector(
            "button[type='submit'], .modal button.ds-btn-primary, [role='dialog'] button.ds-btn-primary"
    );
    private final By searchInput = By.cssSelector(
            "section#quotes input[type='search'], section#quotes input[placeholder*='Search' i], " +
                    "section#quotes input[placeholder*='Axtar' i], input[type='search'], input[placeholder*='Axtar' i]"
    );
    private final By notificationBanner = By.cssSelector(
            "[role='alert'], .toast, .notification, .Toastify__toast, .ds-toast"
    );
    private final By validationError = By.cssSelector(
            ".error, .invalid-feedback, [role='alert'], .text-danger, .field-error"
    );

    public QuotesAdminPage(WebDriver driver) {
        this.driver = Objects.requireNonNull(driver, "WebDriver obyekti null ola bilməz");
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
        if (quoteText == null) {
            return false;
        }
        List<WebElement> rows = driver.findElements(quoteRows);
        for (WebElement row : rows) {
            String rowText = row.getText();
            if (rowText != null && rowText.contains(quoteText)) {
                return true;
            }
        }
        return false;
    }

    public void editQuote(String oldText, String newText, String newAuthor) {
        WebElement row = findRowByText(oldText);
        By editLocator = By.xpath(
                ".//button[contains(@class,'admin-list-action-btn--edit') or @title='Redaktə' " +
                        "or contains(@aria-label,'Edit') or contains(@aria-label,'Düzəliş') " +
                        "or contains(.,'Edit') or contains(.,'Düzəliş') or contains(.,'Redaktə')]"
        );
        WebElement editBtn = row.findElement(editLocator);
        wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
        fillQuoteForm(newText, newAuthor);
        submitForm();
    }

    public void deleteQuote(String quoteText) {
        WebElement row = findRowByText(quoteText);
        By deleteLocator = By.xpath(
                ".//button[contains(@class,'admin-list-action-btn--delete') or @title='Sil' " +
                        "or contains(@aria-label,'Delete') or contains(@aria-label,'Sil') " +
                        "or contains(.,'Delete') or contains(.,'Sil')]"
        );
        WebElement deleteBtn = row.findElement(deleteLocator);
        wait.until(ExpectedConditions.elementToBeClickable(deleteBtn)).click();

        By confirmBtn = By.xpath(
                "//div[@role='dialog']//button[contains(.,'Confirm') or contains(.,'Delete') " +
                        "or contains(.,'Təsdiq') or contains(.,'Sil') or contains(.,'Bəli')] " +
                        "| //button[contains(.,'Confirm') or contains(.,'Təsdiq') or contains(.,'Bəli')]"
        );
        wait.until(ExpectedConditions.elementToBeClickable(confirmBtn)).click();
    }

    public void searchQuote(String keyword) {
        WebElement search = wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput));
        search.clear();
        if (keyword != null) {
            search.sendKeys(keyword);
        }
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
        String safeXpathLiteral = toXpathLiteral(text);
        By rowLocator = By.xpath(
                "//section[@id='quotes']//table//tbody//tr[contains(.," + safeXpathLiteral + ")] " +
                        "| //table//tbody//tr[contains(.," + safeXpathLiteral + ")]"
        );
        return wait.until(ExpectedConditions.visibilityOfElementLocated(rowLocator));
    }

    private String toXpathLiteral(String value) {
        if (value == null) {
            return "''";
        }
        if (!value.contains("'")) {
            return "'" + value + "'";
        }
        String[] parts = value.split("'");
        StringBuilder sb = new StringBuilder("concat(");
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                sb.append(", \"'\", ");
            }
            sb.append("'").append(parts[i]).append("'");
        }
        sb.append(")");
        return sb.toString();
    }
}