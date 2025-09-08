package reporting;

import org.openqa.selenium.WebDriver;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ScreenshotUtils {
	public static String takeScreenshot(WebDriver driver, String label) {
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String safeLabel = label.replaceAll("[^a-zA-Z0-9-_\\.]", "_");
            String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS"));
            String path = "test-output/screenshots/" + ts + "_" + safeLabel + ".png";
            FileUtils.copyFile(src, new File(path));
            return path;
        } catch (IOException e) {
        		e.printStackTrace();
            return "screenshot_failed.png";
        }
    }
}
