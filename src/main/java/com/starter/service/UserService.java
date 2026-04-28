package com.starter.service;

import com.starter.dao.UserDao;
import com.starter.model.User;
import com.starter.model.UserFilter;
import com.starter.model.UserRole;
import com.starter.util.PasswordUtil;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

public class UserService {

    private final UserDao userDao = new UserDao();

    public List<User> findAllUsers() throws SQLException {
        return userDao.findAll();
    }

    public List<User> findPage(UserFilter filter, int offset, int limit) throws SQLException {
        return userDao.findPage(filter, offset, limit);
    }

    public int countFiltered(UserFilter filter) throws SQLException {
        return userDao.countFiltered(filter);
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
        user.setPasswordHash(PasswordUtil.hash(rawPassword));
        user.setFullName(fullName == null ? null : fullName.trim());
        user.setRole(Enum.valueOf(com.starter.model.UserRole.class, roleName));
        user.setActive(true);
        user.setMustChangePassword(true);
        return userDao.insert(user);
    }

    public boolean resetPassword(Long userId, String rawPassword) throws SQLException {
        return userDao.resetPassword(userId, PasswordUtil.hash(rawPassword));
    }

    public boolean updateFullName(Long userId, String fullName) throws SQLException {
        return userDao.updateFullName(userId, fullName == null ? null : fullName.trim());
    }

    public boolean completeOnboarding(Long userId, String rawPassword) throws SQLException {
        String hash = PasswordUtil.hash(rawPassword);
        return userDao.completeOnboarding(userId, hash);
    }

    /**
     * Returns null on success, "taken" if email belongs to another user.
     */
    public String updateEmail(Long userId, String newEmail) throws SQLException {
        String normalized = normalizeEmail(newEmail);
        User existing = userDao.findByEmail(normalized);
        if (existing != null && !existing.getId().equals(userId)) {
            return "taken";
        }
        userDao.updateEmail(userId, normalized);
        return null;
    }

    /**
     * Returns true on success, false if current password is wrong.
     */
    public boolean updatePassword(Long userId, String currentRaw, String storedHash, String newRaw) throws SQLException {
        if (!PasswordUtil.matches(currentRaw, storedHash)) {
            return false;
        }
        return userDao.updatePassword(userId, PasswordUtil.hash(newRaw));
    }

    public User findById(Long id) throws SQLException {
        return userDao.findById(id);
    }

    /**
     * Returns null on success, or error code: "email_taken", "forbidden_role", "not_found".
     */
    public String adminUpdateUser(UserRole actorRole, Long userId, String fullName, String email, String roleName) throws SQLException {
        UserRole requestedRole;
        try {
            requestedRole = UserRole.valueOf(roleName);
        } catch (IllegalArgumentException ex) {
            return "forbidden_role";
        }
        if (actorRole != UserRole.SUPERADMIN && requestedRole == UserRole.SUPERADMIN) {
            return "forbidden_role";
        }
        String normalizedEmail = normalizeEmail(email);
        User existing = userDao.findByEmail(normalizedEmail);
        if (existing != null && !existing.getId().equals(userId)) {
            return "email_taken";
        }
        boolean updated = userDao.adminUpdateUser(userId, fullName == null ? null : fullName.trim(), normalizedEmail, requestedRole.name());
        return updated ? null : "not_found";
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
