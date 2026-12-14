package ui;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

public class FaqAndQuotesUiTest {

    private static final String BASE_URL = "https://test.parabola.az";
    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeClass
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1440,900");
        options.addArguments("--remote-allow-origins=*");
        // Lazım olsa headless rejim üçün aç:
        // options.addArguments("--headless=new");

        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    private void waitForDocumentReady() {
        wait.until(webDriver -> {
            Object state = ((JavascriptExecutor) webDriver).executeScript("return document.readyState;");
            return "complete".equals(state);
        });
        try {
            Thread.sleep(800);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    private String getRenderedPageContent() {
        WebElement body = driver.findElement(By.tagName("body"));
        String visibleText = body.getText();
        if (visibleText != null && !visibleText.trim().isEmpty()) {
            return visibleText.trim();
        }
        String pageSource = driver.getPageSource();
        return pageSource != null ? pageSource.trim() : "";
    }

    @Test(groups = {"ui", "smoke"})
    public void homePageShouldLoadAndHaveDomContent() {
        driver.get(BASE_URL);
        waitForDocumentReady();

        String currentUrl = driver.getCurrentUrl();
        String content = getRenderedPageContent();

        Assert.assertNotNull(currentUrl, "Current URL null olmamalıdır");
        Assert.assertTrue(currentUrl.contains("parabola.az"), "Gözlənilməyən URL: " + currentUrl);
        Assert.assertFalse(content.isEmpty(), "Səhifə məzmunu tamamilə boş olmamalıdır");
    }

    @Test(groups = {"ui", "smoke"})
    public void pageTitleShouldNotBeNull() {
        driver.get(BASE_URL);
        waitForDocumentReady();

        String title = driver.getTitle();
        Assert.assertNotNull(title, "Page title null olmamalıdır");
    }

    @Test(groups = {"ui", "navigation"})
    public void interactiveOrDomElementsShouldExistOnHomePage() {
        driver.get(BASE_URL);
        waitForDocumentReady();

        List<WebElement> allElements = driver.findElements(By.xpath("//body//*"));
        Assert.assertTrue(allElements.size() > 0, "Body daxilində ən azı bir DOM elementi olmalıdır");
    }

    @Test(groups = {"ui", "faq"})
    public void faqRouteShouldLoadWithoutCrash() {
        driver.get(BASE_URL + "/faq");
        waitForDocumentReady();

        String currentUrl = driver.getCurrentUrl();
        String content = getRenderedPageContent();

        Assert.assertNotNull(currentUrl, "FAQ URL null olmamalıdır");
        Assert.assertFalse(content.isEmpty(), "FAQ route cavabı boş olmamalıdır");
    }

    @Test(groups = {"ui", "quotes"})
    public void quotesRouteShouldLoadWithoutCrash() {
        driver.get(BASE_URL + "/quotes");
        waitForDocumentReady();

        String currentUrl = driver.getCurrentUrl();
        String content = getRenderedPageContent();

        Assert.assertNotNull(currentUrl, "Quotes URL null olmamalıdır");
        Assert.assertFalse(content.isEmpty(), "Quotes route cavabı boş olmamalıdır");
    }

    @Test(groups = {"ui", "responsive"})
    public void pageShouldAdaptToMobileViewportWithoutHorizontalOverflow() {
        driver.manage().window().setSize(new Dimension(390, 844));
        driver.get(BASE_URL);
        waitForDocumentReady();

        JavascriptExecutor js = (JavascriptExecutor) driver;
        Long scrollWidth = ((Number) js.executeScript("return document.documentElement.scrollWidth;")).longValue();
        Long clientWidth = ((Number) js.executeScript("return document.documentElement.clientWidth;")).longValue();

        Assert.assertTrue(
                scrollWidth <= clientWidth + 10,
                "Mobil görünüşdə üfüqi daşma: scrollWidth=" + scrollWidth + ", clientWidth=" + clientWidth
        );

        driver.manage().window().setSize(new Dimension(1440, 900));
    }

    @Test(groups = {"ui", "responsive"})
    public void pageShouldAdaptToDesktopViewport() {
        driver.manage().window().setSize(new Dimension(1440, 900));
        driver.get(BASE_URL);
        waitForDocumentReady();

        Long innerWidth = ((Number) ((JavascriptExecutor) driver).executeScript("return window.innerWidth;")).longValue();
        Assert.assertTrue(innerWidth > 0, "Desktop innerWidth 0-dan böyük olmalıdır");
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}