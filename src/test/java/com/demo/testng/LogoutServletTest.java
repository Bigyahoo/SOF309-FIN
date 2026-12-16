package com.demo.testng;

import com.demo.servlet.LogoutServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

@Listeners(ExtentTestNGListener.class)
public class LogoutServletTest {

    private LogoutServlet servlet;
    private HttpServletRequest req;
    private HttpServletResponse resp;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        servlet = new LogoutServlet();
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        when(req.getContextPath()).thenReturn("");
    }

    @Test(groups = {"smoke"}, description = "TC_NG_06: LogoutServlet.doGet hủy session và redirect về /login")
    public void doGet_withActiveSession_invalidatesSessionAndRedirects() throws Exception {
        HttpSession session = mock(HttpSession.class);
        when(req.getSession(false)).thenReturn(session);

        servlet.doGet(req, resp);

        verify(session).invalidate();
        verify(resp).sendRedirect("/login");
    }
}
