package reporting;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.aventstack.extentreports.MediaEntityBuilder;

public class ExtentManager {
	private static final ExtentReports extent;
    private static final ThreadLocal<ExtentTest> test = new ThreadLocal<>();

    static {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String reportPath = "ECommerceProject\\Reports.html";
        ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
        spark.config().setDocumentTitle("Amazon Search Box - Test Report");
        spark.config().setReportName("Automation Suite");
        spark.config().setTheme(Theme.STANDARD);
        extent = new ExtentReports();
        extent.attachReporter(spark);

      
    }

    public static void startTest(String name) {
        test.set(extent.createTest(name));
    }

    public static ExtentTest getTest() {
    	return test.get(); 
    	}

    public static void flush() {
        extent.flush();
        test.remove();
    }

    public static void logInfo(String message) {
        ExtentTest t = getTest();
        if (t != null) t.info(message);
    }

    public static void logInfoWithScreenshot(String message, String screenshotPath) {
        ExtentTest t = getTest();
        if (t != null) {
            try {
                t.info(message, MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build());
            } catch (Exception e) {
            	   e.printStackTrace();
                t.info(message + " (screenshot attach failed: " + e.getMessage() + ")");
            }
        }
    }

    public static void logPassWithScreenshot(String message, String screenshotPath) {
        ExtentTest t = getTest();
        if (t != null) {
            try {
                t.pass(message, MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build());
            } catch (Exception e) {
            	    e.printStackTrace();
                t.pass(message + " (screenshot attach failed: " + e.getMessage() + ")");
            }
        }
    }

    public static void logFailureWithScreenshot(String message, String screenshotPath) {
        ExtentTest t = getTest();
        if (t != null) {
            try {
                t.fail(message, MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build());
            } catch (Exception e) {
            	    e.printStackTrace();
                t.fail(message + " (screenshot attach failed: " + e.getMessage() + ")");
            }
        }
    }

    public static void logSkip(String message) {
        ExtentTest t = getTest();
        if (t != null) t.skip(message);
    }
}
