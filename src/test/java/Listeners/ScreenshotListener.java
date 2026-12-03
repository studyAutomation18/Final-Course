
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

        System.out.println(
                "===== CAPTURING FAILURE EVIDENCE ====="
        );

        // 1. Get current WebDriver
        Object instance = result.getInstance();

        if (!(instance instanceof BaseTest)) {
            System.err.println("Test does not extend BaseTest.");
            return;
        }

        WebDriver driver = ((BaseTest) instance).getDriver();

        if (driver == null) {
            System.err.println("WebDriver is null.");
            return;
        }

        // 2. Capture screenshot
        byte[] screenshot;

        try {
            screenshot = ((TakesScreenshot) driver)
                    .getScreenshotAs(OutputType.BYTES);

        } catch (WebDriverException e) {
            System.err.println(
                    "Cannot capture screenshot: " + e.getMessage()
            );
            return;
        }

        String testName = result.getMethod().getMethodName();

        String time = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS")
        );

        String fileName = testName + "_" + time + ".png";

        // 3. Save screenshot in IntelliJ project
        try {
            Path folder = Path.of(
                    System.getProperty("user.dir"),
                    "screenshots"
            );

            Files.createDirectories(folder);

            Path filePath = folder.resolve(fileName);

            Files.write(filePath, screenshot);

            System.out.println(
                    "Screenshot saved: " + filePath.toAbsolutePath()
            );

        } catch (IOException e) {
            System.err.println(
                    "Cannot save screenshot file: " + e.getMessage()
            );
        }

        // 4. Attach screenshot to Allure
        Allure.addAttachment(
                "Failure Screenshot - " + testName,
                "image/png",
                new ByteArrayInputStream(screenshot),
                ".png"
        );

        // 5. Attach current URL
        try {
            Allure.addAttachment(
                    "Current URL",
                    "text/plain",
                    driver.getCurrentUrl()
            );
        } catch (WebDriverException e) {
            System.err.println(
                    "Cannot capture current URL: " + e.getMessage()
            );
        }

        // 6. Attach error details
        if (result.getThrowable() != null) {

            Allure.addAttachment(
                    "Failure Details",
                    "text/plain",
                    result.getThrowable().toString()
            );
        }

        System.out.println(
                "Failure evidence attached to Allure successfully!"
        );
    }
}
