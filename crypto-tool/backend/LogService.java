import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;

public class LogService {
    private static final String LOG_FILE = "crypto_logs.txt";

    public static synchronized void log(String type, String input, String output) {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(LOG_FILE, true))) {
            String line = LocalDateTime.now() + " | " + type +
                    " | input=\"" + input + "\" | output=\"" + output + "\"";
            w.write(line);
            w.newLine();
        } catch (IOException e) {
            System.out.println("Failed to write log: " + e.getMessage());
        }
    }
}
