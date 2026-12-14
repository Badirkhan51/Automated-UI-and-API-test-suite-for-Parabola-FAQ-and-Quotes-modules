package tests;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import utilities.ScreenshotListener;

import java.time.Duration;
import java.util.List;

@Listeners(ScreenshotListener.class)
public class QuoteCreationValidationTest {

    public static WebDriver driver;
    private WebDriverWait wait;

    private static final String QUOTES_URL = "https://test.parabola.az/admin?section=quotes";
    private static final String ADMIN_EMAIL = "Vafa.isgandar@mail.ru";
    private static final String ADMIN_PASSWORD = "987654321Vit*";

    @BeforeMethod
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        openQuotesPageWithLogin();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @DataProvider(name = "invalidQuoteInputs")
    public Object[][] invalidQuoteInputs() {
        return new Object[][]{
                // { quoteText, authorText, caseDescription }
                {"", "Nizami Gəncəvi", "Sitat mətni boş, müəllif valid"},
                {"Həqiqət sadəlikdədir.", "", "Mətn valid, müəllif boş"},
                {"   ", "Nizami Gəncəvi", "Mətn yalnız boşluq, müəllif valid"},
                {"Həqiqət sadəlikdədir.", "   ", "Mətn valid, müəllif yalnız boşluq"},
                {"   ", "   ", "Həm mətn, həm də müəllif yalnız boşluq"}
        };
    }

    @Test(dataProvider = "invalidQuoteInputs")
    public void verifyInvalidOrBlankQuoteNotCreated(String quoteText, String authorText, String caseDescription) {
        waitForQuotesSectionReady();
        int initialCount = getQuotesRowCount();

        // 1. #quotes daxilində "+ Yeni sitat" düyməsinə klik et
        WebElement newQuoteButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//section[@id='quotes']//button[contains(@class,'_createBtn') or contains(.,'Yeni sitat')]")
                )
        );
        newQuoteButton.click();

        // 2. Modal pəncərənin açılmasını gözlə
        WebElement dialog = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[@role='dialog']"))
        );

        // 3. "SİTAT MƏTNİ *" sahəsi
        WebElement quoteTextInput = wait.until(
                ExpectedConditions.visibilityOf(dialog.findElement(By.id("quote-text")))
        );
        quoteTextInput.clear();
        if (!quoteText.isEmpty()) {
            quoteTextInput.sendKeys(quoteText);
        }

        // 4. "MÜƏLLİF (DAHİ) *" sahəsi
        WebElement authorInput = wait.until(
                ExpectedConditions.visibilityOf(
                        dialog.findElement(By.xpath(".//input[@placeholder='Məs: Heydər Əliyev'] | .//input[contains(@placeholder,'Heydər Əliyev')]"))
                )
        );
        authorInput.clear();
        if (!authorText.isEmpty()) {
            authorInput.sendKeys(authorText);
        }

        // 5. "Yarad" düyməsinə klik et
        WebElement createButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        dialog.findElement(By.xpath(".//button[normalize-space()='Yarad' or contains(normalize-space(.),'Yarad')]"))
                )
        );
        createButton.click();

        // 6. Siyahının yenilənməsini gözlə və sayın dəyişmədiyini yoxla
        waitForQuotesSectionReady();
        int afterCount = getQuotesRowCount();
        Assert.assertEquals(
                afterCount,
                initialCount,
                "Sitat yaradılmamalı idi (" + caseDescription + "). Əvvəl: " + initialCount + ", Sonra: " + afterCount
        );

        if (!quoteText.trim().isEmpty()) {
            String bodyText = driver.findElement(By.tagName("body")).getText();
            Assert.assertFalse(
                    bodyText.contains(quoteText.trim()),
                    "Boşluq/etibarsız mətn səhifədə göründü (" + caseDescription + ")"
            );
        }
    }

    private void openQuotesPageWithLogin() {
        driver.get(QUOTES_URL);
        waitForDocumentReady();

        List<WebElement> passwordFields = driver.findElements(By.xpath("//input[@type='password']"));
        if (!passwordFields.isEmpty()) {
            List<WebElement> emailFields = driver.findElements(
                    By.xpath("//input[@type='email' or @name='email' or @name='username' or @type='text']")
            );
            Assert.assertFalse(emailFields.isEmpty(), "Login üçün e-poçt sahəsi tapılmadı");

            WebElement emailInput = wait.until(ExpectedConditions.visibilityOf(emailFields.get(0)));
            WebElement passwordInput = wait.until(ExpectedConditions.visibilityOf(passwordFields.get(0)));

            emailInput.clear();
            emailInput.sendKeys(ADMIN_EMAIL);

            passwordInput.clear();
            passwordInput.sendKeys(ADMIN_PASSWORD);

            WebElement submitButton = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.xpath("//button[@type='submit' or contains(.,'Daxil') or contains(.,'Giriş') or contains(.,'Login')] | //input[@type='submit']")
                    )
            );
            submitButton.click();

            wait.until(d -> d.findElements(By.xpath("//input[@type='password']")).isEmpty()
                    || d.getCurrentUrl().contains("section=quotes"));
        }

        if (!driver.getCurrentUrl().contains("section=quotes")) {
            driver.get(QUOTES_URL);
        }
        waitForDocumentReady();
    }

    private void waitForDocumentReady() {
        wait.until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
    }

    private void waitForQuotesSectionReady() {
        wait.until(d -> {
            String bodyText = d.findElement(By.tagName("body")).getText();
            return bodyText != null && !bodyText.trim().isEmpty() && !bodyText.contains("Yüklənir");
        });
    }

    private int getQuotesRowCount() {
        List<WebElement> rows = driver.findElements(By.xpath("//section[@id='quotes']//table//tbody//tr"));
        if (rows.size() == 1 && rows.get(0).getText().contains("Sitat tapılmadı")) {
            return 0;
        }
        return rows.size();
    }
}