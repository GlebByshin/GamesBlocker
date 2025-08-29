import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class Test {

    public static void main(String[] args) {
        String filePath = "src/main/resources/gb/gamesblocker/application.properties";
        List<String> blockedProcesses = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();

                // Ignore comments & empty lines
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                // Only process blocked.process lines
                if (line.startsWith("blocked.process")) {
                    String[] parts = line.split("=", 2);
                    if (parts.length == 2) {
                        String value = parts[1].trim();

                        // Split by comma in case multiple processes are in one line
                        List<String> values = Arrays.stream(value.split(","))
                                .map(String::trim)
                                .filter(v -> !v.isEmpty())
                                .collect(Collectors.toList());

                        blockedProcesses.addAll(values);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading properties file: " + e.getMessage());
        }

        if (!blockedProcesses.isEmpty()) {
            System.out.println("Blocked process: " + String.join(", ", blockedProcesses));
        } else {
            System.out.println("No blocked processes found!");
        }

        System.out.println("\nProcess finished with exit code 0");
    }
}
