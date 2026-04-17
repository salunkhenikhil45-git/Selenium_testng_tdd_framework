package TestClass;


import Pages.CartPage;
import Pages.LoginPage;
import Pages.ProductsPage;
import Utils.ConfigReader;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/**
 * CheckoutTest — TDD approach (End-to-End)
 *
 * Tests the complete purchase flow:
 *   Login → Add to Cart → View Cart → Checkout → Confirm Order
 *
 * This is the most valuable test in the suite — it covers
 * the critical business path that must never break.
 */
public class CheckoutTest extends BaseTest {

    // Login and add product to cart before checkout tests run
	@BeforeClass
	public void loginAndAddProduct() {
	    driver.manage().deleteAllCookies();
	    driver.get(ConfigReader.getBaseUrl());

	    loginPage    = new LoginPage(driver);
	    productsPage = new ProductsPage(driver);
	    cartPage     = new CartPage(driver);

	    loginPage.login(
	            ConfigReader.getValidUsername(),
	            ConfigReader.getValidPassword()
	    );

	    // Clear localStorage — this resets SauceDemo cart state
	    productsPage.resetAppState();

	    // Refresh so the cleared state takes effect on the page
	    driver.navigate().refresh();

	    productsPage.addProductToCart("Sauce Labs Backpack");
	    productsPage.clickCartIcon();
	}

    // -------------------- Test 1: Cart page loads with correct product --------------------
    @Test(priority = 1, description = "Cart page should load and contain the added product")
    public void verifyCartContainsAddedProduct() {
        Assert.assertTrue(
                cartPage.isLoaded(),
                "Cart page did not load"
        );
        Assert.assertEquals(
                cartPage.getPageTitle(), "Your Cart",
                "Cart page title mismatch"
        );
        Assert.assertTrue(
                cartPage.isProductInCart("Sauce Labs Backpack"),
                "Sauce Labs Backpack not found in cart"
        );
        Assert.assertEquals(
                cartPage.getCartItemCount(), 1,
                "Cart should contain exactly 1 item"
        );
        System.out.println("[PASS] Cart contains Sauce Labs Backpack");
    }

    // -------------------- Test 2: Checkout step 1 loads --------------------

    @Test(priority = 2, description = "Clicking Checkout should open Checkout Step One")
    public void verifyCheckoutPageLoads() {
        cartPage.clickCheckout();

        Assert.assertEquals(
                checkoutPage.getPageTitle(), "Checkout: Your Information",
                "Checkout Step 1 page title mismatch"
        );
        System.out.println("[PASS] Checkout Step 1 loaded");
    }

    // -------------------- Test 3: Empty form shows validation error --------------------
    @Test(priority = 3, description = "Clicking Continue without details should show error")
    public void verifyEmptyCheckoutFormShowsError() {
        checkoutPage.clickContinue();

        Assert.assertTrue(
                checkoutPage.isErrorDisplayed(),
                "Expected validation error but none was displayed"
        );

        String errorText = checkoutPage.getErrorMessage();
        Assert.assertTrue(
                errorText.contains("First Name is required"),
                "Wrong validation error. Got: " + errorText
        );
        System.out.println("[PASS] Correct validation error shown: " + errorText);
    }

    // -------------------- Test 4: Valid details proceeds to Step 2 --------------------
    @Test(priority = 4, description = "Valid shipping details should proceed to Overview page")
    public void verifyValidDetailsOpenOverviewPage() {
        checkoutPage.fillShippingDetails(
                ConfigReader.getFirstName(),
                ConfigReader.getLastName(),
                ConfigReader.getPostalCode()
        );

        Assert.assertEquals(
                checkoutPage.getPageTitle(), "Checkout: Overview",
                "Checkout Step 2 (Overview) page title mismatch"
        );

        // Order total must be visible and non-empty
        String total = checkoutPage.getOrderTotal();
        Assert.assertFalse(
                total.isEmpty(),
                "Order total should not be empty on overview page"
        );
        System.out.println("[PASS] Overview page loaded. Order total: " + total);
    }

    // -------------------- Test 5: Clicking Finish shows order confirmation --------------------
    @Test(priority = 5, description = "Clicking Finish should display order confirmation")
    public void verifyOrderConfirmationAfterFinish() {
        checkoutPage.clickFinish();

        Assert.assertTrue(
                checkoutPage.isOrderConfirmed(),
                "Order confirmation header was not displayed"
        );

        String header = checkoutPage.getConfirmationHeader();
        Assert.assertEquals(
                header, "Thank you for your order!",
                "Order confirmation header text mismatch. Got: " + header
        );
        System.out.println("[PASS] Order confirmed: " + header);
    }
}
