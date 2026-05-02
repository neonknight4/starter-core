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

            boolean sendVerification = emailService.isConfigured() && settingService.isEmailVerificationEnabled();
            long userId = userService.registerUser(normalizedEmail, password, fullName, !sendVerification);
            auditLogService.log(AuditEvent.USER_CREATED, null, userId, request.getRemoteAddr(), "self-registration: " + normalizedEmail);

            String redirectSuffix;
            if (sendVerification) {
                String token = userService.generateEmailToken(userId);
                String verifyUrl = buildBaseUrl(request) + "/verify?token=" + token;
                emailService.sendVerificationEmail(normalizedEmail, fullName, verifyUrl);
                redirectSuffix = "registered=1&verify=1";
            } else {
                redirectSuffix = "registered=1";
            }

            String lang = request.getParameter("lang");
            response.sendRedirect(request.getContextPath() + "/login.jsp?" + redirectSuffix
                    + (lang != null ? "&lang=" + lang : ""));
        } catch (SQLException ex) {
            throw new ServletException("Registration failed.", ex);
        }
    }

    private String buildBaseUrl(HttpServletRequest req) {
        String scheme = req.getScheme();
        int port = req.getServerPort();
        StringBuilder sb = new StringBuilder(scheme).append("://").append(req.getServerName());
        boolean defaultPort = ("https".equals(scheme) && port == 443) || ("http".equals(scheme) && port == 80);
        if (!defaultPort) sb.append(":").append(port);
        return sb.append(req.getContextPath()).toString();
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
