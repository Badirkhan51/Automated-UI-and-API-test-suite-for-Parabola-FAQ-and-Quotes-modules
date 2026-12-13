package hooks;

import io.cucumber.java.*;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDateTime;

public class Hooks {
    private static final String LOG_FILE = "target/parabola-test-execution.log";

    @Before
    public void beforeScenario(Scenario scenario) {
        writeLog("START | Scenario: " + scenario.getName() + " | Tags: " + scenario.getSourceTagNames());
    }

    @After
    public void afterScenario(Scenario scenario) {
        String status = scenario.isFailed() ? "FAILED" : "PASSED";
        writeLog("END   | Scenario: " + scenario.getName() + " | Status: " + status);
    }

    private synchronized void writeLog(String message) {
        try {
            File file = new File(LOG_FILE);
            file.getParentFile().mkdirs();
            try (PrintWriter out = new PrintWriter(new FileWriter(file, true))) {
                out.println(LocalDateTime.now() + " [" + Thread.currentThread().getName() + "] " + message);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}