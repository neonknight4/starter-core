package com.starter.admin;

import com.starter.api.BaseApiServlet;
import com.starter.audit.AuditEvent;
import com.starter.audit.AuditLogService;
import com.starter.user.User;
import com.starter.user.UserFilter;
import com.starter.user.UserResponse;
import com.starter.user.UserRole;
import com.starter.user.UserService;
import com.starter.user.avatar.UserAvatarDao;
import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * GET    /api/admin/users                  — paginated list
 * POST   /api/admin/users                  — create user
 * GET    /api/admin/users/{id}             — get user
 * PUT    /api/admin/users/{id}             — update user (fullName, email, role)
 * POST   /api/admin/users/{id}/activate    — activate
 * POST   /api/admin/users/{id}/deactivate  — deactivate
 * POST   /api/admin/users/{id}/reset-password — set new password
 * POST   /api/admin/users/{id}/unlock      — clear lockout
 */
@WebServlet(name = "ApiAdminUsersServlet", urlPatterns = {"/api/admin/users", "/api/admin/users/*"})
public class ApiAdminUsersServlet extends BaseApiServlet {

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;

    private final UserService userService = new UserService();
    private final AuditLogService auditLogService = new AuditLogService();
    private final UserAvatarDao avatarDao = new UserAvatarDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if (!requireAdmin(req, res)) return;
        PathInfo path = parsePath(req);

        try {
            if (path.id == null) {
                // list
                UserFilter filter = buildFilter(req);
                int page = Math.max(0, intParam(req, "page", 0));
                int size = Math.max(1, Math.min(intParam(req, "size", DEFAULT_PAGE_SIZE), MAX_PAGE_SIZE));
                int offset = page * size;

                List<User> users = userService.findPage(filter, offset, size);
                List<Long> ids = users.stream().map(User::getId).collect(Collectors.toList());
                Set<Long> withAvatar = avatarDao.findUserIdsWithAvatar(ids);
                List<UserResponse> items = users.stream()
                        .map(u -> UserResponse.from(u, withAvatar.contains(u.getId())))
                        .collect(Collectors.toList());
                int total = userService.countFiltered(filter);

                Map<String, Object> data = new LinkedHashMap<>();
                data.put("items", items);
                data.put("total", total);
                data.put("page", page);
                data.put("pageSize", size);
                ok(res, data);
            } else {
                // single user
                User user = userService.findById(path.id);
                if (user == null) { error(res, 404, "User not found."); return; }
                boolean hasAvatar = avatarDao.findByUserId(path.id) != null;
                ok(res, UserResponse.from(user, hasAvatar));
            }
        } catch (SQLException ex) {
            error(res, 500, "Internal server error.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if (!requireAdmin(req, res)) return;
        PathInfo path = parsePath(req);

        if (path.id == null) {
            handleCreate(req, res);
        } else if ("activate".equals(path.action)) {
            handleSetActive(req, res, path.id, true);
        } else if ("deactivate".equals(path.action)) {
            handleSetActive(req, res, path.id, false);
        } else if ("reset-password".equals(path.action)) {
            handleResetPassword(req, res, path.id);
        } else if ("unlock".equals(path.action)) {
            handleUnlock(req, res, path.id);
        } else {
            error(res, 404, "Unknown endpoint.");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if (!requireAdmin(req, res)) return;
        PathInfo path = parsePath(req);
        if (path.id == null) { error(res, 405, "Method not allowed."); return; }
        User actor = getAuthUser(req);
        if (actor.getId().equals(path.id)) { error(res, 422, "Cannot delete your own account."); return; }
        try {
            boolean deleted = userService.deleteUser(path.id);
            if (!deleted) { error(res, 404, "User not found."); return; }
            auditLogService.log(AuditEvent.USER_DELETED, actor.getId(), path.id, clientIp(req), "api");
            ok(res);
        } catch (SQLException ex) {
            error(res, 500, "Internal server error.");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if (!requireAdmin(req, res)) return;
        PathInfo path = parsePath(req);
        if (path.id == null || path.action != null) { error(res, 404, "Unknown endpoint."); return; }
        handleUpdate(req, res, path.id);
    }

    // POST /api/admin/users
    private void handleCreate(HttpServletRequest req, HttpServletResponse res) throws IOException {
        User actor = getAuthUser(req);
        CreateUserRequest body;
        try { body = parseBody(req, CreateUserRequest.class); } catch (Exception ex) { error(res, 400, "Invalid body."); return; }
        if (isBlank(body.email) || isBlank(body.password) || isBlank(body.role)) {
            error(res, 400, "email, password, and role are required.");
            return;
        }

        UserRole requestedRole;
        try { requestedRole = UserRole.valueOf(body.role); } catch (IllegalArgumentException ex) { error(res, 422, "Invalid role."); return; }

        if (actor.getRole() != UserRole.SUPERADMIN && requestedRole == UserRole.SUPERADMIN) {
            error(res, 403, "Only SUPERADMIN can create SUPERADMIN accounts.");
            return;
        }

        try {
            if (userService.emailExists(body.email)) { error(res, 409, "Email already in use."); return; }
            boolean created = userService.createUser(body.email, body.password, body.fullName, requestedRole.name());
            if (!created) { error(res, 500, "User could not be created."); return; }
            auditLogService.log(AuditEvent.USER_CREATED, actor.getId(), null, clientIp(req),
                    "api email: " + body.email.toLowerCase() + ", role: " + requestedRole.name());
            res.setStatus(201);
            ok(res);
        } catch (SQLException ex) {
            error(res, 500, "Internal server error.");
        }
    }

    // PUT /api/admin/users/{id}
    private void handleUpdate(HttpServletRequest req, HttpServletResponse res, Long userId) throws IOException {
        User actor = getAuthUser(req);
        UpdateUserRequest body;
        try { body = parseBody(req, UpdateUserRequest.class); } catch (Exception ex) { error(res, 400, "Invalid body."); return; }
        if (isBlank(body.email) || isBlank(body.role)) { error(res, 400, "email and role are required."); return; }

        try {
            String err = userService.adminUpdateUser(actor.getRole(), userId, body.fullName, body.email, body.role);
            if ("forbidden_role".equals(err))  { error(res, 403, "Insufficient privileges to assign that role."); return; }
            if ("email_taken".equals(err))     { error(res, 409, "Email already in use."); return; }
            if ("not_found".equals(err))       { error(res, 404, "User not found."); return; }
            auditLogService.log(AuditEvent.USER_UPDATED, actor.getId(), userId, clientIp(req), "api role: " + body.role);
            ok(res);
        } catch (SQLException ex) {
            error(res, 500, "Internal server error.");
        }
    }

    // POST /api/admin/users/{id}/activate|deactivate
    private void handleSetActive(HttpServletRequest req, HttpServletResponse res, Long userId, boolean active) throws IOException {
        User actor = getAuthUser(req);
        if (actor.getId().equals(userId) && !active) { error(res, 422, "Cannot deactivate your own account."); return; }
        try {
            boolean updated = userService.updateUserActiveStatus(userId, active);
            if (!updated) { error(res, 404, "User not found."); return; }
            auditLogService.log(active ? AuditEvent.USER_ACTIVATED : AuditEvent.USER_DEACTIVATED,
                    actor.getId(), userId, clientIp(req), "api");
            ok(res);
        } catch (SQLException ex) {
            error(res, 500, "Internal server error.");
        }
    }

    // POST /api/admin/users/{id}/unlock
    private void handleUnlock(HttpServletRequest req, HttpServletResponse res, Long userId) throws IOException {
        User actor = getAuthUser(req);
        try {
            boolean updated = userService.unlockAccount(userId);
            if (!updated) { error(res, 404, "User not found."); return; }
            auditLogService.log(AuditEvent.USER_UPDATED, actor.getId(), userId, clientIp(req), "api unlock");
            ok(res);
        } catch (SQLException ex) {
            error(res, 500, "Internal server error.");
        }
    }

    // POST /api/admin/users/{id}/reset-password
    private void handleResetPassword(HttpServletRequest req, HttpServletResponse res, Long userId) throws IOException {
        User actor = getAuthUser(req);
        ResetPasswordRequest body;
        try { body = parseBody(req, ResetPasswordRequest.class); } catch (Exception ex) { error(res, 400, "Invalid body."); return; }
        if (isBlank(body.newPassword)) { error(res, 400, "newPassword is required."); return; }
        try {
            boolean updated = userService.resetPassword(userId, body.newPassword);
            if (!updated) { error(res, 404, "User not found."); return; }
            auditLogService.log(AuditEvent.PASSWORD_RESET, actor.getId(), userId, clientIp(req), "api");
            ok(res);
        } catch (SQLException ex) {
            error(res, 500, "Internal server error.");
        }
    }

    private UserFilter buildFilter(HttpServletRequest req) {
        UserFilter f = new UserFilter();
        f.setSearchTerm(req.getParameter("search"));
        f.setRole(req.getParameter("role"));
        f.setStatus(req.getParameter("status"));
        return f;
    }

    private PathInfo parsePath(HttpServletRequest req) {
        String info = req.getPathInfo();
        if (info == null || info.equals("/")) return new PathInfo(null, null);
        String[] parts = info.split("/");
        // parts[0] = "", parts[1] = id, parts[2] = action (optional)
        Long id = null;
        String action = null;
        if (parts.length >= 2 && !parts[1].isBlank()) {
            try { id = Long.parseLong(parts[1]); } catch (NumberFormatException ex) { /* stays null */ }
        }
        if (parts.length >= 3 && !parts[2].isBlank()) {
            action = parts[2];
        }
        return new PathInfo(id, action);
    }

    private int intParam(HttpServletRequest req, String name, int defaultValue) {
        try { return Integer.parseInt(req.getParameter(name)); } catch (Exception ex) { return defaultValue; }
    }

    private static boolean isBlank(String s) { return s == null || s.isBlank(); }

    private record PathInfo(Long id, String action) {}

    public static class CreateUserRequest { public String email; public String password; public String fullName; public String role; }
    public static class UpdateUserRequest  { public String fullName; public String email; public String role; }
    public static class ResetPasswordRequest { public String newPassword; }
}
