/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Selenium Page Object for /login form authentication and CSRF verification (ST-07, ST-08).
 */
package edu.adu.lms.system.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public final class LoginPage {

    private static final By USERNAME = By.name("username");
    private static final By PASSWORD = By.name("password");
    private static final By CSRF = By.cssSelector("input[name='_csrf']");
    private static final By SUBMIT = By.cssSelector("button[type='submit']");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public LoginPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void open(String baseUrl) {
        driver.get(baseUrl + "/login");
        wait.until(ExpectedConditions.presenceOfElementLocated(CSRF));
        wait.until(ExpectedConditions.visibilityOfElementLocated(USERNAME));
    }

    public void signIn(String username, String password) {
        wait.until(ExpectedConditions.presenceOfElementLocated(CSRF));
        var u = wait.until(ExpectedConditions.visibilityOfElementLocated(USERNAME));
        u.clear();
        u.sendKeys(username);
        var p = driver.findElement(PASSWORD);
        p.clear();
        p.sendKeys(password);
        wait.until(ExpectedConditions.elementToBeClickable(SUBMIT)).click();
    }

    public void signOut() {
        By logoutBtn = By.cssSelector("form[action$='/logout'] button[type='submit']");
        wait.until(ExpectedConditions.elementToBeClickable(logoutBtn)).click();
        wait.until(ExpectedConditions.urlContains("/login?logout"));
    }
}
