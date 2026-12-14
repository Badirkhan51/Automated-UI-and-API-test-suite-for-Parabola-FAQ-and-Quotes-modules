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
        log.info("=== SUITE BAŞLADI: {} ===", context.getName());
    }

    @Override
    public void onTestStart(ITestResult result) {
        log.info("TEST BAŞLADI: {} | Qruplar: {}",
                result.getMethod().getMethodName(),
                Arrays.toString(result.getMethod().getGroups()));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        log.info("TEST KEÇDİ (PASS): {} ({} ms)",
                result.getMethod().getMethodName(),
                result.getEndMillis() - result.getStartMillis());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        log.error("TEST UĞURSUZ OLDU (FAIL): {}",
                result.getMethod().getMethodName(),
                result.getThrowable());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("TEST BURAXILDI (SKIP): {}", result.getMethod().getMethodName());
    }

    @Override
    public void onFinish(ITestContext context) {
        log.info("=== SUITE BİTDİ: {} | Keçən: {} | Uğursuz: {} | Buraxılan: {} ===",
                context.getName(),
                context.getPassedTests().size(),
                context.getFailedTests().size(),
                context.getSkippedTests().size());
    }
}