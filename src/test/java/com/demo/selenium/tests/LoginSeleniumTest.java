package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ServicesPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginSeleniumTest extends BaseSeleniumTest {

    @Test
    @DisplayName("TC_SE_01: Đăng nhập thành công trên trình duyệt với tài khoản admin")
    void login_validCredentials_redirectsToServices() {
        LoginPage loginPage = new LoginPage(driver, wait);
        loginPage.open(baseUrl);
        loginPage.login("admin", "Admin123");

        wait.until(ExpectedConditions.urlContains("/services"));
        ServicesPage servicesPage = new ServicesPage(driver, wait);
        assertTrue(servicesPage.getWelcomeText().contains("admin"));
        assertTrue(servicesPage.getRows().size() >= 5);
    }

    @Test
    @DisplayName("TC_SE_02: Đăng nhập thất bại với tài khoản bị khóa")
    void login_lockedUser_displaysErrorMessage() {
        LoginPage loginPage = new LoginPage(driver, wait);
        loginPage.open(baseUrl);
        loginPage.login("locked", "Locked123");

        assertTrue(driver.getCurrentUrl().contains("/login"));
        assertTrue(loginPage.getErrorMessage().contains("Tài khoản đã bị khóa"));
    }
}
