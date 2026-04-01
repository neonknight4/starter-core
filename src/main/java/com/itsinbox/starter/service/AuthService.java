package com.itsinbox.starter.service;

import com.itsinbox.starter.dao.UserDao;
import com.itsinbox.starter.model.User;
import com.itsinbox.starter.model.UserRole;
import com.itsinbox.starter.util.PasswordUtil;
import java.sql.SQLException;

public class AuthService {
    private final UserDao userDao = new UserDao();

    public User loginAnyUser(String email, String rawPassword) throws SQLException {
        return authenticate(email, rawPassword);
    }

    public User loginRegularUser(String email, String rawPassword) throws SQLException {
        User user = authenticate(email, rawPassword);
        if (user == null || user.getRole() != UserRole.REGULAR_USER) {
            return null;
        }
        return user;
    }

    public User loginAdminUser(String email, String rawPassword) throws SQLException {
        User user = authenticate(email, rawPassword);
        if (user == null || !user.getRole().isAdminAreaRole()) {
            return null;
        }
        return user;
    }

    private User authenticate(String email, String rawPassword) throws SQLException {
        if (email == null || rawPassword == null) {
            return null;
        }

        User user = userDao.findByEmail(email.trim().toLowerCase());
        if (user == null || !user.isActive()) {
            return null;
        }

        return PasswordUtil.matches(rawPassword, user.getPasswordHash()) ? user : null;
    }
}
