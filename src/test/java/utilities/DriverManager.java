package utilities;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.safari.SafariDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Locale;

public class DriverManager {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
    private static final ThreadLocal<WebDriverWait> WAIT = new ThreadLocal<>();

    private DriverManager() {
    }

    public static void initDriver(int waitSeconds) {
        if (DRIVER.get() != null) {
            quitDriver();
        }

        int safeWaitSeconds = waitSeconds > 0 ? waitSeconds : 15;
        String browser = System.getProperty(
                "browser",
                System.getenv().getOrDefault("BROWSER", "chrome")
        ).trim().toLowerCase(Locale.ROOT);

        WebDriver webDriver;
        switch (browser) {
            case "safari":
                webDriver = new SafariDriver();
                break;
            case "firefox":
                webDriver = new FirefoxDriver();
                break;
            case "chrome":
            default:
                ChromeOptions options = new ChromeOptions();
                if (Boolean.parseBoolean(System.getProperty("headless", "false"))) {
                    options.addArguments("--headless=new");
                }
                webDriver = new ChromeDriver(options);
                break;
        }

        try {
            webDriver.manage().window().maximize();
        } catch (Exception ignored) {
            // Bəzi mühitlərdə maximize dəstəklənməyə bilər
        }

        DRIVER.set(webDriver);
        WAIT.set(new WebDriverWait(webDriver, Duration.ofSeconds(safeWaitSeconds)));
    }

    public static WebDriver getDriver() {
        return DRIVER.get();
    }

    public static WebDriverWait getWait() {
        WebDriverWait currentWait = WAIT.get();
        if (currentWait == null && DRIVER.get() != null) {
            currentWait = new WebDriverWait(DRIVER.get(), Duration.ofSeconds(15));
            WAIT.set(currentWait);
        }
        return currentWait;
    }

    public static void quitDriver() {
        WebDriver webDriver = DRIVER.get();
        try {
            if (webDriver != null) {
                webDriver.quit();
            }
        } finally {
            DRIVER.remove();
            WAIT.remove();
        }
    }
}