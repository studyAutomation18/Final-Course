package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class BasePage {
    // thuộc tiính giúp tương tác trên website như:
    // truy cập page, fill value, click , checkbox,...

    protected WebDriver driver;

    // thuộc tính giúp tìm kiếm locator dễ dàng hơn, tránh trường hop flaky test
    protected WebDriverWait wait;


    // tuoojoc tinh đe chen code javascript giup uông tac tren website;
    //highlight, scroll, double click, ...

    protected JavascriptExecutor js;

    public BasePage(WebDriver driver, WebDriverWait wait){
        this.driver = driver;
        this.wait = wait;
        this.js = (JavascriptExecutor) driver;

    }

    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    protected void type(By locator, String text) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        element.clear();
        element.sendKeys(text);
    }

    protected String getValue(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).getAttribute("value");
    }



}
