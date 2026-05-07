package com.starter.auth;

import com.starter.api.BaseApiServlet;
import com.starter.audit.AuditEvent;
import com.starter.audit.AuditLogService;
import com.starter.mail.EmailService;
import com.starter.setting.AppSettingService;
import com.starter.user.UserService;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * POST /api/auth/register — self-registration (requires registration enabled in settings)
 *
 * Body: { "email": "...", "password": "...", "fullName": "..." (optional) }
 * Response: { "requiresVerification": boolean }
 */
@WebServlet(name = "ApiRegisterServlet", urlPatterns = "/api/auth/register")
public class ApiRegisterServlet extends BaseApiServlet {

    private final AppSettingService settingService = new AppSettingService();
    private final UserService userService = new UserService();
    private final AuditLogService auditLogService = new AuditLogService();
    private final EmailService emailService = new EmailService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try {
            if (!settingService.isRegistrationEnabled()) {
                error(res, 403, "Registration is currently disabled.");
                return;
            }
        } catch (SQLException ex) {
            error(res, 500, "Internal server error.");
            return;
        }

        RegisterRequest body;
        try {
            body = parseBody(req, RegisterRequest.class);
        } catch (Exception ex) {
            error(res, 400, "Invalid request body.");
            return;
        }

        if (isBlank(body.email) || isBlank(body.password)) {
            error(res, 400, "email and password are required.");
            return;
        }
        if (body.password.length() < 8) {
            error(res, 422, "Password must be at least 8 characters.");
            return;
        }

        try {
            String email = body.email.trim().toLowerCase(java.util.Locale.ROOT);
            String fullName = body.fullName == null ? null : body.fullName.trim();

            if (userService.emailExists(email)) {
                error(res, 409, "Email already in use.");
                return;
            }

            boolean sendVerification = emailService.isConfigured() && settingService.isEmailVerificationEnabled();
            long userId = userService.registerUser(email, body.password, fullName, !sendVerification);
            auditLogService.log(AuditEvent.USER_CREATED, null, userId, clientIp(req), "api self-registration: " + email);

            if (sendVerification) {
                String token = userService.generateEmailToken(userId);
                String verifyUrl = buildBaseUrl(req) + "/verify?token=" + token;
                emailService.sendVerificationEmail(email, fullName != null ? fullName : email, verifyUrl);
            }

            ok(res, Map.of("requiresVerification", sendVerification));
        } catch (SQLException ex) {
            error(res, 500, "Internal server error.");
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

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    public static class RegisterRequest {
        public String email;
        public String password;
        public String fullName;
    }
}
