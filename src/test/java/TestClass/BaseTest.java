package TestClass;

import Utils.ConfigReader;
import Utils.ScreenshotUtil;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeSuite;

import Pages.LoginPage;
import Pages.ProductsPage;
import Pages.CartPage;
import Pages.CheckoutPage;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * BaseTest
 *
 * - Launches and quits the browser 
 * - Creates all Page Object instances in @BeforeClass
 * - Takes screenshot automatically if any @Test method fails
 */
public class BaseTest {

    // public static so all test classes can access
    public static WebDriver driver;

    // Page Objects — created once in @BeforeClass, reused across @Test methods
    public LoginPage       loginPage;
    public ProductsPage    productsPage;
    public CartPage        cartPage;
    public CheckoutPage    checkoutPage;

    //-------------- @BeforeSuite : runs once before ALL tests ---------------

    @BeforeSuite
    public void initBrowser() {

        String browser = ConfigReader.getBrowser().toLowerCase().trim();
        boolean headless = ConfigReader.isHeadless();

        System.out.println("[BROWSER] Launching: " + browser + " | Headless: " + headless);

        switch (browser) {

            case "edge":
                WebDriverManager.edgedriver().setup();
                EdgeOptions edgeOptions = new EdgeOptions();
                if (headless) edgeOptions.addArguments("--headless=new", "--window-size=1920,1080");
                driver = new EdgeDriver(edgeOptions);
                break;

            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                if (headless) firefoxOptions.addArguments("--headless");
                driver = new FirefoxDriver(firefoxOptions);
                break;

            case "chrome":
            default:
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOptions = new ChromeOptions();
                if (headless) chromeOptions.addArguments("--headless=new", "--window-size=1920,1080");
                chromeOptions.addArguments("--disable-notifications", "--start-maximized");
                
                driver = new ChromeDriver(chromeOptions);
                
                break;
        }

        // Apply timeouts from config.properties
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(
                Duration.ofSeconds(ConfigReader.getImplicitWait()));
        driver.manage().timeouts().pageLoadTimeout(
                Duration.ofSeconds(ConfigReader.getPageLoadTimeout()));

        // Navigate to base URL
        driver.get(ConfigReader.getBaseUrl());
        System.out.println("[BROWSER] Navigated to: " + ConfigReader.getBaseUrl());
    }

    //----------------- @BeforeClass : Runs once per test class ---------------------

    @BeforeClass
    public void createObjects() {
        // Create all Page Object instances 
        loginPage    = new LoginPage(driver);
        productsPage = new ProductsPage(driver);
        cartPage     = new CartPage(driver);
        checkoutPage = new CheckoutPage(driver);
    }

    //---------------- @AfterMethod : Runs after EVERY @Test method -----------------

    @AfterMethod
    public void captureOnFailure(ITestResult result) 
    {
        // If the test failed, take a screenshot automatically
        if (result.getStatus() == ITestResult.FAILURE) {
            System.out.println("[FAILED] " + result.getName());
            ScreenshotUtil.capture(driver, result.getName());
        }
    }

    // -------------------- @AfterSuite : runs once after ALL tests ------------------------

    @AfterSuite
    public void teardown() {
        if (driver != null) {
            driver.quit();
            System.out.println("[BROWSER] Closed.");
        }
    }
}
