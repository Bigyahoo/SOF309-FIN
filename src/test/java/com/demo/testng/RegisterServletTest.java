package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.RegisterServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

@Listeners(ExtentTestNGListener.class)
public class RegisterServletTest {

    private AuthService authService;
    private RegisterServlet servlet;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        authService = mock(AuthService.class);
        servlet = new RegisterServlet(authService);
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        dispatcher = mock(RequestDispatcher.class);
        when(req.getContextPath()).thenReturn("");
    }

    @Test(groups = {"regression"}, description = "TC_NG_05a: RegisterServlet.doPost hợp lệ redirect /login?registered=true")
    public void doPost_validRegistration_redirectsToLogin() throws Exception {
        when(req.getParameter("username")).thenReturn("new_user");
        when(req.getParameter("email")).thenReturn("new@clinic.vn");
        when(req.getParameter("password")).thenReturn("Pass123");
        when(req.getParameter("confirmPassword")).thenReturn("Pass123");
        when(authService.register("new_user", "new@clinic.vn", "Pass123", "Pass123"))
                .thenReturn(new User(4, "new_user", "new@clinic.vn", "Pass123", "USER", true));

        servlet.doPost(req, resp);

        verify(authService).register("new_user", "new@clinic.vn", "Pass123", "Pass123");
        verify(resp).sendRedirect("/login?registered=true");
    }

    @Test(groups = {"regression"}, description = "TC_NG_05b: RegisterServlet.doPost lỗi validation forward về register.jsp với error")
    public void doPost_invalidRegistration_forwardsWithError() throws Exception {
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("email")).thenReturn("admin@clinic.vn");
        when(req.getParameter("password")).thenReturn("Pass123");
        when(req.getParameter("confirmPassword")).thenReturn("Pass123");
        when(authService.register("admin", "admin@clinic.vn", "Pass123", "Pass123"))
                .thenThrow(new IllegalArgumentException("Email đã được sử dụng"));
        when(req.getRequestDispatcher("/WEB-INF/views/register.jsp")).thenReturn(dispatcher);

        servlet.doPost(req, resp);

        verify(req).setAttribute("error", "Email đã được sử dụng");
        verify(dispatcher).forward(req, resp);
        verify(resp, never()).sendRedirect(anyString());
    }
}
