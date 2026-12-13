package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

// FAQ (/admin?section=home-faq) səhifəsindəki UI əməliyyatları
public class FaqPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private static final String FAQ_URL = "https://test.parabola.az/admin?section=home-faq";

    private final By faqContainer = By.cssSelector("section#home-faq, table, main");
    private final By faqItems = By.cssSelector("section#home-faq table tbody tr, table tbody tr");
    private final By addFaqButton = By.xpath("//section[@id='home-faq']//button[contains(.,'Yeni sual') or contains(@class,'_createBtn_')] | //button[contains(.,'Yeni sual') or contains(.,'Add') or contains(.,'Əlavə') or contains(.,'FAQ')]");
    private final By questionInput = By.cssSelector("input[name='question'], textarea[name='question'], input[placeholder*='sual' i], textarea[placeholder*='sual' i], input[placeholder*='Question' i], textarea[placeholder*='Question' i]");
    private final By answerInput = By.cssSelector("textarea[name='answer'], input[name='answer'], textarea[placeholder*='cavab' i], input[placeholder*='cavab' i], textarea[placeholder*='Answer' i], input[placeholder*='Answer' i]");
    private final By submitButton = By.cssSelector("button[type='submit'], .modal button.ds-btn-primary, [role='dialog'] button.ds-btn-primary");
    private final By notificationBanner = By.cssSelector("[role='alert'], .toast, .notification, .Toastify__toast, .ds-toast");
    private final By validationError = By.cssSelector(".error, .invalid-feedback, [role='alert'], .text-danger, .field-error");

    public FaqPage(WebDriver driver) {
        this.driver = driver;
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
        List<WebElement> items = driver.findElements(faqItems);
        for (WebElement item : items) {
            if (item.getText().contains(questionText)) {
                return true;
            }
        }
        return false;
    }

    public void updateFaq(String oldQuestion, String newQuestion, String newAnswer) {
        WebElement item = findItemByText(oldQuestion);
        WebElement editBtn = item.findElement(By.xpath(".//button[contains(@aria-label,'Edit') or contains(@aria-label,'Düzəliş') or contains(.,'Edit') or contains(.,'Düzəliş')]"));
        editBtn.click();
        fillFaqForm(newQuestion, newAnswer);
        submitForm();
    }

    public void deleteFaq(String questionText) {
        WebElement item = findItemByText(questionText);
        WebElement deleteBtn = item.findElement(By.xpath(".//button[contains(@aria-label,'Delete') or contains(@aria-label,'Sil') or contains(.,'Delete') or contains(.,'Sil')]"));
        deleteBtn.click();
        By confirmBtn = By.xpath("//button[contains(.,'Confirm') or contains(.,'Delete') or contains(.,'Təsdiq') or contains(.,'Sil') or contains(.,'Bəli')]");
        wait.until(ExpectedConditions.elementToBeClickable(confirmBtn)).click();
    }

    public void toggleFirstFaqItem() {
        List<WebElement> items = driver.findElements(faqItems);
        if (!items.isEmpty()) {
            wait.until(ExpectedConditions.elementToBeClickable(items.get(0))).click();
        }
    }

    public boolean isCurrentUrlContaining(String part) {
        return driver.getCurrentUrl().contains(part);
    }

    private WebElement findItemByText(String text) {
        By itemLocator = By.xpath("//section[@id='home-faq']//tr[contains(.,'" + text + "')] | //*[contains(@class,'faq') or self::tr][contains(.,'" + text + "')]");
        return wait.until(ExpectedConditions.visibilityOfElementLocated(itemLocator));
    }
}