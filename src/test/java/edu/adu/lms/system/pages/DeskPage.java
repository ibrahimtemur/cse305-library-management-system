/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Selenium Page Object for /desk/checkout and /desk/return circulation screens (ST-09..ST-12).
 */
package edu.adu.lms.system.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public final class DeskPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public DeskPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void openCheckout(String baseUrl) {
        driver.get(baseUrl + "/desk/checkout");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("memberId")));
    }

    public void previewCheckout(String memberId, String barcode) {
        var m = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("memberId")));
        m.clear();
        m.sendKeys(memberId);
        var b = driver.findElement(By.name("barcode"));
        b.clear();
        b.sendKeys(barcode);
        driver.findElement(By.cssSelector("main form[method='get'] button[type='submit']")).click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("h1")));
    }

    public void confirmCheckout(String memberId, String barcode) {
        var submit = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("main form[method='post'][action$='/desk/checkout'] button[type='submit']")));
        submit.click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".alert")));
    }

    public void openReturn(String baseUrl) {
        driver.get(baseUrl + "/desk/return");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("barcode")));
    }

    public void previewReturn(String barcode) {
        var b = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("barcode")));
        b.clear();
        b.sendKeys(barcode);
        driver.findElement(By.cssSelector("main form[method='get'] button[type='submit']")).click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("h1")));
    }

    public void confirmReturn() {
        var submit = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("main form[method='post'][action$='/desk/return'] button[type='submit']")));
        submit.click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".alert")));
    }
}
