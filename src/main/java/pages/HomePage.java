package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class HomePage  extends BasePage {

    private static final By LOGO = By.xpath("//img[@src='./logo.png']");
    private static final By INPUT_SEARCH = By.xpath("//input[@placeholder='Tìm kiếm']");
    private static final By MENU_DANHMUC = By.xpath("//a[@href='/trangchu' and normalize-space()='Danh mục']");
    private static final By COURSE = By.xpath("//a[@href='/khoahoc']");
    private final By MENU_BLOG = By.xpath("//a[@href='/blog' and normalize-space()='Blog']");
    private final By MENU_EVENTS = By.xpath("//a[@href='/sukien']");
    private final By MENU_INFORMATION = By.xpath("//a[@href='/thongtin']");
    private final By BUTTON_LOGIN = By.xpath("//a[@href='/login' and normalize-space()='Đăng nhập']");
    private final By BUTTON_GET_STARTED = By.xpath("//button[normalize-space()='Bắt đầu nào']");
    private final By NO_RESULTS_MESSAGE = By.xpath("//h6[normalize-space()='Hiển thị 0 kết quả']");
    public HomePage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public void open() {
        driver.get("https://demo2.cybersoft.edu.vn/");
        wait.until(ExpectedConditions.visibilityOfElementLocated(LOGO));
    }

    private WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement getLogo() {
        return visible(LOGO);
    }

    public WebElement getInputSearch() {
        return visible(INPUT_SEARCH);
    }

    public WebElement getMenuDanhMuc() {
        return visible(MENU_DANHMUC);
    }

    public WebElement getCourse() {
        return visible(COURSE);
    }

    public WebElement getMenuBlog() {
        return visible(MENU_BLOG);
    }

    public WebElement getMenuEvents() {
        return visible(MENU_EVENTS);
    }

    public WebElement getMenuInformation() {
        return visible(MENU_INFORMATION);
    }

    public WebElement getButtonLogin() {
        return visible(BUTTON_LOGIN);
    }

    public WebElement getButtonGetStarted() {
        return visible(BUTTON_GET_STARTED);
    }

    public void clickMenuDanhMuc() {
        click(MENU_DANHMUC);
    }

    public WebElement getCourseLink() {
        return visible(COURSE);
    }

    public void clickCourseLink() {
        click(COURSE);
    }

    public void clickMenuBlog() {
        click(MENU_BLOG);
    }

    public void clickMenuEvents() {
        click(MENU_EVENTS);
    }

    public void clickMenuInformation() {
        click(MENU_INFORMATION);
    }

    public void clickButtonLogin() {
        click(BUTTON_LOGIN);
    }

    public void clickButtonGetStarted() {
        click(BUTTON_GET_STARTED);
    }

    public boolean isNoResultsDisplayed() {
        try {
            return visible(NO_RESULTS_MESSAGE).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

}
