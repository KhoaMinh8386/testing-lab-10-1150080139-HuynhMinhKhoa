package com.reqres.tests;

import io.github.bonigarcia.wdm.WebDriverManager;
import io.restassured.response.Response;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.SkipException;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class ApiUiIntegrationTests extends ApiBaseTest {

    private WebDriver driver;
    private WebDriverWait wait;
    private boolean isApiAlive = false;

    @BeforeClass
    public void setupDriver() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--no-sandbox");
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--remote-allow-origins=*");
        
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    @BeforeMethod
    public void checkApiPrecondition() {
        // API check: verify system is alive
        Map<String, String> loginBody = new HashMap<>();
        loginBody.put("email", "eve.holt@reqres.in");
        loginBody.put("password", "cityslicka");

        Response response = given()
            .spec(requestSpec)
            .body(loginBody)
        .when()
            .post("/api/login")
        .then()
            .extract().response();

        if (response.getStatusCode() == 200) {
            isApiAlive = true;
            System.out.println("API Status: UP.");
        } else {
            isApiAlive = false;
            System.err.println("API Status: DOWN | Skipping UI.");
        }
    }

    @Test(description = "PHẦN A: API Precondition → UI Verification")
    public void testUiLoginWithApiPrecondition() {
        // Skip check
        if (!isApiAlive) {
            throw new SkipException("API is down - skip UI test");
        }

        // UI action: Login to SauceDemo
        driver.get("https://www.saucedemo.com/");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("user-name"))).sendKeys("standard_user");
        driver.findElement(By.id("password")).sendKeys("secret_sauce");
        driver.findElement(By.id("login-button")).click();

        // Assertion: Verify URL and title
        wait.until(ExpectedConditions.urlContains("inventory"));
        assertTrue(driver.getCurrentUrl().contains("inventory"), "Should be on inventory page.");
        assertEquals(driver.getTitle(), "Swag Labs");
    }

    @Test(dependsOnMethods = "testUiLoginWithApiPrecondition", description = "PHẦN B: Luồng tích hợp đầy đủ (Add to cart)")
    public void testUiAddToCartFlow() {
        // API check: verify system is alive (using isApiAlive flag)
        if (!isApiAlive) throw new SkipException("API check failed.");

        // UI action: add products
        List<WebElement> addButtons = driver.findElements(By.className("btn_inventory"));
        // Clicking first 2 buttons which are "Add to cart" by default
        addButtons.get(0).click();
        addButtons.get(1).click();

        // Assertion: verify badge and cart items
        WebElement badge = driver.findElement(By.className("shopping_cart_badge"));
        assertEquals(badge.getText(), "2", "Badge mismatch.");

        // UI action: navigate to cart
        driver.findElement(By.className("shopping_cart_link")).click();
        
        // Assertion: verify contents
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("cart_list")));
        int items = driver.findElements(By.className("cart_item")).size();
        assertEquals(items, 2, "Cart count mismatch.");
        
        System.out.println("UI Flow Successful: Added 2 items and verified.");
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
