package com.starter.auth;

import com.starter.audit.AuditEvent;
import com.starter.audit.AuditLogService;
import com.starter.user.User;
import com.starter.util.LocaleUtil;
import com.starter.util.SessionKeys;
import java.io.IOException;
import java.sql.SQLException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet(name = "LoginServlet", urlPatterns = "/login")
public class LoginServlet extends HttpServlet {

    private final AuthService authService = new AuthService();
    private final AuditLogService auditLogService = new AuditLogService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String identifier = request.getParameter("identifier");
        String password = request.getParameter("password");

        try {
            User user = authService.findByCredentials(identifier, password);
            if (user == null) {
                auditLogService.log(AuditEvent.LOGIN_FAILURE, null, null, request.getRemoteAddr(), "identifier: " + identifier);
                request.setAttribute("errorMessage", LocaleUtil.message(request, "user.login.error.invalid"));
                request.getRequestDispatcher("/login.jsp").forward(request, response);
                return;
            }
            if (user.hasEmailTokenPending()) {
                request.setAttribute("errorMessage", LocaleUtil.message(request, "login.error.email_pending"));
                request.getRequestDispatcher("/login.jsp").forward(request, response);
                return;
            }
            if (!user.isActive()) {
                auditLogService.log(AuditEvent.LOGIN_FAILURE, null, user.getId(), request.getRemoteAddr(), "inactive: " + identifier);
                request.setAttribute("errorMessage", LocaleUtil.message(request, "user.login.error.invalid"));
                request.getRequestDispatcher("/login.jsp").forward(request, response);
                return;
            }

            auditLogService.log(AuditEvent.LOGIN_SUCCESS, user.getId(), null, request.getRemoteAddr(), null);
            HttpSession old = request.getSession(false);
            if (old != null) old.invalidate();
            HttpSession session = request.getSession(true);
            session.setAttribute(SessionKeys.CURRENT_USER, user);

            String redirectTarget;
            if (user.isMustChangePassword()) {
                redirectTarget = "/user/complete-profile.jsp";
            } else if (user.getRole().isAdminAreaRole()) {
                redirectTarget = "/admin/dashboard.xhtml";
            } else {
                redirectTarget = "/user/home.jsp";
            }
            response.sendRedirect(request.getContextPath() + redirectTarget);
        } catch (SQLException ex) {
            throw new ServletException("Login failed.", ex);
        }
    }
}
