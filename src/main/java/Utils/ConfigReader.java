package Utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * ConfigReader
 * Reads all values from config.properties.
 * Singleton — file is loaded only once per run.
 */
public class ConfigReader {

    private static Properties properties;

    // Private constructor — use get() methods directly
    private ConfigReader() {}

    private static Properties getInstance() {
        if (properties == null) {
            properties = new Properties();
            // Load from classpath (src/test/resources/config.properties)
            try (InputStream input = ConfigReader.class
                    .getClassLoader()
                    .getResourceAsStream("config.properties")) {

                if (input == null) {
                    throw new RuntimeException("config.properties not found in classpath!");
                }
                properties.load(input);

            } catch (IOException e) {
                throw new RuntimeException("Failed to load config.properties: " + e.getMessage());
            }
        }
        return properties;
    }

    // ── Getters ───────────────────────────────────────────────

    public static String getBaseUrl() {
        return getInstance().getProperty("base.url");
    }

    public static String getBrowser() {
        return getInstance().getProperty("browser", "chrome");
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(getInstance().getProperty("headless", "false"));
    }

    public static int getImplicitWait() {
        return Integer.parseInt(getInstance().getProperty("implicit.wait", "5"));
    }

    public static int getExplicitWait() {
        return Integer.parseInt(getInstance().getProperty("explicit.wait", "10"));
    }

    public static int getPageLoadTimeout() {
        return Integer.parseInt(getInstance().getProperty("page.load.timeout", "30"));
    }

    public static boolean isScreenshotOnFailure() {
        return Boolean.parseBoolean(getInstance().getProperty("screenshot.on.failure", "true"));
    }

    public static String getValidUsername() {
        return getInstance().getProperty("valid.username");
    }

    public static String getLockedUsername() {
        return getInstance().getProperty("locked.username");
    }

    public static String getValidPassword() {
        return getInstance().getProperty("valid.password");
    }

    public static String getInvalidPassword() {
        return getInstance().getProperty("invalid.password");
    }

    public static String getFirstName() {
        return getInstance().getProperty("first.name");
    }

    public static String getLastName() {
        return getInstance().getProperty("last.name");
    }

    public static String getPostalCode() {
        return getInstance().getProperty("postal.code");
    }
}
