package TestClass;

import Utils.ConfigReader;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/**
 * ProductsTest — TDD approach
 *
 * Tests the Products/Inventory page behaviour.
 * @BeforeClass logs in once — all product tests run in the same logged-in session.
 */
public class ProductsTest extends BaseTest {

    // Log in once before all product tests run
    @BeforeClass
    public void login() {
        loginPage.login(
                ConfigReader.getValidUsername(),
                ConfigReader.getValidPassword()
        );
    }

    // -------------------- Test 1: Products page title is correct --------------------

    @Test(priority = 1, description = "Products page should display title 'Products'")
    public void verifyProductsPageTitle() {
        Assert.assertTrue(
                productsPage.isLoaded(),
                "Products page is not loaded"
        );
        Assert.assertEquals(
                productsPage.getPageTitle(), "Products",
                "Products page title is incorrect"
        );
        System.out.println("[PASS] Products page title verified");
    }

    // -------------------- Test 2: Page displays products --------------------

    @Test(priority = 2, description = "Products page should display at least 1 product")
    public void verifyProductsAreDisplayed() {
        int count = productsPage.getTotalProductCount();
        Assert.assertTrue(
                count > 0,
                "No products found on the Products page. Count: " + count
        );
        System.out.println("[PASS] Total products displayed: " + count);
    }

    // -------------------- Test 3: Add one product — cart badge shows 1 --------------------

    @Test(priority = 3, description = "Adding one product should show badge count of 1")
    public void verifyCartBadgeAfterAddingOneProduct() {
        productsPage.addProductToCart("Sauce Labs Backpack");

        int badgeCount = productsPage.getCartBadgeCount();
        Assert.assertEquals(
                badgeCount, 1,
                "Cart badge count should be 1 after adding one product. Got: " + badgeCount
        );
        System.out.println("[PASS] Cart badge shows 1 after adding Sauce Labs Backpack");
    }

    // -------------------- Test 4: Add second product — cart badge shows 2 --------------------

    @Test(priority = 4, description = "Adding a second product should show badge count of 2")
    public void verifyCartBadgeAfterAddingTwoProducts() {
        productsPage.addProductToCart("Sauce Labs Bike Light");

        int badgeCount = productsPage.getCartBadgeCount();
        Assert.assertEquals(
                badgeCount, 2,
                "Cart badge count should be 2 after adding two products. Got: " + badgeCount
        );
        System.out.println("[PASS] Cart badge shows 2 after adding two products");
    }

    // -------------------- Test 5: Clicking cart icon navigates to cart page --------------------
    @Test(priority = 5, description = "Clicking cart icon should open the Cart page")
    public void verifyClickCartIconOpensCartPage() {
        productsPage.clickCartIcon();

        Assert.assertTrue(
                cartPage.isLoaded(),
                "Cart page did not load after clicking cart icon"
        );
        Assert.assertEquals(
                cartPage.getPageTitle(), "Your Cart",
                "Cart page title is incorrect"
        );
        System.out.println("[PASS] Cart page loaded successfully");
    }
}
