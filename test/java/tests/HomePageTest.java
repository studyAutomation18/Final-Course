
package tests;

import Listeners.ScreenshotListener;
import Listeners.AutoAllureReportListener;
import Listeners.SlackReportListener;

import org.openqa.selenium.Keys;
import org.openqa.selenium.support.ui.ExpectedConditions;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import pages.HomePage;

@Listeners({
        ScreenshotListener.class,
        AutoAllureReportListener.class,
        SlackReportListener.class
})
public class HomePageTest extends BaseTest {

    private HomePage homePage;

    // ============================
    // SETUP HOME PAGE
    // ============================

    @BeforeMethod
    public void setUpPage() {

        homePage = new HomePage(driver, wait);

        homePage.open();
    }

    @Test(description = "HOME_TEST - Verify Allure Evidence")
    public void testCaptureEvidence() {

        Assert.assertTrue(
                false,
                "Testing evidence when test case fails"
        );
    }


    // ============================
    // HOME_001 / HOME_002
    // Verify Cybersoft Logo
    // ============================

    @Test(description = "HOME_001, HOME_002 - Verify Home Page and Logo")
    public void testLogo() {

        Assert.assertTrue(
                homePage.getLogo().isDisplayed(),
                "Cybersoft logo is not displayed"
        );
    }

    // ============================
    // HOME_003
    // Verify Click Logo
    // ============================

    @Test(description = "HOME_003 - Verify Logo Navigation")
    public void testClickLogo() {

        // Click Cybersoft Logo
        homePage.getLogo().click();

        // Wait until Home Page URL
        wait.until(
                ExpectedConditions.urlToBe(
                        "https://demo2.cybersoft.edu.vn/"
                )
        );

        // Verify URL
        Assert.assertEquals(
                driver.getCurrentUrl(),
                "https://demo2.cybersoft.edu.vn/",
                "User is not navigated to Home Page"
        );
    }

    // ============================
    // HOME_004
    // Verify Search Input
    // ============================

    @Test(description = "HOME_004 - Verify Search Input")
    public void testSearchInput() {

        // Verify Search input is visible
        Assert.assertTrue(
                homePage.getInputSearch().isDisplayed(),
                "Search input is not displayed"
        );

        // Verify Search input is enabled
        Assert.assertTrue(
                homePage.getInputSearch().isEnabled(),
                "Search input is not enabled"
        );
    }

    // ============================
    // HOME_005
    // Valid Search
    // ============================

    @Test(description = "HOME_005 - Search With Valid Keyword")
    public void testInputValidSearch() {

        // Enter valid keyword
        homePage.getInputSearch().sendKeys("Hà Nội");

        // Press Enter
        homePage.getInputSearch().sendKeys(Keys.ENTER);

        // Wait for Search Page
        wait.until(
                ExpectedConditions.urlContains("/timkiem/")
        );

        // Verify URL
        Assert.assertTrue(
                driver.getCurrentUrl().contains("/timkiem/"),
                "Search page is not displayed"
        );
    }

    // ============================
    // HOME_006
    // Invalid Search
    // ============================

    @Test(description = "HOME_006 - Search With Invalid Keyword")
    public void testInputInvalidSearch() {

        // Enter invalid keyword
        homePage.getInputSearch().sendKeys("123$%^&*");

        // Press Enter
        homePage.getInputSearch().sendKeys(Keys.ENTER);

        // Wait for Search Page
        wait.until(
                ExpectedConditions.urlContains("/timkiem/")
        );

        // Verify No Results
        Assert.assertTrue(
                homePage.isNoResultsDisplayed(),
                "No-results message is not displayed"
        );
    }
    @Test(description = "HOME_007 - Verify Menu Navigation")
    public void testMenuNavigation() {
        //Click on "Danh Mục" menu
        homePage.getMenuDanhMuc().click();
    }

    @Test   (description = "HOME_008 - Verify Course Link Navigation")
    public void testCourseLinkNavigation() {
        //Click on "Course" link
        homePage.getCourse().click();
    }

}
