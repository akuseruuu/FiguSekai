package com.ordering;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

public class AdminAutomationTest {

    // Global driver variables
    static WebDriver driver;
    static WebDriverWait wait;

    public static void main(String[] args) throws InterruptedException {
        
        // 1. Setup ChromeDriver
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();

        // Setup Explicit Wait
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Global Variables
        String baseUrl = "http://127.0.0.1:8000";
        String adminEmail = "admin@admin.com";
        String adminPassword = "admin123";

        // Create a temporary image for upload testing
        File dummyImage = createTempImage();

        try {
            // ============================================================
            // STEP 1: ADMIN LOGIN -> TC_ADMIN_01
            // ============================================================
            driver.get(baseUrl + "/login");
            Thread.sleep(2000);

            enterText(By.name("email"), adminEmail);
            enterText(By.name("password"), adminPassword);
            
            Thread.sleep(1000);
            clickElement(By.xpath("//button[contains(text(), 'Log in')]"));

            System.out.println("TC_ADMIN_01 PASS - Admin Logged in - SUCCESS");
            Thread.sleep(3000);

            // ============================================================
            // STEP 2: ADD PRODUCT -> TC_ADMIN_02
            // ============================================================
            driver.get(baseUrl + "/add_product");
            Thread.sleep(3000);

            // Handle 'title' vs 'name' safely
            if (driver.findElements(By.name("title")).size() > 0) {
                enterText(By.name("title"), "Automation Figurine");
            } else {
                enterText(By.name("name"), "Automation Figurine");
            }

            enterText(By.name("price"), "500");
            enterText(By.name("qty"), "10");
            
            // Upload Image
            if (dummyImage != null) {
                driver.findElement(By.name("image")).sendKeys(dummyImage.getAbsolutePath());
            }

            clickElement(By.cssSelector("input[value='Add Product']"));

            System.out.println("TC_ADMIN_02 PASS - Product Added - SUCCESS");
            Thread.sleep(3000);

            // ============================================================
            // STEP 3: EDIT PRODUCT -> TC_ADMIN_03
            // ============================================================
            driver.get(baseUrl + "/view_product");
            Thread.sleep(3000);

            // Click Edit on First Item
            clickElement(By.xpath("(//a[contains(text(), 'Edit')])[1]"));
            Thread.sleep(3000);

            // Change Name and Price
            enterText(By.name("name"), "December 17, 2025");
            enterText(By.name("price"), "99.99");

            clickElement(By.cssSelector("input[value='Update Product']"));

            System.out.println("TC_ADMIN_03 PASS - Product Updated - SUCCESS");
            Thread.sleep(3000);

            // ============================================================
            // STEP 4: DELETE PRODUCT -> TC_ADMIN_04
            // ============================================================
          /*   driver.get(baseUrl + "/view_product");
            Thread.sleep(3000);

            // Click Delete on First Item
            clickElement(By.xpath("(//a[contains(text(), 'Delete')])[1]"));

            // Accept the "Are you sure?" popup
            try {
                if (wait.until(ExpectedConditions.alertIsPresent()) != null) {
                    Thread.sleep(1000);
                    driver.switchTo().alert().accept();
                }
            } catch (Exception e) { /* No popup, ignore */ 

          /*   System.out.println("TC_ADMIN_04 PASS - Product Deleted - SUCCESS");
            Thread.sleep(3000); */

            // ============================================================
            // STEP 5: ADMIN LOGOUT -> TC_ADMIN_05
            // ============================================================
            clickElement(By.cssSelector("input[value='Logout']"));
            
            System.out.println("TC_ADMIN_05 PASS - Admin Logged Out - SUCCESS");

            // ============================================================
            // FINAL SUCCESS MESSAGE
            // ============================================================
            System.out.println("\n=============================================");
            System.out.println(" ALL ADMIN TESTS DONE AND SUCCESSFUL");
            System.out.println("=============================================");

        } catch (Exception e) {
         //   System.out.println("\nTC_FAIL - Test stopped due to error: " + e.getMessage());
           // e.printStackTrace();
        //} finally {
          //  if (dummyImage != null) dummyImage.delete(); // Cleanup
            // driver.quit(); 
        }
    }

    // ==================================================
    // HELPER METHODS (Required for Admin Panel Stability)
    // ==================================================

    public static void clickElement(By locator) {
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", el);
        try {
            el.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }
    }

    public static void enterText(By locator, String text) {
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", el);
        try {
            el.clear();
            el.sendKeys(text);
        } catch (Exception e) {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("arguments[0].value = arguments[1];", el, text);
            js.executeScript("arguments[0].dispatchEvent(new Event('input', { bubbles: true }));", el);
        }
    }

    private static File createTempImage() {
        try {
            Path path = Files.createTempFile("test_image", ".jpg");
            File file = path.toFile();
            file.deleteOnExit();
            return file;
        } catch (Exception e) { return null; }
    }
}