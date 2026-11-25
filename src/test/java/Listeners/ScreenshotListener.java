
package Listeners;

import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.testng.ITestListener;
import org.testng.ITestResult;
import tests.BaseTest;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ScreenshotListener implements ITestListener {

    @Override
    public void onTestFailure(ITestResult result) {

        // 1. Get WebDriver from BaseTest
        Object instance = result.getInstance();

        if (!(instance instanceof BaseTest)) {
            return;
        }

        WebDriver driver =
                ((BaseTest) instance).getDriver();

        if (driver == null) {
            System.out.println("WebDriver is null!");
            return;
        }

        try {
            // 2. Capture screenshot
            byte[] screenshot =
                    ((TakesScreenshot) driver)
                            .getScreenshotAs(OutputType.BYTES);

            // 3. Create screenshots folder
            Path screenshotFolder = Path.of(
                    System.getProperty("user.dir"),
                    "screenshots"
            );

            Files.createDirectories(screenshotFolder);

            // 4. Generate filename
            String time = LocalDateTime.now().format(
                    DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS")
            );

            String testName =
                    result.getMethod().getMethodName();

            String fileName =
                    testName + "_" + time + ".png";

            // 5. Save screenshot to project
            Path screenshotPath =
                    screenshotFolder.resolve(fileName);

            Files.write(screenshotPath, screenshot);

            System.out.println(
                    "Screenshot saved: "
                            + screenshotPath.toAbsolutePath()
            );

            // 6. Attach screenshot to Allure
            Allure.addAttachment(
                    "Failure Screenshot - " + testName,
                    "image/png",
                    new ByteArrayInputStream(screenshot),
                    ".png"
            );

            System.out.println(
                    "Screenshot attached to Allure Report!"
            );

        } catch (IOException | WebDriverException e) {

            System.err.println(
                    "Screenshot failed: " + e.getMessage()
            );
        }
    }
}
