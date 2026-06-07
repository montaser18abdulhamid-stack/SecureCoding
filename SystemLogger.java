package Final;
import java.io.File;
import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class SystemLogger {
    private static final Logger logger = Logger.getLogger(SystemLogger.class.getName());

    static {
        try {
            File dataFolder = new File("data");

            if (!dataFolder.exists()) {
                dataFolder.mkdirs();
            }

            FileHandler fileHandler = new FileHandler("data/logs.txt", true);
            fileHandler.setFormatter(new SimpleFormatter());

            logger.addHandler(fileHandler);
            logger.setUseParentHandlers(false);

        } catch (IOException e) {
            System.out.println("Could not create logs file.");
        }
    }

    public static void logAction(String message) {
        logger.info(message);
    }
}
