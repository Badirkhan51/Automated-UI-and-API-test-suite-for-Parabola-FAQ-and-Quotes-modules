package utils;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ExecutionLogger {

    private static final String LOG_DIR = "target/logs";
    private static final String LOG_FILE = LOG_DIR + "/test-execution.log";
    private static final Object LOCK = new Object();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    public static void log(String level, String message) {
        String line = String.format("[%s] [%s] [Thread-%d] %s",
                LocalDateTime.now().format(FMT),
                level,
                Thread.currentThread().getId(),
                message);

        synchronized (LOCK) {
            System.out.println(line);
            try {
                File dir = new File(LOG_DIR);
                if (!dir.exists()) {
                    dir.mkdirs();
                }
                try (BufferedWriter writer = new BufferedWriter(new FileWriter(LOG_FILE, true))) {
                    writer.write(line);
                    writer.newLine();
                }
            } catch (IOException e) {
                System.err.println("Log faylına yazılarkən xəta: " + e.getMessage());
            }
        }
    }
}