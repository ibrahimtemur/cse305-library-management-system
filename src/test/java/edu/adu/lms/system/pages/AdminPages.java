/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Selenium Page Object for /admin/dashboard, /admin/reports/overdue, /desk/fines, and /desk/reservations (ST-17..ST-24).
 */
package edu.adu.lms.system.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public final class AdminPages {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public AdminPages(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void openDashboard(String baseUrl) {
        driver.get(baseUrl + "/admin/dashboard");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("h1")));
    }

    public void openOverdueReport(String baseUrl) {
        driver.get(baseUrl + "/admin/reports/overdue");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("h1")));
    }

    public void openFines(String baseUrl) {
        driver.get(baseUrl + "/desk/fines");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("h1")));
    }

    public void openReservations(String baseUrl) {
        driver.get(baseUrl + "/desk/reservations");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("h1")));
    }

    public void openMemberAccount(String baseUrl) {
        driver.get(baseUrl + "/me/account");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("h1")));
    }

    public void openNotifications(String baseUrl) {
        driver.get(baseUrl + "/me/notifications");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("h1")));
    }
}
