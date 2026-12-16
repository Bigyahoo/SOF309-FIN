package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    @Test
    @DisplayName("TC_JU_01: Đăng nhập thành công với tài khoản hợp lệ (bao gồm trim username)")
    void login_validCredentials_returnsUser() {
        User user = authService.login(" admin ", "Admin123");

        assertNotNull(user);
        assertEquals("admin", user.getUsername());
        assertEquals("ADMIN", user.getRole());
        assertTrue(user.isActive());
    }

    @ParameterizedTest
    @CsvSource({
            "admin, Wrong123",
            "unknown, Admin123",
            "'', Admin123",
            "'   ', Admin123",
            "admin, ''"
    })
    @DisplayName("TC_JU_02: Đăng nhập thất bại khi sai mật khẩu, không tồn tại hoặc rỗng")
    void login_invalidOrEmptyCredentials_returnsNull(String username, String password) {
        assertNull(authService.login(username, password));
    }

    @Test
    @DisplayName("TC_JU_02b: Đăng nhập với username hoặc password null trả về null")
    void login_nullCredentials_returnsNull() {
        assertNull(authService.login(null, "Admin123"));
        assertNull(authService.login("admin", null));
    }

    @Test
    @DisplayName("TC_JU_03: Đăng nhập với tài khoản bị khóa ném IllegalStateException")
    void login_lockedAccount_throwsIllegalStateException() {
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> authService.login("locked", "Locked123")
        );
        assertEquals("Tài khoản đã bị khóa", ex.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Abc123",
            "A1aaaaaaaaaaaaaaaaaaaaaaaaaaaaaa" // 32 ký tự
    })
    @DisplayName("TC_JU_04a: Kiểm tra mật khẩu hợp lệ tại các giá trị biên 6 và 32 ký tự")
    void isValidPassword_validBoundary_returnsTrue(String password) {
        assertTrue(authService.isValidPassword(password));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "Ab123",                              // 5 ký tự (< 6)
            "A1aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",  // 33 ký tự (> 32)
            "Abc 123",                            // chứa khoảng trắng
            "Abcdef",                             // thiếu chữ số
            "123456"                              // thiếu chữ cái
    })
    @DisplayName("TC_JU_04b: Kiểm tra mật khẩu không hợp lệ")
    void isValidPassword_invalid_returnsFalse(String password) {
        assertFalse(authService.isValidPassword(password));
    }

    @Test
    @DisplayName("TC_JU_05: Đăng ký tài khoản mới thành công")
    void register_validData_savesAndReturnsUser() {
        User created = authService.register(" new_user01 ", " newuser01@clinic.vn ", "Pass123", "Pass123");

        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals("new_user01", created.getUsername());
        assertEquals("newuser01@clinic.vn", created.getEmail());
        assertEquals("USER", created.getRole());
        assertTrue(created.isActive());
        assertNotNull(DataStore.getInstance().findUserByUsername("new_user01"));
    }

    @ParameterizedTest
    @CsvSource({
            "ab, user@clinic.vn, Pass123, Pass123",           // username < 3 ký tự
            "admin, new@clinic.vn, Pass123, Pass123",         // trùng username
            "newuser, invalid-email, Pass123, Pass123",       // email sai định dạng
            "newuser, admin@clinic.vn, Pass123, Pass123",     // trùng email
            "newuser, new@clinic.vn, 123456, 123456",         // password sai quy tắc
            "newuser, new@clinic.vn, Pass123, Pass999"        // confirmPassword không khớp
    })
    @DisplayName("TC_JU_06: Đăng ký thất bại khi vi phạm định dạng hoặc trùng dữ liệu")
    void register_invalidOrDuplicate_throwsIllegalArgumentException(
            String username, String email, String password, String confirmPassword) {
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(username, email, password, confirmPassword)
        );
    }

    @Test
    @DisplayName("Kiểm tra AuthService tương tác với DataStore qua Mockito")
    void login_withMockedDataStore_verifiesLookup() {
        DataStore mockStore = Mockito.mock(DataStore.class);
        User mockedUser = new User(10, "doctor", "doctor@clinic.vn", "Doc123", "USER", true);
        when(mockStore.findUserByUsername("doctor")).thenReturn(mockedUser);

        AuthService serviceWithMock = new AuthService(mockStore);
        User result = serviceWithMock.login("doctor", "Doc123");

        assertNotNull(result);
        assertEquals("doctor", result.getUsername());
        verify(mockStore, times(1)).findUserByUsername("doctor");
    }
}
