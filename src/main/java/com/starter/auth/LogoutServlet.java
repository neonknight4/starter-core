package com.starter.auth;

import com.starter.audit.AuditEvent;
import com.starter.audit.AuditLogService;
import com.starter.user.User;
import com.starter.util.LocaleUtil;
import com.starter.util.SessionKeys;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet(name = "LogoutServlet", urlPatterns = "/logout")
public class LogoutServlet extends HttpServlet {

    private final AuditLogService auditLogService = new AuditLogService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            User user = (User) session.getAttribute(SessionKeys.CURRENT_USER);
            if (user != null) {
                auditLogService.log(AuditEvent.LOGOUT, user.getId(), null, request.getRemoteAddr(), null);
            }
            session.invalidate();
        }
        response.sendRedirect(LocaleUtil.appendLanguage(request.getContextPath() + "/index.jsp", request));
    }
}
