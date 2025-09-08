package page_Object;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import core_utilities.BasePage;

public class AmazonResultsPage extends BasePage {
	private final By headerTerm = By.xpath("//span[contains(@class,'a-color-state')]");

    public AmazonResultsPage(WebDriver driver) {
        super(driver);
    }

    public String getHeaderSearchTerm() {
        try {
            String txt = getText(headerTerm);
            return txt.replaceAll("[\\\"\\u201C\\u201D]", "").trim();
        } catch (Exception e) {
            String url = getCurrentUrl();
            int idx = url.indexOf("k=");
            if (idx > -1) {
                String sub = url.substring(idx + 2);
                int amp = sub.indexOf("&");
                return (amp > -1 ? sub.substring(0, amp) : sub).replace("+", " ");
            }
            return getTitle();
        }
    }

    public boolean resultsContainTerm(String term) {
        String t = term == null ? "" : term.toLowerCase().trim();
        String title = getTitle().toLowerCase();
        String header = getHeaderSearchTerm().toLowerCase();
        return title.contains(t) || header.contains(t);
    }
}
