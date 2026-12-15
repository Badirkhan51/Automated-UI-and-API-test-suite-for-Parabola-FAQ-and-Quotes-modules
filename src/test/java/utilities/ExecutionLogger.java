package utils;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class ExecutionLogger {

    private static final String LOG_DIR = "target/logs";
    private static final String LOG_FILE = LOG_DIR + "/test-execution.log";
    private static final Object LOCK = new Object();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    private ExecutionLogger() {
    }

    public static void log(String level, String message) {
        String safeLevel = (level == null || level.isBlank()) ? "INFO" : level.trim();
        String safeMessage = message != null ? message : "";

        String line = String.format("[%s] [%s] [Thread-%d] %s",
                LocalDateTime.now().format(FMT),
                safeLevel,
                Thread.currentThread().getId(),
                safeMessage);

        synchronized (LOCK) {
            System.out.println(line);
            try {
                File dir = new File(LOG_DIR);
                if (!dir.exists()) {
                    dir.mkdirs();
                }
                try (BufferedWriter writer = new BufferedWriter(
                        new OutputStreamWriter(new FileOutputStream(LOG_FILE, true), StandardCharsets.UTF_8))) {
                    writer.write(line);
                    writer.newLine();
                }
            } catch (IOException e) {
                System.err.println("Log faylına yazılarkən xəta: " + e.getMessage());
            }
        }
    }
}