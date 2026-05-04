package day13.javafx.customer_bank_relationship_system_ui.util;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Simple file-based logger for all bank operations.
 */
public class BankLogger {

    private static final String LOG_FILE = "bank_log.txt";
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private BankLogger() {}

    public static void log(String level, String message) {
        String entry = "[" + LocalDateTime.now().format(FMT) + "] [" + level + "] " + message;
        System.out.println(entry);
        try (PrintWriter pw = new PrintWriter(new FileWriter(LOG_FILE, true))) {
            pw.println(entry);
        } catch (IOException e) {
            System.err.println("Logger error: " + e.getMessage());
        }
    }

    public static void info(String message)  { log("INFO",  message); }
    public static void warn(String message)  { log("WARN",  message); }
    public static void error(String message) { log("ERROR", message); }
}
