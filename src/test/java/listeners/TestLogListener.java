package listeners;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.util.Arrays;

public class TestLogListener implements ITestListener {

    private static final Logger log = LogManager.getLogger(TestLogListener.class);

    @Override
    public void onStart(ITestContext context) {
        String suiteName = context != null ? context.getName() : "UnknownSuite";
        log.info("=== SUITE BAŞLADI: {} ===", suiteName);
    }

    @Override
    public void onTestStart(ITestResult result) {
        log.info("TEST BAŞLADI: {} | Qruplar: {}",
                methodName(result),
                Arrays.toString(groups(result)));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        long durationMs = 0L;
        if (result != null) {
            durationMs = Math.max(0L, result.getEndMillis() - result.getStartMillis());
        }
        log.info("TEST KEÇDİ (PASS): {} ({} ms)",
                methodName(result),
                durationMs);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        Throwable throwable = result != null ? result.getThrowable() : null;
        log.error("TEST UĞURSUZ OLDU (FAIL): {}",
                methodName(result),
                throwable);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("TEST BURAXILDI (SKIP): {}",
                methodName(result));
    }

    @Override
    public void onFinish(ITestContext context) {
        if (context == null) {
            log.info("=== SUITE BİTDİ: UnknownSuite ===");
            return;
        }
        log.info("=== SUITE BİTDİ: {} | Keçən: {} | Uğursuz: {} | Buraxılan: {} ===",
                context.getName(),
                context.getPassedTests().size(),
                context.getFailedTests().size(),
                context.getSkippedTests().size());
    }

    private String methodName(ITestResult result) {
        if (result != null && result.getMethod() != null) {
            return result.getMethod().getMethodName();
        }
        return "unknownMethod";
    }

    private String[] groups(ITestResult result) {
        if (result != null && result.getMethod() != null && result.getMethod().getGroups() != null) {
            return result.getMethod().getGroups();
        }
        return new String[0];
    }
}