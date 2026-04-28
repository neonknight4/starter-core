package com.starter.auth;

import com.starter.api.BaseApiServlet;
import com.starter.api.token.ApiTokenService;
import com.starter.audit.AuditEvent;
import com.starter.audit.AuditLogService;
import com.starter.user.User;
import java.io.IOException;
import java.sql.SQLException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "ApiLogoutServlet", urlPatterns = "/api/auth/logout")
public class ApiLogoutServlet extends BaseApiServlet {

    private final ApiTokenService apiTokenService = new ApiTokenService();
    private final AuditLogService auditLogService = new AuditLogService();

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        User user = getAuthUser(req);
        String authHeader = req.getHeader("Authorization");
        String token = authHeader != null && authHeader.startsWith("Bearer ")
                ? authHeader.substring(7).trim() : null;

        try {
            if (token != null) {
                apiTokenService.revokeToken(token);
            }
            if (user != null) {
                auditLogService.log(AuditEvent.LOGOUT, user.getId(), null, clientIp(req), "api");
            }
            ok(res);
        } catch (SQLException ex) {
            error(res, 500, "Internal server error.");
        }
    }
}
