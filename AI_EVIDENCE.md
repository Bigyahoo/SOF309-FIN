# AI_EVIDENCE.md — Test Plan (Y2) & Minh chứng 5 Giai đoạn AI (Y6)

## Phần 1: Test Plan Ngắn gọn (Y2)
- **Phạm vi kiểm thử:** `AuthService`, `ClinicService`, `BillingService` (JUnit 5); `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `ServiceServlet` (TestNG + Mockito); Luồng E2E `login.jsp`, `register.jsp`, `services.jsp` (Selenium POM).
- **Môi trường:** Java 17, Maven 3.9+, Embedded Tomcat 10.1, Chrome/Headless Chrome.
- **Tiêu chí hoàn thành:** Đạt ≥ 28 Test Case, chạy xanh trên GitHub Actions, báo cáo đầy đủ các bug phát hiện được so với `BUSINESS_RULES.md`.

---

## Phần 2: Minh chứng 5 Giai đoạn Sử dụng AI (Y6)

### Giai đoạn 1: Phân tích `BUSINESS_RULES.md` & Thiết kế Test Case
- **Prompt đã dùng:**
  > *"Pretend you're an senior software engineer. Your current job: Analyze BUSINESS_RULES.md, pom.xml and EXAMPLE_testcase.md then create testcase.md with at least 12 Junit testcases, 8 testng test cases and 8 selenium test cases. You are allowed to view the main folder but CANNOT modify them."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - **Điểm AI làm tốt:** Đọc đầy đủ `BUSINESS_RULES.md`, `pom.xml`, `EXAMPLE_testcase.md` và đối chiếu chỉ-đọc với `src/main/` (`users.csv`, `services.csv`, Services, Servlets, JSP). Tạo [testcase.md](file:///c:/Users/kimba/Documents/GitHub/SOF309-FIN/testcase.md) với **34 Test Case** (15 JUnit 5, 10 TestNG gồm 4 `smoke` + 6 `regression`, 9 Selenium POM), nhận diện sẵn 3 sai khác giữa code và đặc tả.
  - **Kiểm tra & hiệu chỉnh:** Rà soát lại tên selector trên JSP (`#username`, `#password`, `#btn-login`, `#service-id`, `#btn-edit-{id}`, `#btn-delete-{id}`) và các ngưỡng biên trong `BR-BILL-02`, `BR-BILL-03`, `BR-SVC-04`, `BR-SVC-05`.

### Giai đoạn 2: Sinh code JUnit 5 (Service & Biên)
- **Prompt đã dùng:**
  > *"Your job now is to create test classes in the src\test folder ... JUnit 5 (src/test/java/com/demo/junit/): Viết Unit Test cho cả 3 class AuthService, ClinicService, BillingService (bao gồm case hợp lệ, không hợp lệ và giá trị biên). Khuyến khích dùng @ParameterizedTest, @BeforeEach (gọi DataStore.getInstance().reset()), Assertions và Mockito khi cần."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - **Điểm AI làm tốt:** Sinh 3 lớp [AuthServiceTest.java](file:///c:/Users/kimba/Documents/GitHub/SOF309-FIN/src/test/java/com/demo/junit/AuthServiceTest.java), [ClinicServiceTest.java](file:///c:/Users/kimba/Documents/GitHub/SOF309-FIN/src/test/java/com/demo/junit/ClinicServiceTest.java), [BillingServiceTest.java](file:///c:/Users/kimba/Documents/GitHub/SOF309-FIN/src/test/java/com/demo/junit/BillingServiceTest.java) dùng `@BeforeEach` reset `DataStore`, `@ParameterizedTest` (`@CsvSource`, `@ValueSource`, `@NullAndEmptySource`) và Mockito.
  - **Kết quả chạy thực tế (`mvn test -Pjunit`):** **58** test cases chạy (**57 Pass, 1 Fail** tại `BillingServiceTest.calculateBill_bhyt20_afterBulkBelowThreshold_noInsuranceDiscount` do phát hiện Bug #1).

### Giai đoạn 3: Sinh code TestNG + Mockito (Servlet & `smoke`)
- **Prompt đã dùng:**
  > *"TestNG (src/test/java/com/demo/testng/ + testng.xml): Viết test cho tầng Servlet (LoginServlet, RegisterServlet, LogoutServlet, ServiceServlet) bằng cách mock HttpServletRequest, HttpServletResponse, HttpSession, RequestDispatcher. Phân nhóm test rõ ràng với groups = {"smoke", "regression"} (ít nhất 3 Test Cases thuộc group smoke) và cấu hình testng.xml để chạy được riêng group smoke."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - **Điểm AI làm tốt:** Sinh 4 lớp test Servlet ([LoginServletTest.java](file:///c:/Users/kimba/Documents/GitHub/SOF309-FIN/src/test/java/com/demo/testng/LoginServletTest.java), [RegisterServletTest.java](file:///c:/Users/kimba/Documents/GitHub/SOF309-FIN/src/test/java/com/demo/testng/RegisterServletTest.java), [LogoutServletTest.java](file:///c:/Users/kimba/Documents/GitHub/SOF309-FIN/src/test/java/com/demo/testng/LogoutServletTest.java), [ServiceServletTest.java](file:///c:/Users/kimba/Documents/GitHub/SOF309-FIN/src/test/java/com/demo/testng/ServiceServletTest.java)), tạo [ExtentTestNGListener.java](file:///c:/Users/kimba/Documents/GitHub/SOF309-FIN/src/test/java/com/demo/testng/ExtentTestNGListener.java) xuất báo cáo `target/extent-reports/testng-extent-report.html` và cấu hình [testng.xml](file:///c:/Users/kimba/Documents/GitHub/SOF309-FIN/testng.xml) lọc nhóm `smoke`.
  - **Kết quả chạy thực tế:** `mvn test -Ptestng -Dgroups=smoke` đạt **4/4 Pass**; `mvn test -Dgroups=smoke,regression` chạy **11** tests (**10 Pass, 1 Fail** tại `ServiceServletTest.doPost_unauthenticated_mustRedirectToLogin` do phát hiện Bug #2).

### Giai đoạn 4: Sinh code Selenium POM + Screenshot/ExtentReport
- **Prompt đã dùng:**
  > *"Selenium WebDriver (src/test/java/com/demo/selenium/): Áp dụng mô hình Page Object Model (POM) (pages/ và tests/). Kiểm thử tự động đầy đủ 3 luồng giao diện: Đăng ký (/register — ≥ 2 TC), Đăng nhập (/login — ≥ 2 TC), và CRUD + Tìm kiếm Dịch vụ khám (/services — ≥ 4 TC)."*
  > Và yêu cầu mở rộng: *"Yêu cầu 3: Xuất Test Report ... kèm ảnh chụp màn hình ... Thiết kế dữ liệu test độc lập/động (gắn timestamp)..."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - **Điểm AI làm tốt:** Tách rõ `pages/` ([LoginPage.java](file:///c:/Users/kimba/Documents/GitHub/SOF309-FIN/src/test/java/com/demo/selenium/pages/LoginPage.java), [RegisterPage.java](file:///c:/Users/kimba/Documents/GitHub/SOF309-FIN/src/test/java/com/demo/selenium/pages/RegisterPage.java), [ServicesPage.java](file:///c:/Users/kimba/Documents/GitHub/SOF309-FIN/src/test/java/com/demo/selenium/pages/ServicesPage.java)) và `tests/` ([BaseSeleniumTest.java](file:///c:/Users/kimba/Documents/GitHub/SOF309-FIN/src/test/java/com/demo/selenium/tests/BaseSeleniumTest.java), [RegisterSeleniumTest.java](file:///c:/Users/kimba/Documents/GitHub/SOF309-FIN/src/test/java/com/demo/selenium/tests/RegisterSeleniumTest.java), [LoginSeleniumTest.java](file:///c:/Users/kimba/Documents/GitHub/SOF309-FIN/src/test/java/com/demo/selenium/tests/LoginSeleniumTest.java), [ServicesSeleniumTest.java](file:///c:/Users/kimba/Documents/GitHub/SOF309-FIN/src/test/java/com/demo/selenium/tests/ServicesSeleniumTest.java)), tự động chụp 9 ảnh màn hình vào `target/screenshots/` và nhúng vào `target/extent-reports/selenium-extent-report.html`.
  - **Điểm phải sửa trong quá trình chạy kiểm chứng:** Khi chuyển sang dùng dữ liệu động (`DEL-<6 số timestamp>`) trong `ServicesSeleniumTest.deleteServiceAndLogout_removesRowAndInvalidatesSession`, lần chạy đầu bị fail vì gọi `hasServiceCode(code)` ngay sau `clickSave()` trước khi trang reload xong. Đã bổ sung chờ `servicesPage.getSuccessMessage()` trước khi kiểm tra bảng và chạy lại đạt Pass (`1/1`).

### Giai đoạn 5: Đối soát Bug thực tế & Hoàn thiện CI/CD
- **Các bug phát hiện được (Fail đúng theo `BUSINESS_RULES.md`):**
  1. **Bug #1 — `BillingService.calculateBill` (`BR-BILL-03`)**: Ở [BillingService.java](file:///c:/Users/kimba/Documents/GitHub/SOF309-FIN/src/main/java/com/demo/service/BillingService.java#L47-L48), code kiểm tra `subtotal >= 1_000_000` thay vì `afterBulk >= 1_000_000`. Khi `fee=350_000, qty=3, insuranceCode="BHYT20"`, `afterBulk = 945_000` (< 1.000.000) nhưng vẫn bị giảm thêm 20% thành `756_000` (bắt được qua `BillingServiceTest`).
  2. **Bug #2 — `ServiceServlet.doPost` (`BR-SVC-01`)**: Ở [ServiceServlet.java](file:///c:/Users/kimba/Documents/GitHub/SOF309-FIN/src/main/java/com/demo/servlet/ServiceServlet.java#L46-L47), `doPost()` thiếu kiểm tra `isAuthenticated(req)`, cho phép request POST chưa đăng nhập thực hiện thêm/sửa/xóa thay vì redirect `/login` (bắt được qua `ServiceServletTest`).
  3. **Bug #3 — `services.jsp` form cập nhật (`BR-SVC-07`)**: Ở [services.jsp](file:///c:/Users/kimba/Documents/GitHub/SOF309-FIN/src/main/webapp/WEB-INF/views/services.jsp#L52-L53), input ẩn `#service-id` đặt `name="serviceId"` trong khi `ServiceServlet.doPost()` đọc `req.getParameter("id")`, khiến thao tác Sửa bị hiểu nhầm thành Tạo mới và báo lỗi trùng mã (bắt được qua `ServicesSeleniumTest.updateService_viaEditButton_updatesExistingRecord`).
- **Hoàn thiện script hỗ trợ & CI/CD (GitHub Actions):**
  - Tạo [ci.yml](file:///c:/Users/kimba/Documents/GitHub/SOF309-FIN/.github/workflows/ci.yml) chạy tự động khi `push` / `pull_request` (chạy riêng `smoke`, chạy JUnit/TestNG/Selenium headless và upload `target/surefire-reports/`, `target/extent-reports/`, `target/screenshots/` lên Artifacts).
  - Tạo [test.ps1](file:///c:/Users/kimba/Documents/GitHub/SOF309-FIN/test.ps1) và [tomcat.ps1](file:///c:/Users/kimba/Documents/GitHub/SOF309-FIN/tomcat.ps1); phát hiện và sửa lỗi `503 Servlet [jsp] is currently unavailable` khi dùng `mvn exec:java` bằng cách khởi chạy `AppServer` qua tiến trình `java -cp ...` độc lập (đã kiểm chứng `/login` trả về HTTP `200`).
