package com.starter.web;

import com.starter.api.BaseApiServlet;
import com.starter.api.token.ApiTokenService;
import com.starter.user.User;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Set;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class ApiAuthFilter implements Filter {

    // /api/avatar matches servletPath for /api/avatar/* wildcard servlet
    private static final Set<String> PUBLIC_PATHS = Set.of(
            "/api/auth/login", "/api/auth/refresh", "/api/auth/register", "/api/avatar");

    private final ApiTokenService apiTokenService = new ApiTokenService();

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String path = request.getServletPath();
        if (PUBLIC_PATHS.contains(path)) {
            chain.doFilter(req, res);
            return;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            BaseApiServlet.writeJsonError(response, 401, "Authentication required.");
            return;
        }

        String token = authHeader.substring(7).trim();
        try {
            User user = apiTokenService.validateToken(token);
            if (user == null || !user.isActive()) {
                BaseApiServlet.writeJsonError(response, 401, "Invalid or expired token.");
                return;
            }
            request.setAttribute("apiUser", user);
            chain.doFilter(req, res);
        } catch (SQLException ex) {
            BaseApiServlet.writeJsonError(response, 500, "Internal server error.");
        }
    }

    @Override
    public void destroy() {
    }
}
