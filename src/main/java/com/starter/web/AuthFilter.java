package com.starter.web;

import com.starter.user.User;
import com.starter.util.SessionKeys;
import java.io.IOException;
import java.util.Collection;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        String contextPath = httpRequest.getContextPath();
        String path = httpRequest.getRequestURI().substring(contextPath.length());

        httpResponse.setHeader("X-Content-Type-Options", "nosniff");
        httpResponse.setHeader("X-Frame-Options", "DENY");
        httpResponse.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        httpResponse.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        httpResponse.setHeader("Content-Security-Policy",
                "default-src 'self'; " +
                "script-src 'self' 'unsafe-inline' cdn.jsdelivr.net; " +
                "style-src 'self' 'unsafe-inline' fonts.googleapis.com cdn.jsdelivr.net; " +
                "font-src 'self' fonts.gstatic.com; " +
                "img-src 'self' data:; " +
                "connect-src 'self'; " +
                "frame-ancestors 'none'");

        if (isPublic(path)) {
            chain.doFilter(request, response);
            addSameSite(httpResponse);
            return;
        }

        HttpSession session = httpRequest.getSession(false);
        User currentUser = session == null ? null : (User) session.getAttribute(SessionKeys.CURRENT_USER);
        if (currentUser == null) {
            redirectToLogin(httpResponse, contextPath, path);
            return;
        }

        if (path.startsWith("/admin/") && !currentUser.getRole().isAdminAreaRole()) {
            httpResponse.sendRedirect(contextPath + "/access-denied.jsp");
            return;
        }

        if (currentUser.isMustChangePassword() && !isOnboardingAllowed(path)) {
            httpResponse.sendRedirect(contextPath + "/complete-profile");
            return;
        }

        chain.doFilter(request, response);
        addSameSite(httpResponse);
    }

    @Override
    public void destroy() {
    }

    private void addSameSite(HttpServletResponse response) {
        Collection<String> headers = response.getHeaders("Set-Cookie");
        if (headers.isEmpty()) return;
        boolean first = true;
        for (String header : headers) {
            String updated = header.contains("SameSite") ? header : header + "; SameSite=Strict";
            if (first) { response.setHeader("Set-Cookie", updated); first = false; }
            else { response.addHeader("Set-Cookie", updated); }
        }
    }

    private boolean isPublic(String path) {
        return "/".equals(path)
                || "/index.jsp".equals(path)
                || "/login.jsp".equals(path)
                || "/login".equals(path)
                || "/logout".equals(path)
                || "/access-denied.jsp".equals(path)
                || "/404.jsp".equals(path)
                || "/500.jsp".equals(path)
                || "/health".equals(path)
                || "/register.jsp".equals(path)
                || "/register".equals(path)
                || "/verify".equals(path)
                || "/api-docs.jsp".equals(path)
                || path.startsWith("/assets/")
                || path.startsWith("/jakarta.faces.resource/")
                || path.startsWith("/api/");
    }

    private boolean isOnboardingAllowed(String path) {
        return "/complete-profile".equals(path);
    }

    private void redirectToLogin(HttpServletResponse response, String contextPath, String path) throws IOException {
        response.sendRedirect(contextPath + "/login");
    }
}
