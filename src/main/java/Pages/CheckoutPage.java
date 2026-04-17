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
 * CheckoutPage
 * Covers two pages:
 *   Step 1: https://www.saucedemo.com/checkout-step-one.html  (fill details)
 *   Step 2: https://www.saucedemo.com/checkout-step-two.html  (order overview)
 *   Complete: https://www.saucedemo.com/checkout-complete.html (confirmation)
 */
public class CheckoutPage {

    private WebDriver driver;
    private WebDriverWait wait;

    // -------------- Locators -- Step 1 (Shipping Info) ---------------------

    @FindBy(id = "first-name")
    private WebElement firstNameField;

    @FindBy(id = "last-name")
    private WebElement lastNameField;

    @FindBy(id = "postal-code")
    private WebElement postalCodeField;

    @FindBy(id = "continue")
    private WebElement continueButton;

    @FindBy(css = "[data-test='error']")
    private WebElement errorMessage;

    // ------------ Locators -- Step 2 (Overview) --------------------

    @FindBy(className = "summary_total_label")
    private WebElement orderTotal;

    @FindBy(id = "finish")
    private WebElement finishButton;

    // -------------- Locators -- Complete ---------------
    @FindBy(className = "complete-header")
    private WebElement confirmationHeader;

    @FindBy(className = "complete-text")
    private WebElement confirmationText;

    @FindBy(className = "title")
    private WebElement pageTitle;

    // -------------- Constructor ----------------

    public CheckoutPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getExplicitWait()));
        PageFactory.initElements(driver, this);
    }

    // ------------- Actions -- Step 1 ----------------

    public void enterFirstName(String firstName) 
    {
        wait.until(ExpectedConditions.visibilityOf(firstNameField));
        firstNameField.clear();
        firstNameField.sendKeys(firstName);
    }

    public void enterLastName(String lastName) 
    {
        lastNameField.clear();
        lastNameField.sendKeys(lastName);
    }

    public void enterPostalCode(String postalCode) 
    {
        postalCodeField.clear();
        postalCodeField.sendKeys(postalCode);
    }

    public void clickContinue() 
    {
        wait.until(ExpectedConditions.elementToBeClickable(continueButton));
        continueButton.click();
    }

    /** Fill all details and click Continue in one call */
    public void fillShippingDetails(String firstName, String lastName, String postalCode) {
        enterFirstName(firstName);
        enterLastName(lastName);
        enterPostalCode(postalCode);
        clickContinue();
    }

    // -------------- Actions -- Step 2 ---------------------
    public void clickFinish() 
    {
        wait.until(ExpectedConditions.elementToBeClickable(finishButton));
        finishButton.click();
    }

    // ------------------- Return values for assertions ----------------------

    public String getPageTitle() 
    {
        wait.until(ExpectedConditions.visibilityOf(pageTitle));
        return pageTitle.getText().trim();
    }

    public boolean isErrorDisplayed() {
        try {
            return errorMessage.isDisplayed();
        } catch (Exception e) 
        {
            return false;
        }
    }

    public String getErrorMessage() 
    {
        wait.until(ExpectedConditions.visibilityOf(errorMessage));
        return errorMessage.getText().trim();
    }

    public String getOrderTotal() 
    {
        wait.until(ExpectedConditions.visibilityOf(orderTotal));
        return orderTotal.getText().trim();
    }

    public String getConfirmationHeader() 
    {
        wait.until(ExpectedConditions.visibilityOf(confirmationHeader));
        return confirmationHeader.getText().trim();
    }

    public boolean isOrderConfirmed() 
    {
        try {
            wait.until(ExpectedConditions.visibilityOf(confirmationHeader));
            return confirmationHeader.isDisplayed();
        } catch (Exception e) 
        {
            return false;
        }
    }
}
