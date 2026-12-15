package utilities;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.safari.SafariDriver;

import java.time.Duration;
import java.util.Locale;

public class Driver {

    private static final ThreadLocal<WebDriver> DRIVER_POOL = new ThreadLocal<>();

    private Driver() {
    }

    public static WebDriver getDriver() {
        WebDriver current = DRIVER_POOL.get();
        if (current == null) {
            String browser = System.getProperty(
                    "browser",
                    System.getenv().getOrDefault("BROWSER", "safari")
            ).trim().toLowerCase(Locale.ROOT);

            switch (browser) {
                case "chrome":
                    ChromeOptions chromeOptions = new ChromeOptions();
                    if (Boolean.parseBoolean(System.getProperty("headless", "false"))) {
                        chromeOptions.addArguments("--headless=new");
                    }
                    current = new ChromeDriver(chromeOptions);
                    break;
                case "firefox":
                    current = new FirefoxDriver();
                    break;
                case "safari":
                default:
                    current = new SafariDriver();
                    break;
            }

            try {
                current.manage().window().maximize();
            } catch (Exception ignored) {
                // Bəzi brauzer/əməliyyat sistemi kombinasiyalarında maximize dəstəklənməyə bilər
            }
            current.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            DRIVER_POOL.set(current);
        }
        return current;
    }

    public static void closeDriver() {
        WebDriver current = DRIVER_POOL.get();
        if (current != null) {
            try {
                current.quit();
            } finally {
                DRIVER_POOL.remove();
            }
        }
    }
}