package Pages;

import Utils.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * ProductsPage
 * Page Object for: https://www.saucedemo.com/inventory.html
 */
public class ProductsPage {

    private WebDriver driver;
    private WebDriverWait wait;

    // ------------ Locators -----------------

    @FindBy(className = "title")
    private WebElement pageTitle;

    @FindBy(className = "inventory_item")
    private List<WebElement> allProducts;

    @FindBy(className = "shopping_cart_link")
    private WebElement cartIcon;

    @FindBy(className = "shopping_cart_badge")
    private WebElement cartBadge;

    // -------------- Constructor ------------------

    public ProductsPage(WebDriver driver) 
    {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getExplicitWait()));
        PageFactory.initElements(driver, this);
    }

    // -------------- Actions --------------------

    /**
     * Adds a product to cart by its exact name.
     * Loops through all products on the page to find the matching one.
     */
    public void addProductToCart(String productName) {
        for (WebElement item : allProducts) 
        {
            String name = item.findElement(By.className("inventory_item_name")).getText();
            if (name.equalsIgnoreCase(productName)) 
            {
                WebElement addBtn = item.findElement(
                        By.xpath("//*[contains(@id,'add-to-cart')]"));
                wait.until(ExpectedConditions.elementToBeClickable(addBtn));
                addBtn.click();
                System.out.println("[PRODUCTS] Added to cart: " + productName);
                return;
            }
        }
        throw new RuntimeException("[PRODUCTS] Product not found on page: " + productName);
    }

    public void clickCartIcon() 
    {
        wait.until(ExpectedConditions.elementToBeClickable(cartIcon));
        cartIcon.click();
    }

    // --------------- Return values for assertions ------------------

    public String getPageTitle() {
        wait.until(ExpectedConditions.visibilityOf(pageTitle));
        return pageTitle.getText().trim();
    }

    public boolean isLoaded() {
        try {
            wait.until(ExpectedConditions.visibilityOf(pageTitle));
            return pageTitle.isDisplayed();
        } catch (Exception e) 
        {
            return false;
        }
    }

    public int getCartBadgeCount() {
    	try {
            // Wait up to explicit.wait seconds for badge to appear after adding to cart
            WebDriverWait badgeWait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getExplicitWait()));
            WebElement badge = badgeWait.until(ExpectedConditions.visibilityOfElementLocated(org.openqa.selenium.By.className("shopping_cart_badge")));
            return Integer.parseInt(badge.getText().trim());
        } catch (Exception e) 
        {
            return 0; // Badge not visible = empty cart
        }
    }

    public int getTotalProductCount() 
    {
        return allProducts.size();
    }

    public String getCurrentUrl() 
    {
        return driver.getCurrentUrl();
    }
    public void resetAppState() {
        // SauceDemo exposes a reset function via JavaScript
        // This clears the cart completely without needing to navigate
        ((org.openqa.selenium.JavascriptExecutor) driver)
            .executeScript("window.localStorage.clear()");
    }
}
