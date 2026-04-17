package TestClass;

import Utils.ConfigReader;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * LoginTest — TDD approach
 *
 * Tests are written to VERIFY behaviour, not just perform actions.
 * Every @Test has an Assert — without assertions, tests can never fail
 * even when the application is broken.
 *
 * Test order (priority) follows the real user flow:
 *   1. Page loads correctly
 *   2. Valid login works
 *   3. Invalid credentials show correct error
 *   4. Locked user shows correct error
 *   5. Empty username shows correct error
 */
public class LoginTest extends BaseTest {

    // Runs before each @Test — brings browser back to login page
    // so every test starts from a clean state
    @BeforeMethod
    public void goToLoginPage() {
        driver.get(ConfigReader.getBaseUrl());
        
    }

    // --------------- Test 1: Verify login page loads ---------------

    @Test(priority = 1, description = "Verify login page loads with correct URL")
    public void verifyLoginPageLoads() {
        String currentUrl = loginPage.getCurrentUrl();
        Assert.assertTrue(
                currentUrl.contains("saucedemo.com"),
                "Login page URL is incorrect. Got: " + currentUrl
        );
        System.out.println("[PASS] Login page loaded: " + currentUrl);
    }

    // -------------- Test 2: Valid login redirects to Products page ----------------

    @Test(priority = 2, description = "Valid login should redirect to inventory page")
    public void verifyValidLoginRedirectsToProductsPage() {
        loginPage.login(ConfigReader.getValidUsername(),ConfigReader.getValidPassword());
                 
      
        // After login, URL must contain /inventory
        String currentUrl = loginPage.getCurrentUrl();
        Assert.assertTrue(
                currentUrl.contains("/inventory"),
                "Expected redirect to /inventory but got: " + currentUrl
        );

        // Products page must be fully loaded
        Assert.assertTrue(
                productsPage.isLoaded(),
                "Products page did not load after valid login"
        );

        Assert.assertEquals(
                productsPage.getPageTitle(), "Products",
                "Products page title mismatch after login"
        );

        System.out.println("[PASS] Valid login redirected to Products page");
    }

    // -------------------- Test 3: Invalid password shows error message --------------------

    @Test(priority = 3, description = "Invalid password should display error message")
    public void verifyInvalidPasswordShowsError() {
        loginPage.login(
                ConfigReader.getValidUsername(),
                ConfigReader.getInvalidPassword()
        );

        Assert.assertTrue(
                loginPage.isErrorDisplayed(),
                "Error message was not displayed for invalid password"
        );

        String errorText = loginPage.getErrorMessage();
        Assert.assertTrue(
                errorText.contains("Username and password do not match"),
                "Wrong error message. Got: " + errorText
        );

        System.out.println("[PASS] Correct error shown for invalid password: " + errorText);
    }

    // -------------------- Test 4: Locked out user shows specific error --------------------

    @Test(priority = 4, description = "Locked user should see locked out error message")
    public void verifyLockedUserShowsError() {
        loginPage.login(
                ConfigReader.getLockedUsername(),
                ConfigReader.getValidPassword()
        );

        Assert.assertTrue(
                loginPage.isErrorDisplayed(),
                "Error message was not displayed for locked user"
        );

        String errorText = loginPage.getErrorMessage();
        Assert.assertTrue(
                errorText.contains("Sorry, this user has been locked out"),
                "Wrong error message for locked user. Got: " + errorText
        );

        System.out.println("[PASS] Correct error shown for locked user: " + errorText);
    }

    //-------------------- Test 5: Empty username shows validation error --------------------

    @Test(priority = 5, description = "Empty username should show validation error")
    public void verifyEmptyUsernameShowsError() {
        loginPage.login("", ConfigReader.getValidPassword());

        Assert.assertTrue(
                loginPage.isErrorDisplayed(),
                "Error message was not displayed for empty username"
        );

        String errorText = loginPage.getErrorMessage();
        Assert.assertTrue(
                errorText.contains("Username is required"),
                "Wrong error message for empty username. Got: " + errorText
        );

        System.out.println("[PASS] Correct error shown for empty username: " + errorText);
    }
}
