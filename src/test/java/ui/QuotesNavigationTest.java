package ui;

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
import org.testng.annotations.Test;

import java.time.Duration;
public class QuotesNavigationTest {

    private WebDriver driver;
    private WebDriverWait wait;

    private static final String BASE_URL = "https://test.parabola.az/";
    private static final String ADMIN_EMAIL = "Vafa.isgandar@mail.ru";
    private static final String ADMIN_PASSWORD = "987654321Vit*";

    @BeforeMethod
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get(BASE_URL);
    }

    @Test
    public void verifyQuotesMenuOpensQuotesPage() {
        // 0. Açılış intro örtüyünün bitməsini gözlə (varsa)
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("div.intro")));

        // 1. Ana səhifədə "Giriş" düyməsinə kliklə
        WebElement loginNavBtn = wait.until(
                ExpectedConditions.elementToBeClickable(By.cssSelector("a.hdr-login[href='/login']"))
        );
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", loginNavBtn);

        // 2. Login formunu doldur və daxil ol
        WebElement emailInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("login-email"))
        );
        emailInput.clear();
        emailInput.sendKeys(ADMIN_EMAIL);

        WebElement passwordInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("login-password"))


        );
        passwordInput.clear();
        passwordInput.sendKeys(ADMIN_PASSWORD);

        WebElement submitBtn = wait.until(
                ExpectedConditions.elementToBeClickable(By.cssSelector("button.btn-submit"))
        );
        submitBtn.click();

        // 3. Daxil olduqdan sonra "Sitatlar" menyu bəndinə kliklə
        WebElement quotesMenu = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//*[normalize-space()='Sitatlar']")
                )
        );
        quotesMenu.click();

        // 4. Sitatlar səhifəsinin açıldığını yoxla
        wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("quote"),
                ExpectedConditions.urlContains("sitat")
        ));

        Assert.assertTrue(
                driver.getCurrentUrl().toLowerCase().contains("quote")
                        || driver.getCurrentUrl().toLowerCase().contains("sitat"),
                "Sitatlar səhifəsinə keçid baş vermədi. Cari URL: " + driver.getCurrentUrl()
        );
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}