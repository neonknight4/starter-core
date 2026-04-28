package com.starter.api;

import com.starter.user.User;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

public abstract class BaseApiServlet extends HttpServlet {

    private static final Jsonb JSONB = JsonbBuilder.create();

    protected void ok(HttpServletResponse res, Object data) throws IOException {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("ok", true);
        body.put("data", data);
        write(res, 200, body);
    }

    protected void ok(HttpServletResponse res) throws IOException {
        write(res, 200, Map.of("ok", true));
    }

    protected void error(HttpServletResponse res, int status, String message) throws IOException {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("ok", false);
        body.put("error", message);
        write(res, status, body);
    }

    protected User getAuthUser(HttpServletRequest req) {
        return (User) req.getAttribute("apiUser");
    }

    protected boolean requireAdmin(HttpServletRequest req, HttpServletResponse res) throws IOException {
        User user = getAuthUser(req);
        if (user == null || !user.getRole().isAdminAreaRole()) {
            error(res, 403, "Forbidden.");
            return false;
        }
        return true;
    }

    protected String clientIp(HttpServletRequest req) {
        String forwarded = req.getHeader("X-Forwarded-For");
        return forwarded != null ? forwarded.split(",")[0].trim() : req.getRemoteAddr();
    }

    protected <T> T parseBody(HttpServletRequest req, Class<T> type) throws IOException {
        return JSONB.fromJson(req.getReader(), type);
    }

    public static void writeJsonError(HttpServletResponse res, int status, String message) throws IOException {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("ok", false);
        body.put("error", message);
        res.setContentType("application/json;charset=UTF-8");
        res.setStatus(status);
        res.getWriter().write(JSONB.toJson(body));
    }

    private void write(HttpServletResponse res, int status, Object body) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        res.setStatus(status);
        res.getWriter().write(JSONB.toJson(body));
    }
}
