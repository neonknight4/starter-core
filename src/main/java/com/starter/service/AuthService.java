package com.starter.service;

import com.starter.dao.UserDao;
import com.starter.model.User;
import com.starter.model.UserRole;
import com.starter.util.PasswordUtil;
import java.sql.SQLException;

public class AuthService {
    
    private final UserDao userDao = new UserDao();

    public User loginAnyUser(String identifier, String rawPassword) throws SQLException {
        return authenticate(identifier, rawPassword);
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

    private User authenticate(String identifier, String rawPassword) throws SQLException {
        if (identifier == null || rawPassword == null) {
            return null;
        }

        User user = userDao.findByLoginIdentifier(identifier.trim().toLowerCase());
        if (user == null || !user.isActive()) {
            return null;
        }

        return PasswordUtil.matches(rawPassword, user.getPasswordHash()) ? user : null;
    }
}
