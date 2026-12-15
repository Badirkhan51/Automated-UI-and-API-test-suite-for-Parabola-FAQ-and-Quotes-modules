package tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.Test;
import utilities.Driver;

public class HomePageTest extends BaseTest {

    @Test(groups = {"smoke", "ui"})
    public void verifyHomePageOpens() {
        WebDriver driver = Driver.getDriver();
        Assert.assertNotNull(driver, "WebDriver obyekti null olmamalıdır");

        String currentUrl = driver.getCurrentUrl();
        Assert.assertNotNull(currentUrl, "Cari URL null olmamalıdır");
        Assert.assertFalse(currentUrl.isBlank(), "Cari URL boş olmamalıdır");
        Assert.assertTrue(
                currentUrl.contains("parabola.az"),
                "URL 'parabola.az' ehtiva etmədi. Faktiki URL: " + currentUrl
        );

        String bodyText = driver.findElement(By.tagName("body")).getText();
        Assert.assertNotNull(bodyText, "Səhifə mətni null olmamalıdır");
        Assert.assertFalse(bodyText.trim().isEmpty(), "Ana səhifənin məzmunu boş olmamalıdır");
    }
}