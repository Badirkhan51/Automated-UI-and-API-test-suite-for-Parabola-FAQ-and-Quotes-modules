package tests;

import listeners.TestLogListener;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import utilities.DriverManager;

import java.util.List;
import java.util.Locale;

@Listeners(TestLogListener.class)
public class AdditionalUiTests {

    private static final Logger log = LogManager.getLogger(AdditionalUiTests.class);

    private static final String BASE_URL = System.getProperty(
            "parabola.base.url",
            System.getenv().getOrDefault("PARABOLA_BASE_URL", "https://test.parabola.az")
    );
    private static final String QUOTES_URL = BASE_URL + "/admin?section=quotes";
    private static final String HOME_FAQ_URL = BASE_URL + "/admin?section=home-faq";
    private static final String EMAIL = System.getProperty(
            "parabola.admin.email",
            System.getenv().getOrDefault("PARABOLA_ADMIN_EMAIL", "Vafa.isgandar@mail.ru")
    );
    private static final String PASSWORD = System.getProperty(
            "parabola.admin.password",
            System.getenv().getOrDefault("PARABOLA_ADMIN_PASSWORD", "987654321Vit*")
    );

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DriverManager.initDriver(25);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverManager.quitDriver();
    }

    private WebDriver driver() {
        return DriverManager.getDriver();
    }

    @Test(groups = {"regression", "quotes"})
    public void tc16_authorOver200CharsNotSaved() {
        log.info("tc16 icra olunur: 200 simvoldan uzun müəllif adı ilə sitat yaradılmaması");
        openQuotesReady();
        int initialRows = countRows("//table//tbody//tr");

        clickNewQuoteButton();
        WebElement dialog = DriverManager.getWait()
                .until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[@role='dialog']")));

        String over200Author = "A".repeat(201);
        List<WebElement> inputs = dialog.findElements(By.xpath(".//input[@type='text'] | .//textarea"));
        Assert.assertTrue(inputs.size() >= 2, "Modalda sitat və müəllif sahələri tapılmadı");

        inputs.get(0).clear();
        inputs.get(0).sendKeys("Sınaq sitat mətni 201 simvolluq müəllif üçün.");
        inputs.get(1).clear();
        inputs.get(1).sendKeys(over200Author);

        List<WebElement> submitBtns = dialog.findElements(
                By.xpath(".//button[contains(.,'Yarat') or contains(.,'Yarad') or @type='submit']")
        );
        if (!submitBtns.isEmpty() && submitBtns.get(0).isEnabled()) {
            submitBtns.get(0).click();
        }

        waitForNotLoading();
        int afterRows = countRows("//table//tbody//tr");
        Assert.assertEquals(afterRows, initialRows, "201 simvolluq müəllif ilə sitat əlavə olunmamalı idi");
    }

    @Test(groups = {"smoke", "quotes"})
    public void tc17_quoteStatusesDisplayedInTable() {
        log.info("tc17 icra olunur: Sitat cədvəlində status dəyərlərinin görünməsi");
        openQuotesReady();
        String tableText = DriverManager.getWait()
                .until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//table")))
                .getText();
        Assert.assertTrue(
                tableText.contains("Aktiv") || tableText.contains("Deaktiv"),
                "Cədvəldə Aktiv/Deaktiv status mətni görünmədi"
        );
    }

    @Test(groups = {"regression", "quotes"})
    public void tc18_searchWithoutTypeFilter() {
        log.info("tc18 icra olunur: Axtarış növü seçilmədən söz üzrə axtarış");
        openQuotesReady();
        List<WebElement> searchInputs = driver().findElements(
                By.xpath("//input[@type='search' or @type='text' or contains(@placeholder,'Axtar')]")
        );
        Assert.assertFalse(searchInputs.isEmpty(), "Axtarış sahəsi tapılmadı");

        searchInputs.get(0).clear();
        searchInputs.get(0).sendKeys("Aktiv" + Keys.ENTER);
        waitForNotLoading();
        WebElement table = DriverManager.getWait()
                .until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//table")));
        Assert.assertTrue(table.isDisplayed(), "Axtarışdan sonra sitat cədvəli görünməlidir");
    }

    @Test(groups = {"smoke", "quotes"})
    public void tc19_dashboardQuotesBlockPresent() {
        log.info("tc19 icra olunur: Sitatlar bölməsinin mövcudluğu");
        openQuotesReady();
        String bodyText = driver().findElement(By.tagName("body")).getText();
        Assert.assertTrue(
                bodyText.contains("Dahilərdən sitatlar") || bodyText.toLowerCase(Locale.ROOT).contains("sitat"),
                "Sitatlar bölməsinin başlığı/mətni səhifədə görünmədi"
        );
        Assert.assertTrue(countRows("//table//tbody//tr") >= 1, "Sitatlar cədvəlində ən azı bir sətir olmalıdır");
    }

    @Test(groups = {"regression", "faq"})
    public void tc20_blankFaqNotCreated() {
        log.info("tc20 icra olunur: Boş/boşluq sual və cavabla FAQ yaradılmaması");
        openHomeFaqReady();
        int initialRows = countRows("//table//tbody//tr");

        clickNewFaqButton();
        WebElement dialog = DriverManager.getWait()
                .until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[@role='dialog']")));
        List<WebElement> fields = dialog.findElements(By.xpath(".//input[@type='text'] | .//textarea"));
        if (!fields.isEmpty()) {
            fields.get(0).clear();
            fields.get(0).sendKeys("   ");
        }
        if (fields.size() > 1) {
            fields.get(1).clear();
            fields.get(1).sendKeys("   ");
        }

        List<WebElement> saveBtns = dialog.findElements(
                By.xpath(".//button[contains(.,'Yarat') or contains(.,'Yarad') or @type='submit']")
        );
        if (!saveBtns.isEmpty() && saveBtns.get(0).isEnabled()) {
            saveBtns.get(0).click();
        }

        waitForNotLoading();
        int afterRows = countRows("//table//tbody//tr");
        Assert.assertEquals(afterRows, initialRows, "Boş/boşluq FAQ elementi yaranmamalı idi");
    }

    @Test(groups = {"regression", "faq"})
    public void tc21_questionOver600CharsNotSaved() {
        log.info("tc21 icra olunur: 600 simvoldan uzun FAQ sualının saxlanmaması");
        openHomeFaqReady();
        int initialRows = countRows("//table//tbody//tr");

        clickNewFaqButton();
        WebElement dialog = DriverManager.getWait()
                .until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[@role='dialog']")));
        List<WebElement> fields = dialog.findElements(By.xpath(".//input[@type='text'] | .//textarea"));
        Assert.assertTrue(fields.size() >= 2, "FAQ modalında sual və cavab sahələri tapılmadı");

        fields.get(0).clear();
        fields.get(0).sendKeys("S".repeat(601));
        fields.get(1).clear();
        fields.get(1).sendKeys("Qısa cavab mətni");

        List<WebElement> saveBtns = dialog.findElements(
                By.xpath(".//button[contains(.,'Yarat') or contains(.,'Yarad') or @type='submit']")
        );
        if (!saveBtns.isEmpty() && saveBtns.get(0).isEnabled()) {
            saveBtns.get(0).click();
        }

        waitForNotLoading();
        int afterRows = countRows("//table//tbody//tr");
        Assert.assertEquals(afterRows, initialRows, "601 simvolluq sual əlavə olunmamalı idi");
    }

    @Test(groups = {"smoke", "faq"})
    public void tc22_faqTableRowsVisible() {
        log.info("tc22 icra olunur: FAQ cədvəlində başlıq və sətirlərin görünməsi");
        openHomeFaqReady();
        String bodyText = driver().findElement(By.tagName("body")).getText();
        Assert.assertTrue(
                bodyText.contains("Ana səhifə")
                        || bodyText.toLowerCase(Locale.ROOT).contains("tez-tez verilən suallar")
                        || bodyText.toLowerCase(Locale.ROOT).contains("element"),
                "FAQ bölməsinin başlıq mətni görünmədi"
        );
        Assert.assertTrue(countRows("//table//tbody//tr") >= 1, "FAQ cədvəlində ən azı bir sətir görünməlidir");
    }

    @Test(groups = {"regression", "faq"})
    public void tc23_faqEditModalOpens() {
        log.info("tc23 icra olunur: FAQ redaktə modalının açılması");
        openHomeFaqReady();
        List<WebElement> editBtns = driver().findElements(
                By.cssSelector("table tbody tr:first-child button.admin-list-action-btn--edit, table tbody tr:first-child button[title='Redaktə']")
        );
        if (editBtns.isEmpty()) {
            editBtns = driver().findElements(By.xpath("//table//tbody//tr[1]//button[1]"));
        }
        Assert.assertFalse(editBtns.isEmpty(), "FAQ redaktə düyməsi tapılmadı");
        editBtns.get(0).click();

        WebElement dialog = DriverManager.getWait()
                .until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[@role='dialog']")));
        Assert.assertTrue(dialog.isDisplayed(), "FAQ redaktə modalı açılmalıdır");
    }

    @Test(groups = {"regression", "faq"})
    public void tc24_faqDeleteConfirmAndCancel() {
        log.info("tc24 icra olunur: FAQ silmə təsdiqi və Ləğv et axını");
        openHomeFaqReady();
        int initialRows = countRows("//table//tbody//tr");
        Assert.assertTrue(initialRows >= 1, "Silməni yoxlamaq üçün ən azı 1 FAQ sətri olmalıdır");

        List<WebElement> deleteBtns = driver().findElements(
                By.cssSelector("table tbody tr:first-child button.admin-list-action-btn--delete, table tbody tr:first-child button[title='Sil']")
        );
        if (deleteBtns.isEmpty()) {
            deleteBtns = driver().findElements(By.xpath("//table//tbody//tr[1]//button[last()]"));
        }
        Assert.assertFalse(deleteBtns.isEmpty(), "FAQ sil düyməsi tapılmadı");
        deleteBtns.get(0).click();

        WebElement dialog = DriverManager.getWait()
                .until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[@role='dialog']")));
        String dialogTextLower = dialog.getText().toLowerCase(Locale.ROOT);
        Assert.assertTrue(
                dialogTextLower.contains("silmək istədiyinizə əminsiniz") || dialogTextLower.contains("əminsiniz"),
                "Təsdiq dialoqunda gözlənilən mətn görünmədi: " + dialog.getText()
        );

        List<WebElement> cancelBtns = dialog.findElements(
                By.xpath(".//button[contains(.,'Ləğv et') or contains(.,'Ləğv') or contains(.,'İmtina') or contains(.,'Bağla')]")
        );
        Assert.assertFalse(cancelBtns.isEmpty(), "Ləğv et düyməsi tapılmadı");
        cancelBtns.get(0).click();
        DriverManager.getWait().until(ExpectedConditions.invisibilityOf(dialog));

        Assert.assertEquals(countRows("//table//tbody//tr"), initialRows, "Ləğv edildikdən sonra sətir sayı dəyişməməlidir");
    }

    @Test(groups = {"smoke", "faq"})
    public void tc25_faqSectionVisibleOnHomePageWithoutLogin() {
        log.info("tc25 icra olunur: Giriş etmədən ana səhifədə FAQ bölməsinin görünməsi");
        driver().get(BASE_URL);
        waitForDocumentReady();
        waitForNotLoading();

        DriverManager.getWait().until(d ->
                !d.findElements(By.xpath("//*[contains(.,'Tez-tez verilən suallar') or contains(.,'Parabola nədir?')]")).isEmpty()
        );

        String normalizedText = ((JavascriptExecutor) driver())
                .executeScript("return document.body.innerText || '';")
                .toString()
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", " ")
                .replace('—', '-')
                .replace('–', '-');

        boolean isFaqVisible = normalizedText.contains("tez-tez verilən suallar")
                || normalizedText.contains("parabola nədir?")
                || normalizedText.contains("faq");

        Assert.assertTrue(
                isFaqVisible,
                "Giriş etmədən ana səhifədə «Tez-tez verilən suallar» bölməsi görünmədi. URL: " + driver().getCurrentUrl()
        );
    }

    // --- Köməkçi metodlar ---

    private void openQuotesReady() {
        loginIfNeeded(QUOTES_URL);
        if (!driver().getCurrentUrl().contains("section=quotes")) {
            driver().get(QUOTES_URL);
            waitForDocumentReady();
        }
        waitForNotLoading();
        try {
            DriverManager.getWait().until(d -> !d.findElements(By.xpath("//table//tbody//tr")).isEmpty());
        } catch (TimeoutException e) {
            log.error("Quotes cədvəli yüklənmədi. URL: {} | Body: {}",
                    driver().getCurrentUrl(), bodySnippet());
            throw e;
        }
    }

    private void openHomeFaqReady() {
        loginIfNeeded(HOME_FAQ_URL);
        if (!driver().getCurrentUrl().contains("section=home-faq")) {
            driver().get(HOME_FAQ_URL);
            waitForDocumentReady();
        }
        waitForNotLoading();
        try {
            DriverManager.getWait().until(d -> !d.findElements(By.xpath("//table//tbody//tr")).isEmpty());
        } catch (TimeoutException e) {
            log.error("Home FAQ cədvəli yüklənmədi. URL: {} | Body: {}",
                    driver().getCurrentUrl(), bodySnippet());
            throw e;
        }
    }

    private void loginIfNeeded(String targetUrl) {
        driver().get(targetUrl);
        waitForDocumentReady();

        List<WebElement> passwordInputs = driver().findElements(By.id("login-password"));
        if (passwordInputs.isEmpty()) {
            passwordInputs = driver().findElements(By.xpath("//input[@type='password']"));
        }

        if (!passwordInputs.isEmpty()) {
            log.info("Login tələb olunur, {} ünvanına daxil olunur", targetUrl);

            List<WebElement> emailInputs = driver().findElements(By.id("login-email"));
            if (emailInputs.isEmpty()) {
                emailInputs = driver().findElements(By.xpath("//input[@type='email' or @name='email' or @type='text']"));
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

            List<WebElement> submitBtns = driver().findElements(
                    By.cssSelector("button.btn-submit, button[type='submit']")
            );
            if (submitBtns.isEmpty()) {
                submitBtns = driver().findElements(
                        By.xpath("//button[contains(.,'Daxil ol') or contains(.,'Giriş') or contains(.,'Login')]")
                );
            }

            if (!submitBtns.isEmpty()) {
                WebElement submit = DriverManager.getWait()
                        .until(ExpectedConditions.elementToBeClickable(submitBtns.get(0)));
                submit.click();
            } else {
                passwordInput.sendKeys(Keys.ENTER);
            }

            try {
                DriverManager.getWait().until(d ->
                        d.findElements(By.xpath("//input[@type='password']")).isEmpty()
                                || !d.getCurrentUrl().toLowerCase(Locale.ROOT).contains("login"));
            } catch (TimeoutException ignored) {
                log.warn("Login sonrası yönləndirmə gecikdi, birbaşa hədəf URL-ə gedilir: {}", targetUrl);
            }

            driver().get(targetUrl);
            waitForDocumentReady();
            waitForNotLoading();
        }
    }

    private String bodySnippet() {
        try {
            String txt = driver().findElement(By.tagName("body")).getText().replaceAll("\\s+", " ").trim();
            return txt.length() > 200 ? txt.substring(0, 200) : txt;
        } catch (Exception ex) {
            return "oxuna bilmədi";
        }
    }

    private void clickNewQuoteButton() {
        WebElement btn = DriverManager.getWait().until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(@class,'_createBtn') or contains(.,'Yeni sitat') or contains(.,'Yeni')]")
        ));
        btn.click();
    }

    private void clickNewFaqButton() {
        WebElement btn = DriverManager.getWait().until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(@class,'_createBtn') or contains(.,'Yeni sual') or contains(.,'Yeni')]")
        ));
        btn.click();
    }

    private int countRows(String xpath) {
        return driver().findElements(By.xpath(xpath)).size();
    }

    private void waitForNotLoading() {
        DriverManager.getWait().until(d -> {
            String txt = d.findElement(By.tagName("body")).getText();
            return txt != null && !txt.trim().isEmpty() && !txt.contains("Yüklənir");
        });
    }

    private void waitForDocumentReady() {
        DriverManager.getWait().until(d ->
                "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
    }
}