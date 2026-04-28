package com.starter.web;

import com.starter.util.ResourceBundleMap;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class RateLimitFilter implements Filter {

    private static final int MAX_ATTEMPTS = 10;
    private static final long WINDOW_MS = 15 * 60 * 1000L;

    // [windowStart, attemptCount]
    private static final ConcurrentHashMap<String, long[]> ipAttempts = new ConcurrentHashMap<>();

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        if ("POST".equalsIgnoreCase(request.getMethod())) {
            String ip = getClientIp(request);
            if (isBlocked(ip)) {
                blockRequest(request, response);
                return;
            }
            recordAttempt(ip);
        }
        chain.doFilter(req, res);
    }

    @Override
    public void destroy() {
    }

    private boolean isBlocked(String ip) {
        long[] record = ipAttempts.get(ip);
        if (record == null) return false;
        if (System.currentTimeMillis() - record[0] > WINDOW_MS) {
            ipAttempts.remove(ip);
            return false;
        }
        return record[1] >= MAX_ATTEMPTS;
    }

    private void recordAttempt(String ip) {
        long now = System.currentTimeMillis();
        ipAttempts.compute(ip, (k, v) -> {
            if (v == null || now - v[0] > WINDOW_MS) {
                return new long[]{now, 1};
            }
            v[1]++;
            return v;
        });
    }

    private void blockRequest(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        if (request.getServletPath().contains("admin")) {
            response.sendRedirect(request.getContextPath() + "/admin/login.xhtml?blocked=1");
        } else {
            request.setAttribute("errorMessage", getRateLimitMessage(request));
            request.getRequestDispatcher("/login.jsp").forward(request, response);
        }
    }

    private String getRateLimitMessage(HttpServletRequest request) {
        ResourceBundleMap i18n = (ResourceBundleMap) request.getAttribute("i18n");
        if (i18n != null) {
            String msg = i18n.get("common.rate_limit");
            if (msg != null) return msg;
        }
        return "Too many login attempts. Please try again in 15 minutes.";
    }

    private static String getClientIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isEmpty()) {
            return xff.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
