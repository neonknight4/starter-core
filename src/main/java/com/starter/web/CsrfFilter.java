package com.starter.web;

import com.starter.util.SessionKeys;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.HexFormat;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class CsrfFilter implements Filter {

    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        ensureToken(request);

        if ("POST".equalsIgnoreCase(request.getMethod()) && requiresValidation(request)) {
            HttpSession session = request.getSession(false);
            String sessionToken = session != null ? (String) session.getAttribute(SessionKeys.CSRF_TOKEN) : null;
            String requestToken = request.getParameter("_csrf");
            if (sessionToken == null || !sessionToken.equals(requestToken)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token");
                return;
            }
        }

        chain.doFilter(req, res);
    }

    @Override
    public void destroy() {
    }

    private void ensureToken(HttpServletRequest request) {
        String uri = request.getRequestURI();
        if (uri.contains("/assets/") || uri.contains("/jakarta.faces.resource/")) {
            return;
        }
        HttpSession session = request.getSession(true);
        if (session.getAttribute(SessionKeys.CSRF_TOKEN) == null) {
            byte[] bytes = new byte[32];
            RANDOM.nextBytes(bytes);
            session.setAttribute(SessionKeys.CSRF_TOKEN, HexFormat.of().formatHex(bytes));
        }
    }

    private boolean requiresValidation(HttpServletRequest request) {
        String uri = request.getRequestURI();
        // API endpoints use Bearer token auth — skip CSRF
        if (uri.contains("/api/")) return false;
        // JSF handles CSRF via ViewState — skip xhtml
        if (uri.endsWith(".xhtml")) return false;
        return true;
    }
}
