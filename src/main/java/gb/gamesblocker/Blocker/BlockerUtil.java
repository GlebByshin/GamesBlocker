package gb.gamesblocker.Blocker;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.logging.Logger;

public class BlockerUtil {
    private static final Logger LOGGER = Logger.getLogger(BlockerUtil.class.getName());

    public void block(boolean block) {
        if (block) {
            try {
                Process process = Runtime.getRuntime().exec("taskkill /F /IM Steam.exe");
                process.waitFor();
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        LOGGER.info(line);
                    }
                }
            } catch (IOException | InterruptedException e) {
                LOGGER.severe("Error while executing taskkill /F /IM Steam.exe: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}