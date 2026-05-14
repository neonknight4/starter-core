package com.starter.auth;

import com.starter.api.BaseApiServlet;
import com.starter.api.token.ApiTokenService;
import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "ApiRefreshServlet", urlPatterns = "/api/auth/refresh")
public class ApiRefreshServlet extends BaseApiServlet {

    private final ApiTokenService apiTokenService = new ApiTokenService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        RefreshRequest body;
        try {
            body = parseBody(req, RefreshRequest.class);
        } catch (Exception ex) {
            error(res, 400, "Invalid request body.");
            return;
        }

        if (body.refreshToken == null || body.refreshToken.isBlank()) {
            error(res, 400, "refreshToken is required.");
            return;
        }

        try {
            ApiTokenService.TokenPair tokens = apiTokenService.refreshAccessToken(body.refreshToken);
            if (tokens == null) {
                error(res, 401, "Invalid or expired refresh token.");
                return;
            }
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("token", tokens.accessToken);
            data.put("refreshToken", tokens.refreshToken);
            data.put("expiresAt", tokens.accessExpiresAt.getTime());
            ok(res, data);
        } catch (SQLException ex) {
            error(res, 500, "Internal server error.");
        }
    }

    public static class RefreshRequest {
        public String refreshToken;
    }
}
