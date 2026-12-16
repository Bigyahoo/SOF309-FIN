package com.demo.testng;

import com.demo.model.MedicalService;
import com.demo.model.User;
import com.demo.service.ClinicService;
import com.demo.servlet.ServiceServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.util.List;

import static org.mockito.Mockito.*;

@Listeners(ExtentTestNGListener.class)
public class ServiceServletTest {

    private ClinicService clinicService;
    private ServiceServlet servlet;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        clinicService = mock(ClinicService.class);
        servlet = new ServiceServlet(clinicService);
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);
        when(req.getContextPath()).thenReturn("");
    }

    private void mockAuthenticatedUser() {
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser"))
                .thenReturn(new User(1, "admin", "admin@clinic.vn", "Admin123", "ADMIN", true));
    }

    @Test(groups = {"regression"}, description = "TC_NG_07: ServiceServlet.doGet khi chưa đăng nhập redirect về /login")
    public void doGet_unauthenticated_redirectsToLogin() throws Exception {
        when(req.getSession(false)).thenReturn(null);

        servlet.doGet(req, resp);

        verify(resp).sendRedirect("/login");
        verifyNoInteractions(clinicService);
    }

    @Test(groups = {"smoke"}, description = "TC_NG_08: ServiceServlet.doGet khi đã đăng nhập tìm kiếm theo keyword")
    public void doGet_authenticatedWithKeyword_searchesAndForwards() throws Exception {
        mockAuthenticatedUser();
        List<MedicalService> filtered = List.of(
                new MedicalService(1, "DV-001", "Khám Nội Tổng Quát", 250_000, 30, "Nội khoa")
        );
        when(req.getParameter("keyword")).thenReturn("Nội");
        when(clinicService.search("Nội")).thenReturn(filtered);
        when(req.getRequestDispatcher("/WEB-INF/views/services.jsp")).thenReturn(dispatcher);

        servlet.doGet(req, resp);

        verify(clinicService).search("Nội");
        verify(req).setAttribute("services", filtered);
        verify(req).setAttribute("keyword", "Nội");
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"}, description = "TC_NG_09: ServiceServlet.doPost thực hiện thêm, sửa, xóa khi đã đăng nhập")
    public void doPost_authenticatedCrud_invokesServiceMethods() throws Exception {
        mockAuthenticatedUser();
        when(req.getRequestDispatcher("/WEB-INF/views/services.jsp")).thenReturn(dispatcher);

        // 1. Create
        when(req.getParameter("action")).thenReturn("save");
        when(req.getParameter("id")).thenReturn("");
        when(req.getParameter("code")).thenReturn("DV-006");
        when(req.getParameter("name")).thenReturn("Đo Điện Tâm Đồ");
        when(req.getParameter("fee")).thenReturn("200000");
        when(req.getParameter("quota")).thenReturn("10");
        when(req.getParameter("department")).thenReturn("Tim mạch");

        servlet.doPost(req, resp);
        verify(clinicService).create("DV-006", "Đo Điện Tâm Đồ", 200_000, 10, "Tim mạch");

        // 2. Update
        when(req.getParameter("id")).thenReturn("1");
        servlet.doPost(req, resp);
        verify(clinicService).update(1, "DV-006", "Đo Điện Tâm Đồ", 200_000, 10, "Tim mạch");

        // 3. Delete
        when(req.getParameter("action")).thenReturn("delete");
        when(req.getParameter("id")).thenReturn("1");
        servlet.doPost(req, resp);
        verify(clinicService).delete(1);
    }

    @Test(groups = {"regression"}, description = "TC_NG_10: ServiceServlet.doPost khi chưa đăng nhập phải redirect /login (BR-SVC-01)")
    public void doPost_unauthenticated_mustRedirectToLogin() throws Exception {
        when(req.getSession(false)).thenReturn(null);
        when(req.getParameter("action")).thenReturn("delete");
        when(req.getParameter("id")).thenReturn("1");
        when(req.getRequestDispatcher("/WEB-INF/views/services.jsp")).thenReturn(dispatcher);

        servlet.doPost(req, resp);

        // Theo BR-SVC-01: chưa đăng nhập phải chuyển hướng /login và tuyệt đối không xóa dữ liệu.
        // Seeded Bug #2 trong ServiceServlet.doPost() thiếu kiểm tra isAuthenticated(req) nên test này sẽ fail.
        verify(resp).sendRedirect("/login");
        verify(clinicService, never()).delete(anyInt());
    }
}
