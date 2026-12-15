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
        if (name != null && !name.isBlank()) {
            CURRENT_SCENARIO.set(name);
            ExecutionLogger.log("INFO", "Ssenari başladıldı: " + name);
        }
    }

    protected String getCurrentScenario() {
        return CURRENT_SCENARIO.get();
    }

    protected void clearCurrentScenario() {
        CURRENT_SCENARIO.remove();
    }

    @BeforeMethod(alwaysRun = true)
    public void beforeTestMethod(Method method) {
        String methodName = method != null ? method.getName() : "unnamedMethod";
        String scenario = getCurrentScenario();
        if (scenario != null) {
            ExecutionLogger.log("INFO", "Test metodu işə düşür: " + methodName + " | Ssenari: " + scenario);
        } else {
            ExecutionLogger.log("INFO", "Test metodu işə düşür: " + methodName);
        }
    }

    @AfterMethod(alwaysRun = true)
    public void afterTestMethod(ITestResult result) {
        try {
            if (result == null) {
                ExecutionLogger.log("RESULT", "Metod: unknown | Status: UNKNOWN");
                return;
            }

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

            String methodName = result.getMethod() != null
                    ? result.getMethod().getMethodName()
                    : "unknownMethod";
            String scenario = getCurrentScenario();
            String logMessage = scenario != null
                    ? "Metod: " + methodName + " | Ssenari: " + scenario + " | Status: " + status
                    : "Metod: " + methodName + " | Status: " + status;

            ExecutionLogger.log("RESULT", logMessage);
        } finally {
            CURRENT_SCENARIO.remove();
        }
    }
}