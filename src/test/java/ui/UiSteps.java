package ui;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import utilities.DriverManager;

import java.util.List;
import java.util.Locale;

public class UiSteps {

    private static final Logger log = LogManager.getLogger(UiSteps.class);

    private static final String BASE_URL = "https://test.parabola.az";
    private static final String QUOTES_URL = BASE_URL + "/admin?section=quotes";
    private static final String HOME_FAQ_URL = BASE_URL + "/admin?section=home-faq";
    private static final String EMAIL = "Vafa.isgandar@mail.ru";
    private static final String PASSWORD = "987654321Vit*";

    @Before
    public void setUpScenario() {
        if (DriverManager.getDriver() == null) {
            DriverManager.initDriver(25);
        }
    }

    @After
    public void tearDownScenario() {
        DriverManager.quitDriver();
    }

    @Given("user opens the home page without login")
    public void userOpensTheHomePageWithoutLogin() {
        log.info("BDD: Giriş etmədən ana səhifə açılır");
        DriverManager.getDriver().get(BASE_URL);
        waitDocumentReady();
        waitNotLoading();
    }

    @Then("home page content should be visible")
    public void homePageContentShouldBeVisible() {
        ((JavascriptExecutor) DriverManager.getDriver())
                .executeScript("window.scrollTo(0, document.body.scrollHeight);");
        String bodyText = DriverManager.getDriver().findElement(By.tagName("body")).getText().trim();
        log.info("Ana səhifə URL: {} | Mətn uzunluğu: {}", DriverManager.getDriver().getCurrentUrl(), bodyText.length());
        Assert.assertTrue(bodyText.length() > 15, "Ana səhifə məzmunu boşdur");
    }

    @Given("user opens quotes section in admin panel")
    public void userOpensQuotesSectionInAdminPanel() {
        log.info("BDD: Admin paneldə sitatlar bölməsinə daxil olunur");
        loginIfNeeded(QUOTES_URL);
        if (!DriverManager.getDriver().getCurrentUrl().contains("section=quotes")) {
            DriverManager.getDriver().get(QUOTES_URL);
            waitDocumentReady();
        }
        waitNotLoading();
    }

    @Then("quotes section content should be visible")
    public void quotesSectionContentShouldBeVisible() {
        String currentUrl = DriverManager.getDriver().getCurrentUrl();
        String bodyText = DriverManager.getDriver().findElement(By.tagName("body")).getText().trim();
        log.info("Quotes URL: {} | Mətn: {}", currentUrl, bodyText.substring(0, Math.min(bodyText.length(), 150)));
        Assert.assertTrue(bodyText.length() > 10, "Quotes bölməsində məzmun görünmədi. URL: " + currentUrl);
    }

    @Given("user opens FAQ section in admin panel")
    public void userOpensFaqSectionInAdminPanel() {
        log.info("BDD: Admin paneldə FAQ bölməsinə daxil olunur");
        loginIfNeeded(HOME_FAQ_URL);
        if (!DriverManager.getDriver().getCurrentUrl().contains("section=home-faq")) {
            DriverManager.getDriver().get(HOME_FAQ_URL);
            waitDocumentReady();
        }
        waitNotLoading();
    }

    @Then("FAQ section content should be visible")
    public void faqSectionContentShouldBeVisible() {
        String currentUrl = DriverManager.getDriver().getCurrentUrl();
        String bodyText = DriverManager.getDriver().findElement(By.tagName("body")).getText().trim();
        log.info("FAQ URL: {} | Mətn: {}", currentUrl, bodyText.substring(0, Math.min(bodyText.length(), 150)));
        Assert.assertTrue(bodyText.length() > 10, "FAQ bölməsində məzmun görünmədi. URL: " + currentUrl);
    }

    private void loginIfNeeded(String targetUrl) {
        DriverManager.getDriver().get(targetUrl);
        waitDocumentReady();

        List<WebElement> passwordInputs = DriverManager.getDriver().findElements(By.id("login-password"));
        if (passwordInputs.isEmpty()) {
            passwordInputs = DriverManager.getDriver().findElements(By.xpath("//input[@type='password']"));
        }

        if (!passwordInputs.isEmpty()) {
            List<WebElement> emailInputs = DriverManager.getDriver().findElements(By.id("login-email"));
            if (emailInputs.isEmpty()) {
                emailInputs = DriverManager.getDriver().findElements(By.xpath("//input[@type='email' or @name='email']"));
            }
            if (!emailInputs.isEmpty()) {
                WebElement emailInput = DriverManager.getWait()
                        .until(ExpectedConditions.elementToBeClickable(emailInputs.get(0)));
                emailInput.clear();
                emailInput.sendKeys(EMAIL);
            }

            WebElement passwordInput = DriverManager.getWait()
                    .until(ExpectedConditions.elementToBeClickable(passwordInputs.get(0)));
            passwordInput.clear();
            passwordInput.sendKeys(PASSWORD);

            List<WebElement> submitBtns = DriverManager.getDriver().findElements(By.cssSelector("button.btn-submit"));
            WebElement submit = submitBtns.isEmpty()
                    ? DriverManager.getWait().until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[@type='submit' or contains(.,'Daxil ol')]")))
                    : DriverManager.getWait().until(ExpectedConditions.elementToBeClickable(submitBtns.get(0)));
            submit.click();

            DriverManager.getWait().until(d -> d.findElements(By.xpath("//input[@type='password']")).isEmpty()
                    || !d.getCurrentUrl().toLowerCase(Locale.ROOT).contains("login"));
            waitDocumentReady();
            waitNotLoading();
        }
    }

    private void waitNotLoading() {
        DriverManager.getWait().until(d -> {
            String txt = d.findElement(By.tagName("body")).getText();
            return txt != null && !txt.trim().isEmpty() && !txt.contains("Yüklənir");
        });
    }

    private void waitDocumentReady() {
        DriverManager.getWait().until(d ->
                "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
    }
}