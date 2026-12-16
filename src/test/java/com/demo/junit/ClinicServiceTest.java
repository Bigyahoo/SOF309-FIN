package com.demo.junit;

import com.demo.model.MedicalService;
import com.demo.repository.DataStore;
import com.demo.service.ClinicService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ClinicServiceTest {

    private ClinicService clinicService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        clinicService = new ClinicService();
    }

    @Test
    @DisplayName("TC_JU_07: Tạo mới dịch vụ hợp lệ và chuẩn hóa code/name/department")
    void create_validService_normalizesAndSaves() {
        MedicalService created = clinicService.create(" dv-006 ", " Đo Điện Tâm Đồ ", 200_000, 0, " Tim mạch ");

        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals("DV-006", created.getCode());
        assertEquals("Đo Điện Tâm Đồ", created.getName());
        assertEquals(200_000, created.getFee());
        assertEquals(0, created.getQuota());
        assertEquals("Tim mạch", created.getDepartment());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"DV", "DV@01", "1234567890123456", "dv-001"})
    @DisplayName("TC_JU_08: Tạo dịch vụ thất bại khi mã sai định dạng hoặc trùng mã (không phân biệt hoa/thường)")
    void create_invalidOrDuplicateCode_throwsIllegalArgumentException(String code) {
        assertThrows(
                IllegalArgumentException.class,
                () -> clinicService.create(code, "Khám Chuyên Khoa", 150_000, 10, "Nội khoa")
        );
    }

    @Test
    @DisplayName("TC_JU_09a: Tạo dịch vụ thành công tại các giá trị biên hợp lệ")
    void create_validBoundaries_succeeds() {
        MedicalService created = clinicService.create("AB1", "AB", 50_000_000, 200, "NK");
        assertNotNull(created);
        assertEquals(50_000_000, created.getFee());
        assertEquals(200, created.getQuota());
    }

    @ParameterizedTest
    @CsvSource({
            "DV-901, Tên hợp lệ, 0, 10, Nội khoa",
            "DV-902, Tên hợp lệ, -100, 10, Nội khoa",
            "DV-903, Tên hợp lệ, 50000001, 10, Nội khoa",
            "DV-904, Tên hợp lệ, 100000, -1, Nội khoa",
            "DV-905, Tên hợp lệ, 100000, 201, Nội khoa",
            "DV-906, A, 100000, 10, Nội khoa",
            "DV-907, Tên hợp lệ, 100000, 10, A"
    })
    @DisplayName("TC_JU_09b: Tạo dịch vụ thất bại khi fee, quota, name, department vượt biên")
    void create_outOfBounds_throwsIllegalArgumentException(
            String code, String name, double fee, int quota, String department) {
        assertThrows(
                IllegalArgumentException.class,
                () -> clinicService.create(code, name, fee, quota, department)
        );
    }

    @Test
    @DisplayName("TC_JU_10: Cập nhật dịch vụ giữ nguyên mã cũ thành công; ID không tồn tại ném lỗi")
    void updateAndDelete_existingAndNonExistingId() {
        MedicalService updated = clinicService.update(1, "dv-001", "Khám Nội VIP", 300_000, 25, "Nội khoa");
        assertEquals("DV-001", updated.getCode());
        assertEquals("Khám Nội VIP", updated.getName());
        assertEquals(300_000, updated.getFee());

        assertThrows(
                IllegalArgumentException.class,
                () -> clinicService.update(999, "DV-999", "Không tồn tại", 100_000, 5, "Nội khoa")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> clinicService.delete(999)
        );
    }

    @Test
    @DisplayName("TC_JU_11: Tìm kiếm dịch vụ theo từ khóa hoặc rỗng/null")
    void search_byKeywordOrEmpty_returnsExpectedResults() {
        List<MedicalService> allFromNull = clinicService.search(null);
        List<MedicalService> allFromBlank = clinicService.search("   ");
        assertEquals(5, allFromNull.size());
        assertEquals(5, allFromBlank.size());

        List<MedicalService> byCode = clinicService.search("dv-002");
        assertEquals(1, byCode.size());
        assertEquals("DV-002", byCode.get(0).getCode());

        List<MedicalService> byKeyword = clinicService.search("nội");
        assertEquals(2, byKeyword.size()); // DV-001 (Khám Nội Tổng Quát) và DV-005 (Nội Soi Dạ Dày)
    }
}
