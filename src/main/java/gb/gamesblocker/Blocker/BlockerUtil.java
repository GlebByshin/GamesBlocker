package gb.gamesblocker.Blocker;

import javafx.scene.control.Alert;

import javax.management.Notification;
import javax.swing.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class BlockerUtil {
    private static final Logger LOGGER = Logger.getLogger(BlockerUtil.class.getName());

    public void block(boolean block) {
        if (block) {
            try {
                for (String s : getBlockers()) {
                    Process process = Runtime.getRuntime().exec("taskkill /F /IM "+s);
                    process.waitFor();
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            LOGGER.info(line);
                            JOptionPane.showMessageDialog(null, "Block app dont let you play!","Block",JOptionPane.INFORMATION_MESSAGE);
                        }
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

        }
    }
    public ArrayList<String> getBlockers() {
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
        return new ArrayList<>(blockedProcesses);
    }
    public void removeBlocker(String value) {
        try {
            Properties props = new Properties();
            File file = new File("src/main/resources/gb/gamesblocker/application.properties");
            FileInputStream in = new FileInputStream(file);
            props.load(in);
            in.close();

            // ищем ключ по значению
            String keyToRemove = null;
            for (String key : props.stringPropertyNames()) {
                if (props.getProperty(key).equals(value)) {
                    keyToRemove = key;
                    break;
                }
            }

            if (keyToRemove != null) {
                props.remove(keyToRemove);
            }

            FileOutputStream out = new FileOutputStream(file);
            props.store(out, null);
            out.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public void addBlocker(String value) {
        try {
            Properties props = new Properties();
            File file = new File("src/main/resources/gb/gamesblocker/application.properties");

            // Загружаем существующие свойства
            if (file.exists()) {
                try (FileInputStream in = new FileInputStream(file)) {
                    props.load(in);
                }
            }

            // Индекс для нового ключа
            int currentIndex = props.size();

            // Добавляем новую запись
            props.setProperty("blocked.process" + currentIndex, value);

            // Сохраняем обратно
            try (FileOutputStream out = new FileOutputStream(file)) {
                props.store(out, null);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }



}