package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.Objects;

// FAQ (/admin?section=home-faq) səhifəsindəki UI əməliyyatları
public class FaqPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private static final String BASE_URL = System.getProperty(
            "parabola.base.url",
            System.getenv().getOrDefault("PARABOLA_BASE_URL", "https://test.parabola.az")
    );
    private static final String FAQ_URL = BASE_URL + "/admin?section=home-faq";

    private final By faqContainer = By.cssSelector("section#home-faq, table, main");
    private final By faqItems = By.cssSelector("section#home-faq table tbody tr, table tbody tr");
    private final By addFaqButton = By.xpath(
            "//section[@id='home-faq']//button[contains(.,'Yeni sual') or contains(@class,'_createBtn_')] " +
                    "| //button[contains(.,'Yeni sual') or contains(.,'Add') or contains(.,'Əlavə') or contains(.,'FAQ')]"
    );
    private final By questionInput = By.cssSelector(
            "input[name='question'], textarea[name='question'], " +
                    "input[placeholder*='sual' i], textarea[placeholder*='sual' i], " +
                    "input[placeholder*='Question' i], textarea[placeholder*='Question' i]"
    );
    private final By answerInput = By.cssSelector(
            "textarea[name='answer'], input[name='answer'], " +
                    "textarea[placeholder*='cavab' i], input[placeholder*='cavab' i], " +
                    "textarea[placeholder*='Answer' i], input[placeholder*='Answer' i]"
    );
    private final By submitButton = By.cssSelector(
            "button[type='submit'], .modal button.ds-btn-primary, [role='dialog'] button.ds-btn-primary"
    );
    private final By notificationBanner = By.cssSelector(
            "[role='alert'], .toast, .notification, .Toastify__toast, .ds-toast"
    );
    private final By validationError = By.cssSelector(
            ".error, .invalid-feedback, [role='alert'], .text-danger, .field-error"
    );

    public FaqPage(WebDriver driver) {
        this.driver = Objects.requireNonNull(driver, "WebDriver obyekti null ola bilməz");
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void openFaqSection() {
        driver.get(FAQ_URL);
        wait.until(ExpectedConditions.presenceOfElementLocated(faqContainer));
    }

    public boolean isFaqContainerVisible() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(faqContainer)).isDisplayed();
    }

    public boolean isAddFaqButtonReady() {
        WebElement btn = wait.until(ExpectedConditions.visibilityOfElementLocated(addFaqButton));
        return btn.isDisplayed() && btn.isEnabled();
    }

    public void openAddFaqForm() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(addFaqButton));
        btn.click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(questionInput));
    }

    public void fillFaqForm(String question, String answer) {
        WebElement qField = wait.until(ExpectedConditions.visibilityOfElementLocated(questionInput));
        qField.clear();
        if (question != null && !question.isEmpty()) {
            qField.sendKeys(question);
        }

        WebElement aField = wait.until(ExpectedConditions.visibilityOfElementLocated(answerInput));
        aField.clear();
        if (answer != null && !answer.isEmpty()) {
            aField.sendKeys(answer);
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

    public boolean isQuestionPresent(String questionText) {
        if (questionText == null) {
            return false;
        }
        List<WebElement> items = driver.findElements(faqItems);
        for (WebElement item : items) {
            String rowText = item.getText();
            if (rowText != null && rowText.contains(questionText)) {
                return true;
            }
        }
        return false;
    }

    public void updateFaq(String oldQuestion, String newQuestion, String newAnswer) {
        WebElement item = findItemByText(oldQuestion);
        By editLocator = By.xpath(
                ".//button[contains(@class,'admin-list-action-btn--edit') or @title='Redaktə' " +
                        "or contains(@aria-label,'Edit') or contains(@aria-label,'Düzəliş') " +
                        "or contains(.,'Edit') or contains(.,'Düzəliş') or contains(.,'Redaktə')]"
        );
        WebElement editBtn = item.findElement(editLocator);
        wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
        fillFaqForm(newQuestion, newAnswer);
        submitForm();
    }

    public void deleteFaq(String questionText) {
        WebElement item = findItemByText(questionText);
        By deleteLocator = By.xpath(
                ".//button[contains(@class,'admin-list-action-btn--delete') or @title='Sil' " +
                        "or contains(@aria-label,'Delete') or contains(@aria-label,'Sil') " +
                        "or contains(.,'Delete') or contains(.,'Sil')]"
        );
        WebElement deleteBtn = item.findElement(deleteLocator);
        wait.until(ExpectedConditions.elementToBeClickable(deleteBtn)).click();

        By confirmBtn = By.xpath(
                "//div[@role='dialog']//button[contains(.,'Confirm') or contains(.,'Delete') " +
                        "or contains(.,'Təsdiq') or contains(.,'Sil') or contains(.,'Bəli')] " +
                        "| //button[contains(.,'Confirm') or contains(.,'Təsdiq') or contains(.,'Bəli')]"
        );
        wait.until(ExpectedConditions.elementToBeClickable(confirmBtn)).click();
    }

    public void toggleFirstFaqItem() {
        List<WebElement> items = driver.findElements(faqItems);
        if (!items.isEmpty()) {
            wait.until(ExpectedConditions.elementToBeClickable(items.get(0))).click();
        }
    }

    public boolean isCurrentUrlContaining(String part) {
        String currentUrl = driver.getCurrentUrl();
        return currentUrl != null && part != null && currentUrl.contains(part);
    }

    private WebElement findItemByText(String text) {
        String safeXpathLiteral = toXpathLiteral(text);
        By itemLocator = By.xpath(
                "//section[@id='home-faq']//tr[contains(.," + safeXpathLiteral + ")] " +
                        "| //*[contains(@class,'faq') or self::tr][contains(.," + safeXpathLiteral + ")]"
        );
        return wait.until(ExpectedConditions.visibilityOfElementLocated(itemLocator));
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