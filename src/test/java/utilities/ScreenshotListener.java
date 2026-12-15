package utilities;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ScreenshotListener implements ITestListener {

    private static final String SCREENSHOT_DIR = System.getProperty(
            "parabola.screenshot.dir",
            "target/screenshots"
    );
    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    @Override
    public void onTestFailure(ITestResult result) {
        if (result == null) {
            return;
        }

        WebDriver driver = extractDriver(result);
        if (driver instanceof TakesScreenshot) {
            TakesScreenshot takesScreenshot = (TakesScreenshot) driver;
            try {
                Path dirPath = Paths.get(SCREENSHOT_DIR);
                Files.createDirectories(dirPath);

                String rawName = result.getName() != null ? result.getName() : "unknown_test";
                String safeName = rawName.replaceAll("[^a-zA-Z0-9._-]", "_");
                String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
                String fileName = safeName + "_" + timestamp + ".png";
                Path destination = dirPath.resolve(fileName);

                File srcFile = takesScreenshot.getScreenshotAs(OutputType.FILE);
                if (srcFile != null && srcFile.exists()) {
                    Files.copy(srcFile.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
                }
            } catch (IOException | RuntimeException e) {
                System.err.println("Ekran görüntüsü saxlanarkən xəta baş verdi: " + e.getMessage());
            }
        }
    }

    private WebDriver extractDriver(ITestResult result) {
        Object instance = result.getInstance();
        if (instance != null) {
            Class<?> clazz = instance.getClass();
            while (clazz != null) {
                for (Field field : clazz.getDeclaredFields()) {
                    if (WebDriver.class.isAssignableFrom(field.getType())) {
                        try {
                            field.setAccessible(true);
                            Object value = field.get(instance);
                            if (value instanceof WebDriver) {
                                return (WebDriver) value;
                            }
                        } catch (IllegalAccessException ignored) {
                            // Əlçatan olmayan sahə buraxılır
                        }
                    }
                }
                clazz = clazz.getSuperclass();
            }
        }

        WebDriver managedDriver = DriverManager.getDriver();
        if (managedDriver != null) {
            return managedDriver;
        }

        return Driver.getDriver();
    }

    @Override
    public void onStart(ITestContext context) {
    }

    @Override
    public void onFinish(ITestContext context) {
    }

    @Override
    public void onTestStart(ITestResult result) {
    }

    @Override
    public void onTestSuccess(ITestResult result) {
    }

    @Override
    public void onTestSkipped(ITestResult result) {
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
    }

    @Override
    public void onTestFailedWithTimeout(ITestResult result) {
        onTestFailure(result);
    }
}