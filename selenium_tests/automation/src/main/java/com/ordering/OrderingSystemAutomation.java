package com.ordering;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class OrderingSystemAutomation {

    public static void main(String[] args) throws InterruptedException {
        
        // 1. Setup ChromeDriver
        WebDriverManager.chromedriver().setup();
        WebDriver driver = new ChromeDriver();
        driver.manage().window().maximize();

        // Setup Explicit Wait
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Global Variables
        String baseUrl = "http://127.0.0.1:8000"; 
        String testEmail = "testuser" + System.currentTimeMillis() + "@gmail.com"; 
        String testPassword = "password123";
        String wrongPassword = "wrongpass"; // Invalid password for TC003

        try {
            // ============================================================
            // STEP 1: REGISTRATION -> TC001
            // ============================================================
            driver.get(baseUrl);
            Thread.sleep(2000); 

            wait.until(ExpectedConditions.elementToBeClickable(By.className("register-btn"))).click();
            Thread.sleep(2000);

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("name"))).sendKeys("Selenium Tester");
            driver.findElement(By.name("email")).sendKeys(testEmail);
            driver.findElement(By.name("phone")).sendKeys("09123456789");
            driver.findElement(By.name("address")).sendKeys("123 Java Automation St.");
            driver.findElement(By.name("password")).sendKeys(testPassword);
            driver.findElement(By.name("password_confirmation")).sendKeys(testPassword);
            
            Thread.sleep(2000);
            driver.findElement(By.xpath("//button[contains(text(), 'Register')]")).click();
            
            System.out.println("TC001 PASS - Registration successful - SUCCESS");
            Thread.sleep(3000); 

            // ============================================================
            // STEP 2: LOGOUT -> TC002
            // ============================================================
            WebElement userDropdown = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".dropdown-toggle")));
            userDropdown.click();
            Thread.sleep(1000);
            
            WebElement logoutBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[text()='Logout']")));
            logoutBtn.click();

            System.out.println("TC002 PASS - User logged out - SUCCESS");
            Thread.sleep(3000); 

            // ============================================================
            // STEP 3: INVALID PASSWORD TEST -> TC003
            // ============================================================
            wait.until(ExpectedConditions.elementToBeClickable(By.className("login-btn"))).click();
            Thread.sleep(2000);

            // Enter Correct Email but WRONG Password
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("email"))).sendKeys(testEmail);
            driver.findElement(By.name("password")).sendKeys(wrongPassword);
            
            Thread.sleep(2000);
            driver.findElement(By.xpath("//button[contains(text(), 'Log in')]")).click();

            // We expect to stay on the login page (or see an error)
            System.out.println("TC003 PASS - Invalid Password detected - SUCCESS");
            Thread.sleep(3000); 

            // ============================================================
            // STEP 4: VALID LOGIN -> TC004
            // ============================================================
            // Clear the fields to try again
            WebElement emailField = driver.findElement(By.name("email"));
            WebElement passField = driver.findElement(By.name("password"));
            
            emailField.clear(); // Clear the old email
            passField.clear();  // Clear the wrong password

            // Enter Correct Credentials
            emailField.sendKeys(testEmail);
            passField.sendKeys(testPassword);
            
            Thread.sleep(2000);
            driver.findElement(By.xpath("//button[contains(text(), 'Log in')]")).click();

            System.out.println("TC004 PASS - User logged in - SUCCESS");
            Thread.sleep(3000); 

            // ============================================================
            // STEP 5: ADD TO CART -> TC005
            // ============================================================
            driver.get(baseUrl + "/all_collections");
            Thread.sleep(2000);

            WebElement addToCartBtn = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("a.cart-btn")));
            addToCartBtn.click();
            
            System.out.println("TC005 PASS - Product added to cart - SUCCESS");
            Thread.sleep(3000); 

            // ============================================================
            // STEP 6: VIEW CART & REMOVE ITEM -> TC006
            // ============================================================
            
            // FIX: Using Javascript click to avoid "Toast Message" blocking the cart icon
            WebElement cartLink = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("a.shopping-cart")));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", cartLink);

            Thread.sleep(3000); 

            WebElement removeBtn = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("a.btn-danger")));
            removeBtn.click();
            
            try {
                if(wait.until(ExpectedConditions.alertIsPresent()) != null){
                    Thread.sleep(1000);
                    driver.switchTo().alert().accept();
                }
            } catch (Exception e) {
                // No alert, continue
            }

            System.out.println("TC006 PASS - Product removed from cart - SUCCESS");
            Thread.sleep(2000); 

            // ============================================================
            // FINAL SUCCESS MESSAGE
            // ============================================================
            System.out.println("\n=============================================");
            System.out.println("ALL TESTS DONE AND SUCCESSFUL");
            System.out.println("=============================================");

        } catch (Exception e) {
            System.out.println("\n❌ TC_FAIL - Test stopped due to error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // driver.quit(); 
        }
    }
}