package hooks;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

public class Hooks {

    private static final String LOG_FILE = "target/parabola-test-execution.log";

    @Before
    public void beforeScenario(Scenario scenario) {
        String name = scenario != null ? scenario.getName() : "unknown";
        String tags = scenario != null ? String.valueOf(scenario.getSourceTagNames()) : "[]";
        writeLog("START | Scenario: " + name + " | Tags: " + tags);
    }

    @After
    public void afterScenario(Scenario scenario) {
        String name = scenario != null ? scenario.getName() : "unknown";
        String status = (scenario != null && scenario.isFailed()) ? "FAILED" : "PASSED";
        writeLog("END   | Scenario: " + name + " | Status: " + status);
    }

    private synchronized void writeLog(String message) {
        try {
            File file = new File(LOG_FILE);
            File parentDir = file.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }
            try (PrintWriter out = new PrintWriter(
                    new OutputStreamWriter(new FileOutputStream(file, true), StandardCharsets.UTF_8))) {
                out.println(LocalDateTime.now() + " [" + Thread.currentThread().getName() + "] " + message);
            }
        } catch (Exception e) {
            System.err.println("Cucumber hook log yazılarkən xəta baş verdi: " + e.getMessage());
        }
    }
}