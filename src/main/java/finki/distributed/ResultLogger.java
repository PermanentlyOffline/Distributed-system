package finki.distributed;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.nio.file.StandardOpenOption;

public class ResultLogger {
    private final ObjectMapper mapper = new ObjectMapper();

    public ResultLogger() {
        // Create logs directory if it doesn't exist
        try {
            Files.createDirectories(Paths.get("logs"));
        } catch (Exception e) {
            System.err.println("Cannot create logs directory: " + e.getMessage());
        }
    }

    public void logResult(ResultMessage result) {
        try {
            String timestamp = LocalDateTime.now().format(
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

            // Write to results.log (human readable)
            try (PrintWriter out = new PrintWriter(new FileWriter("logs/results.log", true))) {
                out.printf("[%s] Task: %s | Client: %s | Worker: %s | Status: %s | Time: %dms\n",
                        timestamp, result.getTaskId(), result.getClientId(),
                        result.getWorkerId(), result.getStatus(), result.getProcessingTimeMs());
            }

            // Write to all_results.json (machine readable)
            String json = mapper.writeValueAsString(result);
            Files.writeString(Paths.get("logs/all_results.json"),
                    json + "\n", StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND);

            System.out.println("Result logged");

        } catch (Exception e) {
            System.err.println("Error during logging: " + e.getMessage());
        }
    }
}