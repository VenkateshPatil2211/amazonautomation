package page_Object;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import core_utilities.BasePage;

public class AmazonHomePage extends BasePage{
	 private final By searchBox = By.id("twotabsearchtextbox");
	    private final By searchButton = By.id("nav-search-submit-button");
	    private final By suggestionsA = By.xpath("//div[@class='s-suggestion']");
	    private final By suggestionsB = By.xpath("//div[@role='button' and contains(@class,'s-suggestion')]");
	    private final By suggestionsC = By.xpath("//div[@aria-label='suggestions']//*[contains(@class,'suggestion')]");

	    public AmazonHomePage(WebDriver driver) {
	        super(driver);
	    }

	    public AmazonHomePage typeInSearch(String text) {
	        type(searchBox, text);
	        return this;
	    }

	    public AmazonHomePage clearSearch() {
	        waitVisible(searchBox).clear();
	        return this;
	    }

	    public AmazonResultsPage clickSearch() {
	        click(searchButton);
	        return new AmazonResultsPage(driver);
	    }

	    public AmazonResultsPage pressEnterToSearch() {
	        waitVisible(searchBox).sendKeys(Keys.ENTER);
	        return new AmazonResultsPage(driver);
	    }

	    public boolean isOnHomePage() {
	        return driver.findElements(searchBox).size() > 0;
	    }

	    public String getSearchBoxValue() {
	        return waitVisible(searchBox).getAttribute("value");
	    }

	    private List<WebElement> allSuggestionElements() {
	        List<WebElement> list = new ArrayList<>();
	        list.addAll(findAll(suggestionsA));
	        if (list.isEmpty()) list.addAll(findAll(suggestionsB));
	        if (list.isEmpty()) list.addAll(findAll(suggestionsC));
	        return list;
	    }

	    public boolean areSuggestionsVisible() {
	        return !allSuggestionElements().isEmpty();
	    }

	    public int getSuggestionCount() {
	        return allSuggestionElements().size();
	    }

	    public List<String> getSuggestionTexts() {
	        List<String> texts = new ArrayList<>();
	        for (WebElement el : allSuggestionElements()) {
	            texts.add(el.getText().trim());
	        }
	        return texts;
	    }

	    public AmazonResultsPage selectFirstSuggestion() {
	        List<WebElement> list = allSuggestionElements();
	        if (!list.isEmpty()) {
	            list.get(0).click();
	            return new AmazonResultsPage(driver);
	        }
	        return null;
	    }

	    public AmazonResultsPage selectSuggestionContaining(String text) {
	        for (WebElement el : allSuggestionElements()) {
	            if (el.getText().toLowerCase().contains(text.toLowerCase())) {
	                el.click();
	                return new AmazonResultsPage(driver);
	            }
	        }
	        return null;
	    }

	    public WebElement getSearchButton() {
	        return waitVisible(searchButton);
	    }
}
