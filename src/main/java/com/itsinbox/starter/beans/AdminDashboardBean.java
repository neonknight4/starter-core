package com.itsinbox.starter.beans;

import com.itsinbox.starter.model.User;
import com.itsinbox.starter.service.UserService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

@Named
@RequestScoped
public class AdminDashboardBean {
    private final UserService userService = new UserService();
    private List<User> users;

    public List<User> getUsers() {
        if (users != null) {
            return users;
        }

        try {
            users = userService.findAllUsers();
        } catch (SQLException ex) {
            users = Collections.emptyList();
        }
        return users;
    }

    public int getTotalUsers() {
        return getUsers().size();
    }

    public int getActiveUsers() {
        return (int) getUsers().stream().filter(User::isActive).count();
    }

    public int getAdminUsers() {
        return (int) getUsers().stream().filter(user -> user.getRole().isAdminAreaRole()).count();
    }

    public int getRegularUsers() {
        return (int) getUsers().stream().filter(user -> !user.getRole().isAdminAreaRole()).count();
    }

    public String getInitials(User user) {
        if (user == null || user.getFullName() == null) {
            return "?";
        }

        String[] parts = user.getFullName().trim().split("\\s+");
        if (parts.length >= 2 && !parts[0].isEmpty() && !parts[1].isEmpty()) {
            return String.valueOf(Character.toUpperCase(parts[0].charAt(0)))
                    + Character.toUpperCase(parts[1].charAt(0));
        }
        if (parts.length == 1 && !parts[0].isEmpty()) {
            return String.valueOf(Character.toUpperCase(parts[0].charAt(0)));
        }
        return "?";
    }

    public String getRoleLabel(User user) {
        if (user == null || user.getRole() == null) {
            return "";
        }

        return switch (user.getRole()) {
            case SUPERADMIN -> "Superadmin";
            case ADMIN -> "Admin";
            case REGULAR_USER -> "Regular user";
        };
    }

    public String getRoleBadgeClass(User user) {
        if (user == null || user.getRole() == null) {
            return "badge badge-user";
        }
        return user.getRole().isAdminAreaRole() ? "badge badge-admin" : "badge badge-user";
    }

    public String getStatusLabel(User user) {
        return user != null && user.isActive() ? "Aktivan" : "Neaktivan";
    }

    public String getStatusDotClass(User user) {
        return user != null && user.isActive() ? "status-dot status-active" : "status-dot status-suspended";
    }
}
