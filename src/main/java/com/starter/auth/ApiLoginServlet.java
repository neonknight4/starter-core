package com.starter.auth;

import com.starter.api.BaseApiServlet;
import com.starter.api.token.ApiTokenService;
import com.starter.audit.AuditEvent;
import com.starter.audit.AuditLogService;
import com.starter.user.User;
import com.starter.user.UserResponse;
import com.starter.user.avatar.UserAvatarDao;
import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "ApiLoginServlet", urlPatterns = "/api/auth/login")
public class ApiLoginServlet extends BaseApiServlet {

    private final AuthService authService = new AuthService();
    private final ApiTokenService apiTokenService = new ApiTokenService();
    private final AuditLogService auditLogService = new AuditLogService();
    private final UserAvatarDao avatarDao = new UserAvatarDao();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        LoginRequest body;
        try {
            body = parseBody(req, LoginRequest.class);
        } catch (Exception ex) {
            error(res, 400, "Invalid request body.");
            return;
        }

        if (isBlank(body.identifier) || isBlank(body.password)) {
            error(res, 400, "identifier and password are required.");
            return;
        }

        try {
            User user = authService.loginAnyUser(body.identifier, body.password);
            if (user == null) {
                auditLogService.log(AuditEvent.LOGIN_FAILURE, null, null, clientIp(req), "api identifier: " + body.identifier);
                error(res, 401, "Invalid credentials.");
                return;
            }

            auditLogService.log(AuditEvent.LOGIN_SUCCESS, user.getId(), null, clientIp(req), "api");
            ApiTokenService.TokenPair tokens = apiTokenService.createToken(user.getId());

            boolean hasAvatar = avatarDao.findByUserId(user.getId()) != null;
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("token", tokens.accessToken);
            data.put("refreshToken", tokens.refreshToken);
            data.put("expiresAt", tokens.accessExpiresAt.getTime());
            data.put("user", UserResponse.from(user, hasAvatar));
            ok(res, data);
        } catch (AccountLockedException ex) {
            auditLogService.log(AuditEvent.ACCOUNT_LOCKED, null, ex.getUserId(), clientIp(req), "api identifier: " + body.identifier);
            error(res, 423, "Account locked. Too many failed login attempts. Try again later.");
        } catch (SQLException ex) {
            error(res, 500, "Internal server error.");
        }
    }

    public static class LoginRequest {
        public String identifier;
        public String password;
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
