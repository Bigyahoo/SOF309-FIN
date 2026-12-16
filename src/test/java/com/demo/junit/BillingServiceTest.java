package com.demo.junit;

import com.demo.repository.DataStore;
import com.demo.service.BillingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class BillingServiceTest {

    private BillingService billingService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        billingService = new BillingService();
    }

    @ParameterizedTest
    @CsvSource({
            "0, 1, ''",
            "-50000, 2, ''",
            "100000, 0, ''",
            "100000, 51, ''",
            "100000, 1, PROMO50"
    })
    @DisplayName("TC_JU_12: Kiểm tra đầu vào calculateBill không hợp lệ ném IllegalArgumentException")
    void calculateBill_invalidInputs_throwsIllegalArgumentException(double fee, int qty, String insuranceCode) {
        String code = insuranceCode.isEmpty() ? null : insuranceCode;
        assertThrows(
                IllegalArgumentException.class,
                () -> billingService.calculateBill(fee, qty, code)
        );
    }

    @ParameterizedTest
    @CsvSource({
            "100000, 1, 100000",
            "100000, 2, 200000",
            "100000, 3, 270000",
            "100000, 5, 450000",
            "100000, 6, 510000",
            "100000, 50, 4250000"
    })
    @DisplayName("TC_JU_13: Tính viện phí giảm giá theo gói số lượt (0%, 10%, 15%) không bảo hiểm")
    void calculateBill_bulkDiscountOnly_returnsExpectedTotal(double fee, int qty, double expected) {
        assertEquals(expected, billingService.calculateBill(fee, qty, null));
    }

    @ParameterizedTest
    @CsvSource({
            "500000, 3, bhyt20, 1080000",   // afterBulk = 1,350,000 -> giảm 20% = 270,000 -> 1,080,000
            "1000000, 6, BHYT20, 4500000",  // afterBulk = 5,100,000 -> 20% = 1,020,000 nhưng trần 600,000 -> 4,500,000
            "100000, 1, vipcare, 70000",    // afterBulk = 100,000 -> giảm 30% = 30,000 -> 70,000
            "1000000, 6, VIPCARE, 3900000"  // afterBulk = 5,100,000 -> 30% = 1,530,000 nhưng trần 1,200,000 -> 3,900,000
    })
    @DisplayName("TC_JU_14: Áp dụng mã BHYT20 (đủ ngưỡng & chạm trần) và VIPCARE")
    void calculateBill_validInsuranceCodes_returnsExpectedTotal(
            double fee, int qty, String insuranceCode, double expected) {
        assertEquals(expected, billingService.calculateBill(fee, qty, insuranceCode));
    }

    @Test
    @DisplayName("TC_JU_15: BHYT20 khi subtotal >= 1.000.000 nhưng afterBulk < 1.000.000 không được giảm thêm (BR-BILL-03)")
    void calculateBill_bhyt20_afterBulkBelowThreshold_noInsuranceDiscount() {
        // subtotal = 350,000 * 3 = 1,050,000; bulkDiscount 10% -> afterBulk = 945,000 (< 1,000,000)
        // Theo BR-BILL-03: không áp dụng BHYT20, kết quả phải là 945,000.
        // Seeded Bug #1 trong BillingService kiểm tra subtotal >= 1,000,000 nên sẽ fail test này.
        double actual = billingService.calculateBill(350_000, 3, "BHYT20");
        assertEquals(945_000, actual);
    }
}
