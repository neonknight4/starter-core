package com.starter.user;

import com.starter.util.PasswordUtil;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class UserService {

    private final UserDao userDao = new UserDao();

    public static String getInitials(User user) {
        if (user == null || user.getFullName() == null) return "";
        String[] parts = user.getFullName().trim().split("\\s+");
        if (parts.length >= 2) return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase(Locale.ROOT);
        if (parts.length == 1 && !parts[0].isEmpty()) return String.valueOf(parts[0].charAt(0)).toUpperCase(Locale.ROOT);
        return "";
    }

    public List<User> findAllUsers() throws SQLException {
        return userDao.findAll();
    }

    public List<User> findFiltered(UserFilter filter) throws SQLException {
        return userDao.findFiltered(filter);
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

    public long registerUser(String email, String rawPassword, String fullName, boolean activateNow) throws SQLException {
        User user = new User();
        user.setEmail(normalizeEmail(email));
        user.setPasswordHash(PasswordUtil.hash(rawPassword));
        user.setFullName(fullName == null ? null : fullName.trim());
        user.setRole(UserRole.REGULAR_USER);
        user.setActive(activateNow);
        user.setMustChangePassword(false);
        return userDao.insertAndGetId(user);
    }

    public String generateEmailToken(Long userId) throws SQLException {
        String token = UUID.randomUUID().toString().replace("-", "");
        Timestamp expiresAt = new Timestamp(System.currentTimeMillis() + 24L * 60 * 60 * 1000);
        userDao.setEmailToken(userId, token, expiresAt);
        return token;
    }

    public User findByEmailToken(String token) throws SQLException {
        return userDao.findByEmailToken(token);
    }

    public boolean activateAccount(Long userId) throws SQLException {
        return userDao.activateAccount(userId);
    }

    public boolean createUser(String email, String rawPassword, String fullName, String roleName) throws SQLException {
        User user = new User();
        user.setEmail(normalizeEmail(email));
        user.setPasswordHash(PasswordUtil.hash(rawPassword));
        user.setFullName(fullName == null ? null : fullName.trim());
        user.setRole(Enum.valueOf(UserRole.class, roleName));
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
        return userDao.completeOnboarding(userId, PasswordUtil.hash(rawPassword));
    }

    public String updateEmail(Long userId, String newEmail) throws SQLException {
        String normalized = normalizeEmail(newEmail);
        User existing = userDao.findByEmail(normalized);
        if (existing != null && !existing.getId().equals(userId)) {
            return "taken";
        }
        userDao.updateEmail(userId, normalized);
        return null;
    }

    public boolean updatePassword(Long userId, String currentRaw, String storedHash, String newRaw) throws SQLException {
        if (!PasswordUtil.matches(currentRaw, storedHash)) {
            return false;
        }
        return userDao.updatePassword(userId, PasswordUtil.hash(newRaw));
    }

    public User findById(Long id) throws SQLException {
        return userDao.findById(id);
    }

    public boolean deleteUser(Long id) throws SQLException {
        return userDao.deleteById(id);
    }

    public boolean unlockAccount(Long userId) throws SQLException {
        User user = userDao.findById(userId);
        if (user == null) return false;
        userDao.resetFailedAttempts(userId);
        return true;
    }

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
