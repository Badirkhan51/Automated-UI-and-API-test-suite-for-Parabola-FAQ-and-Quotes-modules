package tests;

import org.openqa.selenium.By;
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

    private static final String LOGIN_URL = "https://test.parabola.az/admin?section=quotes";
    private static final String ADMIN_EMAIL = "Vafa.isgandar@mail.ru";
    // Şifrəni aşağıdakı sətrə özün yaz (push etməzdən əvvəl açıq qalmadığından əmin ol):
    private static final String ADMIN_PASSWORD = "987654321Vit*";

    @BeforeMethod
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        loginAsAdmin();
        openQuotesPage();
    }

    @AfterMethod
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
        // Sitatlar cədvəlinin/siyahısının yüklənməsini gözlə və ilkin sayı götür
        waitForQuotesLoaded();
        int initialCount = getQuotesCount();

        // 1. "Yeni sitat" düyməsinə klik et
        WebElement newQuoteButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//button[contains(.,'Yeni sitat')] | //a[contains(.,'Yeni sitat')]")
                )
        );
        newQuoteButton.click();

        // Modal pəncərənin açılmasını gözlə
        WebElement dialog = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//div[@role='dialog']")
                )
        );

        // 2. "SİTAT MƏTNİ *" sahəsi (id="quote-text")
        WebElement quoteTextInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("quote-text"))
        );
        quoteTextInput.clear();
        quoteTextInput.sendKeys(quoteText);

        // 3. "MÜƏLLİF (DAHİ) *" sahəsi (placeholder="Məs: Heydər Əliyev")
        WebElement authorInput = dialog.findElement(
                By.xpath(".//input[@placeholder='Məs: Heydər Əliyev'] | .//input[contains(@placeholder,'Heydər Əliyev')] | .//input[@type='text'][last()]")
        );
        authorInput.clear();
        authorInput.sendKeys(authorText);

        // 4. "Yarad" düyməsinə klik et
        WebElement createButton = dialog.findElement(
                By.xpath(".//button[normalize-space()='Yarad' or contains(.,'Yarad')]")
        );
        createButton.click();

        // 5. Yeni sitatın yaranmadığını yoxla
        int afterCount = getQuotesCount();
        Assert.assertEquals(
                afterCount,
                initialCount,
                "Sitat yaradılmamalı idi (" + caseDescription + "). Əvvəl: " + initialCount + ", Sonra: " + afterCount
        );

        if (!quoteText.trim().isEmpty()) {
            Assert.assertFalse(
                    driver.getPageSource().contains(quoteText.trim()),
                    "Boşluq/etibarsız mətn səhifədə göründü (" + caseDescription + ")"
            );
        }
    }

    private void loginAsAdmin() {
        driver.get(LOGIN_URL);

        List<WebElement> emailFields = driver.findElements(
                By.xpath("//input[@type='email' or contains(translate(@name,'EMAIL','email'),'mail') or contains(translate(@placeholder,'MAILPOÇT','mailpoçt'),'mail') or contains(translate(@placeholder,'MAILPOÇT','mailpoçt'),'poçt') or @type='text']")
        );
        if (!emailFields.isEmpty()) {
            WebElement emailInput = wait.until(ExpectedConditions.visibilityOf(emailFields.get(0)));
            emailInput.clear();
            emailInput.sendKeys(ADMIN_EMAIL);

            WebElement passwordInput = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@type='password']"))
            );
            passwordInput.clear();
            passwordInput.sendKeys(ADMIN_PASSWORD);

            WebElement submitButton = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.xpath("//button[@type='submit' or contains(.,'Daxil') or contains(.,'Giriş') or contains(.,'Login')]")
                    )
            );
            submitButton.click();
        }
    }

    private void openQuotesPage() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("body")));

        // Lazım gələrsə menyu/sidebar toggle düyməsini aç
        List<WebElement> menuToggles = driver.findElements(
                By.xpath("//button[contains(@aria-label,'menu') or contains(@aria-label,'Menu') or contains(@class,'burger') or contains(@class,'sidebar-toggle')]")
        );
        if (!menuToggles.isEmpty() && menuToggles.get(0).isDisplayed()) {
            try {
                menuToggles.get(0).click();
            } catch (Exception ignored) {
            }
        }

        List<WebElement> matches = driver.findElements(
                By.xpath("//*[contains(translate(normalize-space(.),'SİTATQUOTES','sitatquotes'),'sitat') or contains(translate(normalize-space(.),'SİTATQUOTES','sitatquotes'),'quotes') or contains(@href,'quote')]")
        );

        if (!matches.isEmpty()) {
            WebElement quotesMenu = wait.until(ExpectedConditions.elementToBeClickable(matches.get(0)));
            quotesMenu.click();
        } else {
            String baseUrl = LOGIN_URL.endsWith("/") ? LOGIN_URL.substring(0, LOGIN_URL.length() - 1) : LOGIN_URL;
            driver.get(baseUrl + "/quotes");
        }

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("main")));
    }

    private void waitForQuotesLoaded() {
        wait.until(d -> !d.findElements(By.xpath("//table//tbody//tr | //div[contains(@class,'quote')]")).isEmpty());
    }

    private int getQuotesCount() {
        List<WebElement> rows = driver.findElements(
                By.xpath("//table//tbody//tr | //div[contains(@class,'quote')]")
        );
        return rows.size();
    }
}