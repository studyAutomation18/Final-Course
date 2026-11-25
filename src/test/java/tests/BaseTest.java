
package tests;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.AfterMethod;

import java.time.Duration;

public class BaseTest {

    // Driver and Wait shared with child test classes
    protected WebDriver driver;
    protected WebDriverWait wait;

    // Run before each test case
    @BeforeMethod(alwaysRun = true)
    public void setUpDriver() {

        // 1. Configure Chrome
        ChromeOptions options = new ChromeOptions();

        options.addArguments("--start-maximized");

        // Do not wait for all page resources
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);

        // 2. Initialize ChromeDriver
        driver = new ChromeDriver(options);

        // 3. Configure page load timeout
        driver.manage().timeouts()
                .pageLoadTimeout(Duration.ofSeconds(30));

        // 4. Initialize Explicit Wait
        wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(10)
        );

        System.out.println("ChromeDriver initialized successfully!");
    }

    // Allow ScreenshotListener to access WebDriver
    public WebDriver getDriver() {
        return driver;
    }

    // Run after each test case
    @AfterMethod(alwaysRun = true)
    public void tearDownDriver() {

        if (driver != null) {

            driver.quit();

            driver = null;

            System.out.println("Browser closed successfully!");
        }
    }
}
