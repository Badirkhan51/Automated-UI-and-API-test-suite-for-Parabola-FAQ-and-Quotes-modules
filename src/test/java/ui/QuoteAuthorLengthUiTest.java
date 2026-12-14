package ui;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class QuoteAuthorLengthUiTest {

    private static final String QUOTES_ADMIN_URL = "https://test.parabola.az/admin?section=quotes";
    private static final String VALID_QUOTE_TEXT = "Elm və bilik insanın ən böyük sərvətidir.";
    private static final String AUTHOR_201_CHARS = "A".repeat(201);

    private static final String ADMIN_EMAIL = "Vafa.isgandar@mail.ru";
    private static final String ADMIN_PASSWORD = "987654321Vit*";

    private static final By PASSWORD_INPUT = By.cssSelector("input[type='password']");

    private static final By[] CREATE_BTN_LOCATORS = new By[]{
            By.cssSelector("button[class*='_createBtn_']"),
            By.xpath("//div[contains(@class,'_headerActions_')]//button")
    };

    private static final By[] SUBMIT_QUOTE_BTN_LOCATORS = new By[]{
            By.cssSelector("button[class*='_btnSubmit_']"),
            By.xpath("//button[@type='submit' and (contains(.,'Yarad') or contains(.,'Yarat') or contains(.,'Saxla'))]"),
            By.xpath("//div[contains(@class,'_footer_')]//button[@type='submit']"),
            By.cssSelector("form button[type='submit'], button[type='submit']")
    };

    private static final By[] CANCEL_QUOTE_BTN_LOCATORS = new By[]{
            By.cssSelector("button[class*='_btnCancel_']"),
            By.xpath("//button[contains(.,'Ləğv et') or contains(.,'Bağla') or contains(.,'Ləğv')]")
    };

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeClass
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1440,900");
        options.addArguments("--remote-allow-origins=*");
        // options.addArguments("--headless=new");

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    private void waitForPageReady() {
        wait.until(d -> "complete".equals(
                ((JavascriptExecutor) d).executeScript("return document.readyState;")));
    }

    private boolean isAnyPresent(By... locators) {
        for (By locator : locators) {
            if (!driver.findElements(locator).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private WebElement findFirstPresent(By... locators) {
        for (By locator : locators) {
            List<WebElement> elements = driver.findElements(locator);
            if (!elements.isEmpty()) {
                return elements.get(0);
            }
        }
        throw new AssertionError("Uyğun UI elementi tapılmadı. Yoxlanılan locator sayı: " + locators.length);
    }

    private void printPageState() {
        System.out.println("URL: " + driver.getCurrentUrl());
        System.out.println("TITLE: " + driver.getTitle());
        String body = driver.findElement(By.tagName("body")).getText();
        System.out.println("BODY: " + body.substring(0, Math.min(600, body.length())));
        for (WebElement b : driver.findElements(By.tagName("button"))) {
            System.out.println("BUTTON: [" + b.getText() + "] class=" + b.getAttribute("class"));
        }
    }

    private void openQuotesPageAuthenticated() {
        driver.get(QUOTES_ADMIN_URL);
        waitForPageReady();

        // Ya login formu, ya da admin paneli (Yarat düyməsi) görünənə qədər gözlə
        try {
            wait.until(d -> !d.findElements(PASSWORD_INPUT).isEmpty() || isAnyPresent(CREATE_BTN_LOCATORS));
        } catch (TimeoutException e) {
            printPageState();
            throw e;
        }

        if (!driver.findElements(PASSWORD_INPUT).isEmpty()) {
            WebElement emailInput = wait.until(d -> {
                List<WebElement> els = d.findElements(By.cssSelector(
                        "input[type='email'], input[name*='email' i], input[name*='login' i], input[name*='user' i]"));
                return els.isEmpty() ? null : els.get(0);
            });
            emailInput.clear();
            emailInput.sendKeys(ADMIN_EMAIL);

            WebElement passwordInput = driver.findElement(PASSWORD_INPUT);
            passwordInput.clear();
            passwordInput.sendKeys(ADMIN_PASSWORD);

            WebElement submitBtn = findFirstPresent(
                    By.cssSelector("form button[type='submit'], button[type='submit']"),
                    By.xpath("//form//button[last()]")
            );
            wait.until(ExpectedConditions.elementToBeClickable(submitBtn)).click();

            wait.until(d -> d.findElements(PASSWORD_INPUT).isEmpty());
            driver.get(QUOTES_ADMIN_URL);
            waitForPageReady();
        }

        // Admin paneli tam yüklənənə qədər gözlə; alınmasa səhifənin vəziyyətini çap et
        try {
            wait.until(d -> d.findElements(PASSWORD_INPUT).isEmpty() && isAnyPresent(CREATE_BTN_LOCATORS));
        } catch (TimeoutException e) {
            printPageState();
            throw e;
        }
    }

    private List<WebElement> getVisibleQuoteFormInputs() {
        List<WebElement> candidates = driver.findElements(
                By.xpath("//textarea | //input[not(@type='hidden') and not(@type='password') and not(@type='checkbox') and not(@type='radio') and not(@type='search')]")
        );
        List<WebElement> visible = new ArrayList<>();
        for (WebElement el : candidates) {
            try {
                if (el.isDisplayed() && el.isEnabled()) {
                    visible.add(el);
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return visible;
    }

    private void clickElementSafely(By... locators) {
        for (int attempt = 0; attempt < 4; attempt++) {
            try {
                By activeLocator = wait.until(d -> {
                    for (By locator : locators) {
                        if (!d.findElements(locator).isEmpty()) {
                            return locator;
                        }
                    }
                    return null;
                });
                WebElement element = wait.until(ExpectedConditions.elementToBeClickable(activeLocator));
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", element);
                element.click();
                return;
            } catch (StaleElementReferenceException e) {
                if (attempt == 3) {
                    throw e;
                }
            }
        }
    }

    private int getQuoteRowsCount() {
        return driver.findElements(
                By.xpath("//table//tbody//tr | //div[contains(@class,'quote') or contains(@data-testid,'quote')]")
        ).size();
    }

    @Test(groups = {"ui", "quotes", "AC-01.4"})
    public void shouldNotSaveQuoteWhenAuthorExceeds200Characters() {
        openQuotesPageAuthenticated();

        Assert.assertTrue(
                driver.getCurrentUrl().contains("section=quotes"),
                "Sitatlar admin səhifəsinə yönləndirilmədi. Cari URL: " + driver.getCurrentUrl()
        );

        int initialCount = getQuoteRowsCount();

        // 1. "Yeni sitat" pəncərəsini aç
        clickElementSafely(CREATE_BTN_LOCATORS);

        List<WebElement> formInputs = wait.until(d -> {
            List<WebElement> visible = getVisibleQuoteFormInputs();
            return visible.size() >= 2 ? visible : null;
        });

        // 2. Sitat mətni və 201 simvolluq müəllif daxil et
        WebElement quoteTextInput = formInputs.get(0);
        quoteTextInput.clear();
        quoteTextInput.sendKeys(VALID_QUOTE_TEXT);

        WebElement authorInput = formInputs.get(1);
        authorInput.clear();
        authorInput.sendKeys(AUTHOR_201_CHARS);
        Assert.assertEquals(
                authorInput.getAttribute("value").length(),
                201,
                "Müəllif sahəsinə 201 simvol daxil edilməlidir"
        );

        // "Yarat" düyməsinə klik
        clickElementSafely(SUBMIT_QUOTE_BTN_LOCATORS);

        // Validasiya mesajını / rədd olunmanı yoxla
        String bodyText = driver.findElement(By.tagName("body")).getText().toLowerCase();
        boolean hasValidationOrRejection = bodyText.contains("200")
                || bodyText.contains("simvol")
                || bodyText.contains("limit")
                || bodyText.contains("xəta")
                || bodyText.contains("error")
                || getVisibleQuoteFormInputs().size() >= 2;

        Assert.assertTrue(
                hasValidationOrRejection,
                "201 simvolluq müəllif ilə yaradılmada validasiya/rədd əlaməti gözlənilirdi"
        );

        // 3. Pəncərəni bağla və siyahı sayının dəyişmədiyini doğrula
        List<WebElement> cancelButtons = driver.findElements(CANCEL_QUOTE_BTN_LOCATORS[0]);
        if (!cancelButtons.isEmpty()) {
            cancelButtons.get(0).click();
        } else {
            authorInput.sendKeys(Keys.ESCAPE);
        }

        int finalCount = getQuoteRowsCount();
        Assert.assertEquals(finalCount, initialCount, "Sitat siyahısındakı ümumi say dəyişməz qalmalıdır");
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}