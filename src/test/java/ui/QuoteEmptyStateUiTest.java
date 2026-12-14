package ui;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

public class QuoteEmptyStateUiTest {

    private static final String QUOTES_URL = "https://test.parabola.az/admin?section=quotes";
    private static final String EMAIL = "Vafa.isgandar@mail.ru";
    private static final String PASSWORD = "987654321Vit*";

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeClass
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    @Test
    public void verifyEmptyQuotesTableAndZeroCounter() {
        openQuotesAdminSection();

        WebElement pageContainer = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//section[@id='quotes'] | //main | //body")
        ));
        Assert.assertTrue(pageContainer.isDisplayed(), "Sitatlar səhifəsi görünmədi");

        try {
            wait.until(d -> {
                String currentText = pageContainer.getText();
                return currentText != null
                        && !currentText.trim().isEmpty()
                        && !currentText.contains("Yüklənir")
                        && !currentText.contains("E-poçt və şifrə ilə daxil olun");
            });
        } catch (TimeoutException e) {
            String debugUrl = driver.getCurrentUrl();
            String debugText = pageContainer.getText();
            Assert.fail("Səhifə gözlənilən vəziyyətə gəlmədi. URL: " + debugUrl + " | Mətn:\n" + debugText);
        }

        String pageText = pageContainer.getText();
        Assert.assertTrue(
                pageText.contains("Sitat tapılmadı"),
                "Sitat olmadıqda cədvəldə 'Sitat tapılmadı' mətni görünmədi. URL: "
                        + driver.getCurrentUrl() + " | Mövcud mətn: " + pageText
        );
        Assert.assertTrue(
                pageText.contains("Cəmi 0 sitat"),
                "Sitat olmadıqda sayğacda 'Cəmi 0 sitat' mətni görünmədi. URL: "
                        + driver.getCurrentUrl() + " | Mövcud mətn: " + pageText
        );
    }

    private void openQuotesAdminSection() {
        driver.get(QUOTES_URL);
        wait.until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));

        performLoginIfRedirected();

        if (!driver.getCurrentUrl().contains("section=quotes")) {
            driver.get(QUOTES_URL);
            wait.until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
        }
    }

    private void performLoginIfRedirected() {
        List<WebElement> emailInputs = driver.findElements(By.xpath(
                "//input[@type='email' or @name='email' or @name='username' " +
                        "or contains(translate(@placeholder,'E-POÇT','e-poçt'),'poçt') " +
                        "or contains(translate(@placeholder,'EMAIL','email'),'email')]"
        ));
        List<WebElement> passwordInputs = driver.findElements(By.xpath(
                "//input[@type='password' or @name='password' " +
                        "or contains(translate(@placeholder,'ŞİFRƏ','şifrə'),'şifrə') " +
                        "or contains(translate(@placeholder,'PASSWORD','password'),'password')]"
        ));

        if (!emailInputs.isEmpty() && !passwordInputs.isEmpty()) {
            WebElement emailField = wait.until(ExpectedConditions.visibilityOf(emailInputs.get(0)));
            WebElement passwordField = wait.until(ExpectedConditions.visibilityOf(passwordInputs.get(0)));

            emailField.clear();
            emailField.sendKeys(EMAIL);

            passwordField.clear();
            passwordField.sendKeys(PASSWORD);

            List<WebElement> submitButtons = driver.findElements(By.xpath(
                    "//button[@type='submit' or contains(.,'Daxil ol') or contains(.,'Login') or contains(.,'Sign in')] | //input[@type='submit']"
            ));
            Assert.assertFalse(submitButtons.isEmpty(), "Giriş ('Daxil ol') düyməsi tapılmadı");

            WebElement submitBtn = wait.until(ExpectedConditions.elementToBeClickable(submitButtons.get(0)));
            submitBtn.click();

            wait.until(d -> {
                String bodyText = d.findElement(By.tagName("body")).getText();
                return d.getCurrentUrl().contains("section=quotes")
                        || !bodyText.contains("E-poçt və şifrə ilə daxil olun");
            });
        }
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}