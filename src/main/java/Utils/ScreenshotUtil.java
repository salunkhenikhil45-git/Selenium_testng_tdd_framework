package Utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * ScreenshotUtil
 * Captures a screenshot and saves it to test-output/screenshots/.
 * Called automatically from BaseTest on any test failure.
 */
public class ScreenshotUtil {

    private static final String SCREENSHOT_FOLDER = "test-output/screenshots/";

    private ScreenshotUtil() {}

    /**
     * Takes a screenshot and saves it with a timestamp.
     * @param driver   - active WebDriver
     * @param testName - name of the failed test (used in filename)
     * @return full file path of saved screenshot
     */
    public static String capture(WebDriver driver, String testName) {

        if (!ConfigReader.isScreenshotOnFailure()) {
            return null;
        }

        try {
            // Create folder if it doesn't exist
            new File(SCREENSHOT_FOLDER).mkdirs();

            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String fileName  = testName + "_FAILED_" + timestamp + ".png";
            String filePath  = SCREENSHOT_FOLDER + fileName;

            File src  = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            File dest = new File(filePath);
            FileUtils.copyFile(src, dest);

            System.out.println("[SCREENSHOT] Saved: " + filePath);
            return dest.getAbsolutePath();

        } catch (IOException e) {
            System.out.println("[SCREENSHOT] Failed to save: " + e.getMessage());
            return null;
        }
    }
}
