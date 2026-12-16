package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ServicesPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.*;

class ServicesSeleniumTest extends BaseSeleniumTest {

    private ServicesPage loginAsAdmin() {
        LoginPage loginPage = new LoginPage(driver, wait);
        loginPage.open(baseUrl);
        loginPage.login("admin", "Admin123");
        wait.until(ExpectedConditions.urlContains("/services"));
        ServicesPage servicesPage = new ServicesPage(driver, wait);
        servicesPage.waitUntilLoaded();
        return servicesPage;
    }

    @Test
    @DisplayName("TC_SE_05: Chặn truy cập trực tiếp /services khi chưa đăng nhập")
    void openServices_unauthenticated_redirectsToLogin() {
        driver.get(baseUrl + "/services");
        wait.until(ExpectedConditions.urlContains("/login"));
        assertTrue(driver.getCurrentUrl().contains("/login"));
    }

    @Test
    @DisplayName("TC_SE_06: Thêm mới dịch vụ hợp lệ với mã động trên services.jsp")
    void createService_validInput_addsRowToTable() {
        String code = "DV-" + dynamicSuffix();
        ServicesPage servicesPage = loginAsAdmin();
        servicesPage.fillServiceForm(code, "Đo Điện Tâm Đồ", "200000", "10", "Tim mạch");
        servicesPage.clickSave();

        assertTrue(servicesPage.getSuccessMessage().contains("Thêm dịch vụ mới thành công"));
        assertTrue(servicesPage.hasServiceCode(code));
    }

    @Test
    @DisplayName("TC_SE_07: Tìm kiếm dịch vụ theo từ khóa trên services.jsp")
    void searchService_byKeyword_filtersTableRows() {
        ServicesPage servicesPage = loginAsAdmin();
        servicesPage.search("Siêu Âm");

        assertEquals(1, servicesPage.getRows().size());
        assertTrue(servicesPage.hasServiceCode("DV-002"));
    }

    @Test
    @DisplayName("TC_SE_08: Cập nhật dịch vụ bằng nút Sửa trên services.jsp (BR-SVC-07)")
    void updateService_viaEditButton_updatesExistingRecord() {
        ServicesPage servicesPage = loginAsAdmin();
        servicesPage.clickEdit(1);
        assertEquals("1", servicesPage.getHiddenServiceIdValue());

        servicesPage.fillServiceForm("DV-001", "Khám Nội Tổng Quát VIP", "300000", "25", "Nội khoa");
        servicesPage.clickSave();

        // Theo BR-SVC-07: phải cập nhật bản ghi ID 1 và hiển thị thông báo cập nhật thành công.
        // Seeded Bug #3 trong services.jsp: input #service-id dùng name="serviceId" thay vì name="id",
        // nên ServiceServlet.doPost() hiểu nhầm là tạo mới và báo lỗi trùng mã DV-001 -> test này sẽ fail.
        assertTrue(servicesPage.getSuccessMessage().contains("Cập nhật dịch vụ thành công"));
    }

    @Test
    @DisplayName("TC_SE_09: Xóa dịch vụ động vừa tạo và Đăng xuất khỏi hệ thống")
    void deleteServiceAndLogout_removesRowAndInvalidatesSession() {
        String code = "DEL-" + dynamicSuffix();
        ServicesPage servicesPage = loginAsAdmin();
        servicesPage.fillServiceForm(code, "Dịch vụ xóa tạm", "150000", "5", "Nội khoa");
        servicesPage.clickSave();
        assertTrue(servicesPage.getSuccessMessage().contains("Thêm dịch vụ mới thành công"));
        assertTrue(servicesPage.hasServiceCode(code));

        servicesPage.clickDeleteByCode(code);
        assertTrue(servicesPage.getSuccessMessage().contains("Đã xóa dịch vụ thành công"));
        assertFalse(servicesPage.hasServiceCode(code));

        servicesPage.logout();
        wait.until(ExpectedConditions.urlContains("/login"));

        driver.get(baseUrl + "/services");
        wait.until(ExpectedConditions.urlContains("/login"));
        assertTrue(driver.getCurrentUrl().contains("/login"));
    }
}
