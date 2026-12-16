package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.assertTrue;

class RegisterSeleniumTest extends BaseSeleniumTest {

    @Test
    @DisplayName("TC_SE_03: Đăng ký tài khoản mới thành công trên register.jsp (dữ liệu động)")
    void register_validUser_redirectsToLoginWithSuccess() {
        String suffix = dynamicSuffix();
        String username = "u_" + suffix;
        String email = "u_" + suffix + "@clinic.vn";

        LoginPage loginPage = new LoginPage(driver, wait);
        loginPage.open(baseUrl);
        loginPage.clickRegisterLink();

        wait.until(ExpectedConditions.urlContains("/register"));
        RegisterPage registerPage = new RegisterPage(driver, wait);
        registerPage.register(username, email, "Pass123", "Pass123");

        wait.until(ExpectedConditions.urlContains("/login?registered=true"));
        assertTrue(loginPage.getSuccessMessage().contains("Đăng ký tài khoản thành công"));
    }

    @Test
    @DisplayName("TC_SE_04: Đăng ký thất bại khi xác nhận mật khẩu không khớp")
    void register_mismatchedConfirmPassword_displaysError() {
        String suffix = dynamicSuffix();
        RegisterPage registerPage = new RegisterPage(driver, wait);
        registerPage.open(baseUrl);
        registerPage.register("ufail_" + suffix, "ufail_" + suffix + "@clinic.vn", "Pass123", "Pass999");

        assertTrue(driver.getCurrentUrl().contains("/register"));
        assertTrue(registerPage.getErrorMessage().contains("không khớp"));
    }
}
