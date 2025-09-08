package core_utilities;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import io.github.bonigarcia.wdm.WebDriverManager;

public class DriverFactory {
	private static final ThreadLocal<WebDriver> Driver  = new ThreadLocal<>();

    public static void initDriver() {
        if (Driver.get() == null) {
            ConfigLoader cfg = ConfigLoader.getInstance();
            String browser = cfg.getBrowser();
            WebDriver driver;
            if ("chrome".equalsIgnoreCase(browser)) {
                WebDriverManager.chromedriver().setup();
                ChromeOptions options = new ChromeOptions();
                if (cfg.isHeadless()) {
                    options.addArguments("--headless=new");
                }
                options.addArguments("--incognito");
    		        options.addArguments("--start-maximized");
                driver = new ChromeDriver(options);
            } else {
                throw new IllegalArgumentException("Unsupported browser: " + browser);
            }
            Driver.set(driver);
        }
    }

    public static WebDriver getDriver() {
        if (Driver.get() == null) initDriver();
        return Driver.get();
    }

    public static void quitDriver() {
        WebDriver driver = Driver.get();
        if (driver != null) {
            driver.quit();
            Driver.remove();
        }
    }
}
