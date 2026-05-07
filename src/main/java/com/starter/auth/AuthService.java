package com.starter.auth;

import com.starter.user.User;
import com.starter.user.UserDao;
import com.starter.user.UserRole;
import com.starter.util.PasswordUtil;
import java.sql.SQLException;
import java.sql.Timestamp;

public class AuthService {

    static final int MAX_FAILED_ATTEMPTS = 5;
    private static final long LOCK_DURATION_MS = 15 * 60 * 1000L;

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

    public User findByCredentials(String identifier, String rawPassword) throws SQLException {
        if (identifier == null || rawPassword == null) return null;
        User user = userDao.findByLoginIdentifier(identifier.trim().toLowerCase());
        if (user == null) return null;
        if (user.isLocked()) throw new AccountLockedException(user.getId());
        if (!PasswordUtil.matches(rawPassword, user.getPasswordHash())) {
            int attempts = user.getFailedLoginAttempts() + 1;
            if (attempts >= MAX_FAILED_ATTEMPTS) {
                Timestamp lockedUntil = new Timestamp(System.currentTimeMillis() + LOCK_DURATION_MS);
                userDao.lockAccount(user.getId(), lockedUntil, attempts);
                throw new AccountLockedException(user.getId());
            }
            userDao.incrementFailedAttempts(user.getId());
            return null;
        }
        if (user.getFailedLoginAttempts() > 0) userDao.resetFailedAttempts(user.getId());
        return user;
    }

    private User authenticate(String identifier, String rawPassword) throws SQLException {
        if (identifier == null || rawPassword == null) return null;

        User user = userDao.findByLoginIdentifier(identifier.trim().toLowerCase());
        if (user == null || !user.isActive()) return null;

        if (user.isLocked()) {
            throw new AccountLockedException(user.getId());
        }

        if (!PasswordUtil.matches(rawPassword, user.getPasswordHash())) {
            int attempts = user.getFailedLoginAttempts() + 1;
            if (attempts >= MAX_FAILED_ATTEMPTS) {
                Timestamp lockedUntil = new Timestamp(System.currentTimeMillis() + LOCK_DURATION_MS);
                userDao.lockAccount(user.getId(), lockedUntil, attempts);
                throw new AccountLockedException(user.getId());
            }
            userDao.incrementFailedAttempts(user.getId());
            return null;
        }

        if (user.getFailedLoginAttempts() > 0) {
            userDao.resetFailedAttempts(user.getId());
        }
        return user;
    }
}
