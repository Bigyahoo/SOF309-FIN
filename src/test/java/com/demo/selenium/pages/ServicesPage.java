package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

public class ServicesPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By welcomeUser = By.id("welcome-user");
    private final By logoutButton = By.id("btn-logout");
    private final By serviceIdInput = By.id("service-id");
    private final By codeInput = By.id("code");
    private final By nameInput = By.id("name");
    private final By feeInput = By.id("fee");
    private final By quotaInput = By.id("quota");
    private final By departmentInput = By.id("department");
    private final By saveButton = By.id("btn-save");
    private final By searchInput = By.id("search-input");
    private final By searchButton = By.id("btn-search");
    private final By serviceRows = By.cssSelector("#service-table tbody tr");
    private final By errorMsg = By.id("error-msg");
    private final By successMsg = By.id("success-msg");

    public ServicesPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void waitUntilLoaded() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(welcomeUser));
    }

    public String getWelcomeText() {
        waitUntilLoaded();
        return driver.findElement(welcomeUser).getText();
    }

    public void fillServiceForm(String code, String name, String fee, String quota, String department) {
        driver.findElement(codeInput).clear();
        driver.findElement(codeInput).sendKeys(code);
        driver.findElement(nameInput).clear();
        driver.findElement(nameInput).sendKeys(name);
        driver.findElement(feeInput).clear();
        driver.findElement(feeInput).sendKeys(fee);
        driver.findElement(quotaInput).clear();
        driver.findElement(quotaInput).sendKeys(quota);
        driver.findElement(departmentInput).clear();
        driver.findElement(departmentInput).sendKeys(department);
    }

    public void clickSave() {
        driver.findElement(saveButton).click();
    }

    public void clickEdit(int id) {
        driver.findElement(By.id("btn-edit-" + id)).click();
    }

    public void clickDelete(int id) {
        driver.findElement(By.id("btn-delete-" + id)).click();
    }

    public void clickDeleteByCode(String code) {
        driver.findElement(By.cssSelector("tr[data-service-code='" + code + "'] button.btn-danger")).click();
    }

    public String getHiddenServiceIdValue() {
        return driver.findElement(serviceIdInput).getAttribute("value");
    }

    public void search(String keyword) {
        driver.findElement(searchInput).clear();
        driver.findElement(searchInput).sendKeys(keyword);
        driver.findElement(searchButton).click();
        wait.until(ExpectedConditions.urlContains("keyword="));
    }

    public void logout() {
        driver.findElement(logoutButton).click();
    }

    public List<WebElement> getRows() {
        return driver.findElements(serviceRows);
    }

    public boolean hasServiceCode(String code) {
        return !driver.findElements(By.cssSelector("tr[data-service-code='" + code + "']")).isEmpty();
    }

    public String getSuccessMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(successMsg)).getText();
    }

    public String getErrorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(errorMsg)).getText();
    }
}
