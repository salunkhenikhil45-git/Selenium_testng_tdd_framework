package Pages;

import Utils.ConfigReader;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * LoginPage
 * Page Object for: https://www.saucedemo.com (login screen)
 */
public class LoginPage {

    private WebDriver driver;
    private WebDriverWait wait;

    // -------------- Locators --------------------

    @FindBy(id = "user-name")
    private WebElement usernameField;

    @FindBy(id = "password")
    private WebElement passwordField;

    @FindBy(id = "login-button")
    private WebElement loginButton;

    // Error message shown on failed login
    @FindBy(css = "[data-test='error']")
    private WebElement errorMessage;

    // --------------- Constructor ----------------
    
    public LoginPage(WebDriver driver) 
    {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getExplicitWait()));
        PageFactory.initElements(driver, this);
    }

    // ----------- Actions -------------
    
    public void enterUsername(String username) {
        wait.until(ExpectedConditions.visibilityOf(usernameField));
        usernameField.clear();
        usernameField.sendKeys(username);
    }

    public void enterPassword(String password) {
        wait.until(ExpectedConditions.visibilityOf(passwordField));
        passwordField.clear();
        passwordField.sendKeys(password);
    }

    public void clickLoginButton() {
        wait.until(ExpectedConditions.elementToBeClickable(loginButton));
        loginButton.click();
        
        wait.until(driver -> {
            String url = driver.getCurrentUrl();
            boolean urlChanged = url.contains("/inventory");
            boolean errorShown = !driver.findElements(
                    org.openqa.selenium.By.cssSelector("[data-test='error']")).isEmpty();
            return urlChanged || errorShown;
            });
    }

    /**
     * Full login in one call.
     * Used in @BeforeMethod of test classes that need to be already logged in.
     */
    public void login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLoginButton();
    }

    // --------------- Return values for assertions in test class --------------------

    public boolean isErrorDisplayed() {
        // Use findElements (returns empty list, never throws) for safe check
        return !driver.findElements(
                org.openqa.selenium.By.cssSelector("[data-test='error']")).isEmpty();
    }

    public String getErrorMessage() 
    {
        wait.until(ExpectedConditions.visibilityOf(errorMessage));
        return errorMessage.getText().trim();
    }

    public String getCurrentUrl() 
    {
        return driver.getCurrentUrl();
    }
}
