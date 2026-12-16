package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.LoginServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

@Listeners(ExtentTestNGListener.class)
public class LoginServletTest {

    private AuthService authService;
    private LoginServlet servlet;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        authService = mock(AuthService.class);
        servlet = new LoginServlet(authService);
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        dispatcher = mock(RequestDispatcher.class);
        when(req.getContextPath()).thenReturn("");
    }

    @Test(groups = {"smoke"}, description = "TC_NG_01: LoginServlet.doGet khi chưa đăng nhập forward về login.jsp")
    public void doGet_unauthenticated_forwardsToLoginJsp() throws Exception {
        when(req.getSession(false)).thenReturn(null);
        when(req.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);

        servlet.doGet(req, resp);

        verify(dispatcher).forward(req, resp);
        verify(resp, never()).sendRedirect(anyString());
    }

    @Test(groups = {"regression"}, description = "TC_NG_02: LoginServlet.doGet khi đã đăng nhập redirect tới /services")
    public void doGet_authenticated_redirectsToServices() throws Exception {
        HttpSession session = mock(HttpSession.class);
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(new User(1, "admin", "admin@clinic.vn", "Admin123", "ADMIN", true));

        servlet.doGet(req, resp);

        verify(resp).sendRedirect("/services");
        verify(req, never()).getRequestDispatcher(anyString());
    }

    @Test(groups = {"smoke"}, description = "TC_NG_03: LoginServlet.doPost đăng nhập thành công tạo session và redirect /services")
    public void doPost_validCredentials_createsSessionAndRedirects() throws Exception {
        User user = new User(1, "admin", "admin@clinic.vn", "Admin123", "ADMIN", true);
        HttpSession session = mock(HttpSession.class);

        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("Admin123");
        when(authService.login("admin", "Admin123")).thenReturn(user);
        when(req.getSession(true)).thenReturn(session);

        servlet.doPost(req, resp);

        verify(session).setAttribute("currentUser", user);
        verify(resp).sendRedirect("/services");
    }

    @Test(groups = {"regression"}, description = "TC_NG_04: LoginServlet.doPost sai thông tin hoặc tài khoản bị khóa forward về login.jsp với error")
    public void doPost_invalidOrLocked_forwardsWithError() throws Exception {
        when(req.getParameter("username")).thenReturn("locked");
        when(req.getParameter("password")).thenReturn("Locked123");
        when(authService.login("locked", "Locked123")).thenThrow(new IllegalStateException("Tài khoản đã bị khóa"));
        when(req.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);

        servlet.doPost(req, resp);

        verify(req).setAttribute("error", "Tài khoản đã bị khóa");
        verify(dispatcher).forward(req, resp);
        verify(resp, never()).sendRedirect(anyString());
    }
}
