import java.io.*;
import java.time.*;
import java.time.format.*;

public class ProxyLogger {

    private static final String LOG_FILE = "proxy.log";
    private static final DateTimeFormatter formatter = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static synchronized void log(String status, String url) {
        String timestamp = LocalDateTime.now().format(formatter);
        String threadName = Thread.currentThread().getName();
        String logLine = "[" + timestamp + "] [" + threadName + "] " + status + " " + url;

        System.out.println(logLine);

        // Also write to file
        try (FileWriter fw = new FileWriter(LOG_FILE, true)) {
            fw.write(logLine + "\n");
        } catch (IOException e) {
            System.out.println("Failed to write log: " + e.getMessage());
        }
    }
}