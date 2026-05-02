package com.starter.auth;

import com.starter.audit.AuditEvent;
import com.starter.audit.AuditLogService;
import com.starter.mail.EmailService;
import com.starter.setting.AppSettingService;
import com.starter.user.UserService;
import com.starter.util.LocaleUtil;
import java.io.IOException;
import java.sql.SQLException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "RegisterServlet", urlPatterns = "/register")
public class RegisterServlet extends HttpServlet {

    private final AppSettingService settingService = new AppSettingService();
    private final UserService userService = new UserService();
    private final AuditLogService auditLogService = new AuditLogService();
    private final EmailService emailService = new EmailService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            if (!settingService.isRegistrationEnabled()) {
                response.sendRedirect(request.getContextPath() + "/login.jsp");
                return;
            }
        } catch (SQLException ex) {
            throw new ServletException("Registration check failed.", ex);
        }

        String fullName = trim(request.getParameter("fullName"));
        String email = trim(request.getParameter("email"));
        String password = request.getParameter("password");
        String confirm = request.getParameter("confirmPassword");

        if (isBlank(fullName) || isBlank(email) || isBlank(password) || isBlank(confirm)) {
            forward(request, response, LocaleUtil.message(request, "register.error.required"));
            return;
        }
        if (!password.equals(confirm)) {
            forward(request, response, LocaleUtil.message(request, "register.error.password_mismatch"));
            return;
        }
        if (password.length() < 8) {
            forward(request, response, LocaleUtil.message(request, "register.error.password_short"));
            return;
        }

        try {
            String normalizedEmail = email.toLowerCase(java.util.Locale.ROOT);
            if (userService.emailExists(normalizedEmail)) {
                forward(request, response, LocaleUtil.message(request, "register.error.email_taken"));
                return;
            }
            boolean created = userService.createUser(normalizedEmail, password, fullName, "REGULAR_USER");
            if (!created) {
                forward(request, response, LocaleUtil.message(request, "common.error.db.body"));
                return;
            }
            auditLogService.log(AuditEvent.USER_CREATED, null, null, request.getRemoteAddr(), "self-registration: " + normalizedEmail);
            emailService.sendWelcomeEmail(normalizedEmail, fullName);
        } catch (SQLException ex) {
            throw new ServletException("Registration failed.", ex);
        }

        response.sendRedirect(request.getContextPath() + "/login.jsp?registered=1&lang=" + request.getParameter("lang"));
    }

    private void forward(HttpServletRequest req, HttpServletResponse res, String error)
            throws ServletException, IOException {
        req.setAttribute("errorMessage", error);
        req.getRequestDispatcher("/register.jsp").forward(req, res);
    }

    private String trim(String s) {
        return s == null ? null : s.trim();
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
