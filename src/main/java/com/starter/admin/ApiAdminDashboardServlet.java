package com.starter.admin;

import com.starter.api.BaseApiServlet;
import com.starter.user.User;
import com.starter.user.UserRole;
import com.starter.user.UserService;
import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "ApiAdminDashboardServlet", urlPatterns = "/api/admin/dashboard")
public class ApiAdminDashboardServlet extends BaseApiServlet {

    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if (!requireAdmin(req, res)) return;
        try {
            List<User> all = userService.findAllUsers();
            long total      = all.size();
            long active     = all.stream().filter(User::isActive).count();
            long inactive   = total - active;
            long admins     = all.stream().filter(u -> u.getRole().isAdminAreaRole()).count();
            long regular    = all.stream().filter(u -> !u.getRole().isAdminAreaRole()).count();
            long superadmin = all.stream().filter(u -> u.getRole() == UserRole.SUPERADMIN).count();
            long pending    = all.stream().filter(User::isMustChangePassword).count();

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("totalUsers",        total);
            data.put("activeUsers",       active);
            data.put("inactiveUsers",     inactive);
            data.put("adminUsers",        admins);
            data.put("regularUsers",      regular);
            data.put("superadminUsers",   superadmin);
            data.put("pendingOnboarding", pending);
            ok(res, data);
        } catch (SQLException ex) {
            error(res, 500, "Internal server error.");
        }
    }
}
