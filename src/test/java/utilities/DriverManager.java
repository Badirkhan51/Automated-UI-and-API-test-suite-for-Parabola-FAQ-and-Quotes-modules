package utilities;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class DriverManager {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
    private static final ThreadLocal<WebDriverWait> WAIT = new ThreadLocal<>();

    private DriverManager() {
    }

    public static void initDriver(int waitSeconds) {
        WebDriver webDriver = new ChromeDriver();
        webDriver.manage().window().maximize();
        DRIVER.set(webDriver);
        WAIT.set(new WebDriverWait(webDriver, Duration.ofSeconds(waitSeconds)));
    }

    public static WebDriver getDriver() {
        return DRIVER.get();
    }

    public static WebDriverWait getWait() {
        return WAIT.get();
    }

    public static void quitDriver() {
        WebDriver webDriver = DRIVER.get();
        if (webDriver != null) {
            webDriver.quit();
        }
        DRIVER.remove();
        WAIT.remove();
    }
}