# SauceDemo TDD Automation Framework

A UI test automation framework built using **Java 11**, **Selenium WebDriver 4.8.3**, and **TestNG 7.9.0**, following the **Test-Driven Development (TDD)** approach and **Page Object Model (POM)** design pattern.

> **Test site:** [SauceDemo](https://www.saucedemo.com) — a free, publicly accessible e-commerce demo application designed for automation practice.

---

## Tech Stack

| Technology | Version | Purpose |
|---|---|---|
| Java | 11 | Core language |
| Selenium WebDriver | 4.8.3 | Browser automation |
| TestNG | 7.9.0 | Test execution & assertions |
| WebDriverManager | 5.7.0 | Auto browser driver management |
| Maven | 3.9.x | Build & dependency management |
| Log4j2 | 2.22.1 | Logging |
| ExtentReports | 5.1.1 | HTML test reports |

---

## Project Structure

```
saucedemo-tdd-framework/
│
├── src/
│   ├── main/java/
│   │   ├── Pages/
│   │   │   ├── LoginPage.java           # Login screen page object
│   │   │   ├── ProductsPage.java        # Product listing page object
│   │   │   ├── CartPage.java            # Shopping cart page object
│   │   │   └── CheckoutPage.java        # Checkout flow page object
│   │   └── Utils/
│   │       ├── ConfigReader.java        # Reads config.properties (singleton)
│   │       └── ScreenshotUtil.java      # Auto-screenshot on test failure
│   │
│   └── test/
│       ├── java/TestClass/
│       │   ├── BaseTest.java            # Browser setup/teardown, page object init
│       │   ├── LoginTest.java           # Login scenarios (5 test cases)
│       │   ├── ProductsTest.java        # Products page scenarios (5 test cases)
│       │   └── CheckoutTest.java        # End-to-end checkout (5 test cases)
│       └── resources/
│           └── config.properties        # Browser, URL, credentials, timeouts
│
├── test-output/                         # Reports & screenshots (git-ignored)
├── testng.xml                           # TestNG suite configuration
├── pom.xml                              # Maven dependencies
└── .gitignore
```

---

## Design Decisions

### Why TDD?
Test classes define what each page *must do* before the page object is built. Every `@Test` method has a `Assert` statement — if the application breaks, the test fails immediately with a clear message. Tests without assertions can never catch bugs.

### Page Object Model (POM)
Every screen has its own class under `Pages/`. All locators (`@FindBy`) and user actions live in the page class. Test classes call page methods — they never touch Selenium directly. This means if a locator changes, you fix it in one place only.

### No Thread.sleep()
`Thread.sleep()` makes tests slow and fragile. This framework uses `WebDriverWait` with condition-based waits (`visibilityOf`, `elementToBeClickable`) in every page method. Tests wait exactly as long as needed — no more, no less.

### Config-driven
Browser type, URL, credentials, and timeouts are all in `config.properties`. Nothing is hardcoded in test or page classes. To switch from Chrome to Edge, change one line in the config file.

### Automatic Screenshot on Failure
`BaseTest` has an `@AfterMethod` that checks `ITestResult` — if a test failed, `ScreenshotUtil` captures and saves a screenshot to `test-output/screenshots/` automatically. No manual setup needed.

---

## Test Cases

### LoginTest (5 scenarios)
| # | Test | Expected |
|---|---|---|
| 1 | Login page loads | URL contains `saucedemo.com` |
| 2 | Valid login | Redirects to `/inventory`, title = "Products" |
| 3 | Invalid password | Error: "Username and password do not match" |
| 4 | Locked user | Error: "Sorry, this user has been locked out" |
| 5 | Empty username | Error: "Username is required" |

### ProductsTest (5 scenarios)
| # | Test | Expected |
|---|---|---|
| 1 | Products page title | Title = "Products" |
| 2 | Products are displayed | At least 1 product visible |
| 3 | Add one product | Cart badge = 1 |
| 4 | Add two products | Cart badge = 2 |
| 5 | Click cart icon | Cart page loads, title = "Your Cart" |

### CheckoutTest — End-to-End (5 scenarios)
| # | Test | Expected |
|---|---|---|
| 1 | Cart contains added product | Product name matches, count = 1 |
| 2 | Checkout Step 1 loads | Title = "Checkout: Your Information" |
| 3 | Empty form validation | Error: "First Name is required" |
| 4 | Valid details → Step 2 | Title = "Checkout: Overview", total visible |
| 5 | Click Finish | Header = "Thank you for your order!" |

---

## How to Run

### Prerequisites
- Java 11+
- Maven 3.6+
- Google Chrome installed

### 1. Clone the repo
```bash
git clone https://github.com/nikhilsalunkhe/saucedemo-tdd-framework.git
cd saucedemo-tdd-framework
```

### 2. Run all tests
```bash
mvn clean test
```

### 3. Run a specific test class
```bash
mvn test -Dtest=LoginTest
mvn test -Dtest=CheckoutTest
```

### 4. Run in headless mode
Open `src/test/resources/config.properties` and set:
```
headless=true
```
Then run `mvn clean test`.

### 5. Switch browser
Open `config.properties` and change:
```
browser=edge
```
Supported values: `chrome`, `edge`, `firefox`

---

## Test Reports

After running, open the TestNG default report:
```
test-output/index.html
```

Screenshots of failed tests are saved to:
```
test-output/screenshots/
```

---

## Author

**Nikhil Pradip Salunkhe** — Software Test Engineer  
[LinkedIn](https://linkedin.com/in/your-profile) | [GitHub](https://github.com/nikhilsalunkhe)
