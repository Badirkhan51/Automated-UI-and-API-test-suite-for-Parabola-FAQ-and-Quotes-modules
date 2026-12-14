package base;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import utils.ExecutionLogger;

import java.lang.reflect.Method;

public abstract class BaseHybridTest extends AbstractTestNGCucumberTests {

    private static final ThreadLocal<String> CURRENT_SCENARIO = new ThreadLocal<>();

    protected void setCurrentScenario(String name) {
        CURRENT_SCENARIO.set(name);
        ExecutionLogger.log("INFO", "Ssenari başladıldı: " + name);
    }

    protected String getCurrentScenario() {
        return CURRENT_SCENARIO.get();
    }

    @BeforeMethod(alwaysRun = true)
    public void beforeTestMethod(Method method) {
        ExecutionLogger.log("INFO", "Test metodu işə düşür: " + method.getName());
    }

    @AfterMethod(alwaysRun = true)
    public void afterTestMethod(ITestResult result) {
        String status;
        switch (result.getStatus()) {
            case ITestResult.SUCCESS:
                status = "PASSED";
                break;
            case ITestResult.FAILURE:
                status = "FAILED";
                break;
            case ITestResult.SKIP:
                status = "SKIPPED";
                break;
            default:
                status = "UNKNOWN";
        }
        ExecutionLogger.log("RESULT", "Metod: " + result.getMethod().getMethodName() + " | Status: " + status);
        CURRENT_SCENARIO.remove();
    }
}