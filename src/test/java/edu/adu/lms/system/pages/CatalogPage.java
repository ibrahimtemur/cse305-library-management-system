/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Selenium Page Object for /catalog search and book detail pages (ST-01, ST-02, ST-15).
 */
package edu.adu.lms.system.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public final class CatalogPage {

    private static final By QUERY = By.name("q");
    private static final By SEARCH_BTN = By.cssSelector("form[action*='/catalog'] button[type='submit']");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public CatalogPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void open(String baseUrl) {
        driver.get(baseUrl + "/catalog");
        wait.until(ExpectedConditions.visibilityOfElementLocated(QUERY));
    }

    public void search(String query) {
        var input = wait.until(ExpectedConditions.visibilityOfElementLocated(QUERY));
        input.clear();
        input.sendKeys(query);
        wait.until(ExpectedConditions.elementToBeClickable(SEARCH_BTN)).click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("main")));
    }

    public void openBook(String baseUrl, String isbn13) {
        driver.get(baseUrl + "/catalog/" + isbn13);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("h1")));
    }
}
