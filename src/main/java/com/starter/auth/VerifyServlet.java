package com.starter.auth;

import com.starter.audit.AuditEvent;
import com.starter.audit.AuditLogService;
import com.starter.user.User;
import com.starter.user.UserService;
import java.io.IOException;
import java.sql.SQLException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "VerifyServlet", urlPatterns = "/verify")
public class VerifyServlet extends HttpServlet {

    private final UserService userService = new UserService();
    private final AuditLogService auditLogService = new AuditLogService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String token = request.getParameter("token");
        if (token == null || token.isBlank()) {
            response.sendRedirect(request.getContextPath() + "/login.jsp?verify_error=1");
            return;
        }
        try {
            User user = userService.findByEmailToken(token);
            if (user == null || user.isEmailTokenExpired()) {
                response.sendRedirect(request.getContextPath() + "/login.jsp?verify_error=1");
                return;
            }
            userService.activateAccount(user.getId());
            auditLogService.log(AuditEvent.EMAIL_VERIFIED, user.getId(), null, request.getRemoteAddr(), null);
            response.sendRedirect(request.getContextPath() + "/login.jsp?verified=1");
        } catch (SQLException ex) {
            throw new ServletException("Email verification failed.", ex);
        }
    }
}
