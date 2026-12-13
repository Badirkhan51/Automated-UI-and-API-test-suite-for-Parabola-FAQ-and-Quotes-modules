package tests;

import config.ConfigReader;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import utilities.Driver;

public class BaseTest {

    @BeforeMethod
    public void setUp() {
        Driver.getDriver().get(ConfigReader.get("ui.url"));
    }

    @AfterMethod
    public void tearDown() {
        Driver.closeDriver();
    }
}
