package core_utilities;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.interactions.Actions;

public class BasePage {
	 protected final WebDriver driver;
	    protected final WebDriverWait wait;

	    protected BasePage(WebDriver driver) {
	        this.driver = driver;
	        this.wait = new WebDriverWait(driver, ConfigLoader.getInstance().getPageLoadTimeout());
	    }

	    protected WebElement waitVisible(By locator) {
	        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
	    }

	    protected WebElement waitClickable(By locator) {
	        return wait.until(ExpectedConditions.elementToBeClickable(locator));
	    }

	    protected void click(By locator) {
	    	waitClickable(locator).click(); 
	    	}

	    protected void type(By locator, String value) {
	        WebElement el = waitVisible(locator);
	        el.clear();
	        el.sendKeys(value);
	    }

	    protected String getText(By locator) {
	    	return waitVisible(locator).getText();
	    	}

	    protected List<WebElement> findAll(By locator) {
	    	return driver.findElements(locator); 
	    	}

	    protected void hover(WebElement el) { 
	    	new Actions(driver).moveToElement(el).perform(); 
	    	}

	    public String getTitle() { 
	    	return driver.getTitle(); 
	    	}

	    public String getCurrentUrl() { 
	    	return driver.getCurrentUrl();
	    	}
}
