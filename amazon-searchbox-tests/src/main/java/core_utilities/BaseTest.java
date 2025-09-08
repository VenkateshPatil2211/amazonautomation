package core_utilities;

import org.openqa.selenium.WebDriver;
import reporting.ExtentManager;
import reporting.ScreenshotUtils;
import java.nio.file.Files;
import java.nio.file.Path;
import java.lang.reflect.Method;

import org.testng.ITestResult;
import org.testng.annotations.*;

public class BaseTest {
    protected static WebDriver driver; // shared driver
    protected ConfigLoader cfg;

    @BeforeSuite(alwaysRun = true)
    public void setUpSuite() throws Exception {
        cfg = ConfigLoader.getInstance();
        Files.createDirectories(Path.of("test-output", "reports"));
        Files.createDirectories(Path.of("test-output", "screenshots"));

        // Initialize driver once
        DriverFactory.initDriver();
        driver = DriverFactory.getDriver();
        driver.manage().timeouts().implicitlyWait(cfg.getImplicitWait());
        driver.manage().timeouts().pageLoadTimeout(cfg.getPageLoadTimeout());
    }

    @BeforeMethod(alwaysRun = true)
    public void beforeTest(Method method) {
        ExtentManager.startTest(method.getName());
        driver.get(cfg.getBaseUrl());  // fresh homepage for each test
        logStep("Opened base URL: " + cfg.getBaseUrl());
    }

    @AfterMethod(alwaysRun = true)
    public void afterTest(ITestResult result) {
        try {
            String name = result.getMethod().getMethodName();
            switch (result.getStatus()) {
                case ITestResult.SUCCESS:
                    String pathSuccess = ScreenshotUtils.takeScreenshot(driver, "SUCCESS_" + name);
                    ExtentManager.logPassWithScreenshot("Test passed", pathSuccess);
                    break;

                case ITestResult.FAILURE:
                    String pathFail = ScreenshotUtils.takeScreenshot(driver, "FAIL_" + name);
                    ExtentManager.logFailureWithScreenshot(
                        "Test failed: " + String.valueOf(result.getThrowable()), pathFail);
                    break;

                case ITestResult.SKIP:
                    ExtentManager.logSkip("Test skipped.");
                    break;
            }
        } catch (Throwable ignored) {
            ignored.printStackTrace();
        }
        ExtentManager.flush(); // flush report after each test
    }

    @AfterSuite(alwaysRun = true)
    public void tearDownSuite() {
        DriverFactory.quitDriver(); // close browser once after all tests
    }

    protected void logStep(String message) {
        String path = ScreenshotUtils.takeScreenshot(driver, message);
        ExtentManager.logInfoWithScreenshot(message, path);
    }
}