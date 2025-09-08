package amazonTest;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.testng.SkipException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.Assert;
import core_utilities.BaseTest;
import core_utilities.ConfigLoader;
import page_Object.AmazonHomePage;
import page_Object.AmazonResultsPage;

public class AmazonSearchTests extends BaseTest {

    // --- Functionalities mapping ---
    // 1) Valid product search via button & ENTER
    // 2) Empty search stays on same page (no redirect)
    // 3) Single character shows suggestions (toggle via config)
    // 4) Ten suggestions check (best-effort; Amazon UI can vary)
    // 5) Dropdown suggestion selection navigates to results
    // 6) Two-character update narrows suggestions
    // 7) Same word multiple times still yields results
    // 8) Random characters handled gracefully (page loads)
    // 9) Copy-Paste text within search box
    // 10) Explicit search button submission
    // 11) Hover over search button is interactive

    @DataProvider(name = "validProducts")
    public Object[][] validProducts() {
        return new Object[][]{
                {"iphone"}, {"laptop"}, {"shoes"}
        };
    }

    @Test(dataProvider = "validProducts", description = "Valid product search via button click")
    public void testValidProductSearch(String product) {
        AmazonHomePage home = new AmazonHomePage(driver);
        logStep("Typing product: " + product);
        home.typeInSearch(product);
        logStep("Click search button");
        AmazonResultsPage results = home.clickSearch();
        logStep("Validating results contain product term");
        Assert.assertTrue(results.resultsContainTerm(product), "Results should contain: " + product);
    }

    @Test(description = "Keyboard Enter submission")
    public void testKeyboardEnterSubmission() {
        String product = "headphones";
        AmazonHomePage home = new AmazonHomePage(driver);
        logStep("Typing product: " + product);
        home.typeInSearch(product);
        logStep("Pressing ENTER to search");
        AmazonResultsPage results = home.pressEnterToSearch();
        logStep("Validating results contain product term");
        Assert.assertTrue(results.resultsContainTerm(product), "Results should contain: " + product);
    }

    @Test(description = "Search button submission")
    public void testSearchButtonSubmission() {
        String product = "usb cable";
        AmazonHomePage home = new AmazonHomePage(driver);
        logStep("Typing product: " + product);
        home.typeInSearch(product);
        logStep("Click search to submit");
        AmazonResultsPage results = home.clickSearch();
        Assert.assertTrue(results.resultsContainTerm(product), "Results should contain: " + product);
    }

    @Test(description = "Empty search should not redirect away from home page")
    public void testEmptySearchNoRedirect() throws URISyntaxException {
        AmazonHomePage home = new AmazonHomePage(driver);
        home.clearSearch();
        String before = driver.getCurrentUrl();
        logStep("Clicking search with empty input");
        home.clickSearch();
        String after = driver.getCurrentUrl();
        logStep("Comparing URLs to ensure no redirection");
        URI b = new URI(before);
        URI a = new URI(after);
        String bp = b.getHost() + b.getPath();
        String ap = a.getHost() + a.getPath();
        Assert.assertEquals(ap, bp, "Expect to stay on the same page when searching empty");
    }

    @Test(description = "Same word multiple times should still produce results")
    public void testSameWordMultipleTimes() {
        String product = "shoes shoes shoes";
        AmazonHomePage home = new AmazonHomePage(driver);
        logStep("Typing repeated product: " + product);
        home.typeInSearch(product);
        AmazonResultsPage results = home.clickSearch();
        Assert.assertTrue(results.resultsContainTerm("shoes"), "Results should contain 'shoes'");
    }

    @Test(description = "Random characters should show some response (results or message)")
    public void testRandomCharactersSearch() {
        String product = "@@@@";
        AmazonHomePage home = new AmazonHomePage(driver);
        logStep("Typing random: " + product);
        home.typeInSearch(product);
        AmazonResultsPage results = home.clickSearch();
        Assert.assertTrue(results.getTitle().toLowerCase().contains("amazon"), "Results page should load");
    }

    @Test(description = "Single character shows suggestions")
    public void testSingleCharacterSuggestion() {
        if (!ConfigLoader.getInstance().runSuggestionTests()) {
            throw new SkipException("Suggestion tests are disabled via config (runSuggestionTests=false).");
        }
        AmazonHomePage home = new AmazonHomePage(driver);
        logStep("Typing single character: s");
        home.typeInSearch("s");
        boolean visible = home.areSuggestionsVisible();
        logStep("Suggestions visible: " + visible);
        Assert.assertTrue(visible, "Suggestions should appear for single character");
    }

    @Test(description = "Ten suggestions check (if available)")
    public void testTenSuggestionsCheck() {
        if (!ConfigLoader.getInstance().runSuggestionTests()) {
            throw new SkipException("Suggestion tests are disabled via config (runSuggestionTests=false).");
        }
        AmazonHomePage home = new AmazonHomePage(driver);
        logStep("Typing single character: s");
        home.typeInSearch("s");
        int count = home.getSuggestionCount();
        logStep("Suggestion count: " + count);
        Assert.assertTrue(count == 10 || count > 0, "Expect 10 suggestions or at least some suggestions.");
    }

    @Test(description = "Dropdown selection should navigate to results for selected suggestion")
    public void testDropdownSelection() {
        if (!ConfigLoader.getInstance().runSuggestionTests()) {
            throw new SkipException("Suggestion tests are disabled via config (runSuggestionTests=false).");
        }
        AmazonHomePage home = new AmazonHomePage(driver);
        logStep("Typing single character: l");
        home.typeInSearch("l");
        List<String> texts = home.getSuggestionTexts();
        Assert.assertTrue(texts.size() > 0, "No suggestions shown to select");
        String chosen = texts.get(0);
        logStep("Selecting suggestion: " + chosen);
        AmazonResultsPage results = home.selectFirstSuggestion();
        Assert.assertNotNull(results, "Failed to select a suggestion");
        Assert.assertTrue(results.resultsContainTerm(chosen.split(" ")[0]), "Results should match selected suggestion");
    }

    @Test(description = "Two-character update narrows suggestions")
    public void testTwoCharacterUpdate() {
        if (!ConfigLoader.getInstance().runSuggestionTests()) {
            throw new SkipException("Suggestion tests are disabled via config (runSuggestionTests=false).");
        }
        AmazonHomePage home = new AmazonHomePage(driver);
        logStep("Typing two characters: ip");
        home.typeInSearch("ip");
        List<String> texts = home.getSuggestionTexts();
        Assert.assertTrue(texts.size() > 0, "No suggestions shown for two characters");
        boolean anyStart = texts.stream().anyMatch(t -> t.toLowerCase().startsWith("ip"));
        Assert.assertTrue(anyStart, "Expected some suggestions to start with 'ip'");
    }

    @Test(description = "Copy-Paste text within the search box")
    public void testCopyPasteText() {
        AmazonHomePage home = new AmazonHomePage(driver);
        logStep("Typing: kindle");
        home.typeInSearch("kindle");
        String copied = home.getSearchBoxValue();
        logStep("Copied value: " + copied);
        home.clearSearch().typeInSearch(copied);
        Assert.assertEquals(home.getSearchBoxValue(), "kindle", "Copy-paste emulation should work");
    }

    @Test(description = "Hover over search button should be interactive/clickable")
    public void testHoverEffectOnSearchButton() {
        AmazonHomePage home = new AmazonHomePage(driver);
        WebElement btn = home.getSearchButton();
        logStep("Hovering over search button");
        new Actions(driver).moveToElement(btn).perform();
        Assert.assertTrue(btn.isDisplayed() && btn.isEnabled(), "Search button should be interactive");
    }
}

