package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import utilities.Driver;

public class HomePageTest extends BaseTest {

    @Test
    public void verifyHomePageOpens() {
        String currentUrl = Driver.getDriver().getCurrentUrl();
        System.out.println("Açılan URL: " + currentUrl);
        Assert.assertTrue(currentUrl.contains("parabola.az"), "URL parabola.az ehtiva etmir!");
    }
}