package com.itsinbox.starter.service;

import com.itsinbox.starter.dao.UserDao;
import com.itsinbox.starter.model.User;
import com.itsinbox.starter.util.PasswordUtil;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

public class UserService {

    private final UserDao userDao = new UserDao();

    public List<User> findAllUsers() throws SQLException {
        return userDao.findAll();
    }

    public boolean updateUserActiveStatus(Long userId, boolean active) throws SQLException {
        return userDao.updateActiveStatus(userId, active);
    }

    public boolean emailExists(String email) throws SQLException {
        return userDao.findByEmail(normalizeEmail(email)) != null;
    }

    public boolean createUser(String email, String rawPassword, String fullName, String roleName) throws SQLException {
        User user = new User();
        user.setEmail(normalizeEmail(email));
        user.setPasswordHash(PasswordUtil.sha256(rawPassword));
        user.setFullName(fullName == null ? null : fullName.trim());
        user.setRole(Enum.valueOf(com.itsinbox.starter.model.UserRole.class, roleName));
        user.setActive(true);
        user.setMustChangePassword(true);
        return userDao.insert(user);
    }

    public boolean completeOnboarding(Long userId, String rawPassword) throws SQLException {
        String hash = PasswordUtil.sha256(rawPassword);
        return userDao.completeOnboarding(userId, hash);
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
