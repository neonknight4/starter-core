package com.starter.user;

import com.starter.util.dao.BaseDao;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class UserDao extends BaseDao {

    private static final String COLS
            = "id, email, password_hash, full_name, role, active, must_change_password, "
            + "activated_at, password_changed_at, email_token, email_token_expires_at, "
            + "failed_login_attempts, locked_until, created_at";

    private static final String FIND_BY_LOGIN_IDENTIFIER_SQL
            = "SELECT " + COLS + " FROM app_user WHERE email = ? LIMIT 1";
    private static final String FIND_BY_EMAIL_SQL
            = "SELECT " + COLS + " FROM app_user WHERE email = ? LIMIT 1";
    private static final String FIND_ALL_SQL
            = "SELECT " + COLS + " FROM app_user ORDER BY created_at DESC, id DESC";
    private static final String FIND_BY_ID_SQL
            = "SELECT " + COLS + " FROM app_user WHERE id = ? LIMIT 1";
    private static final String FIND_BY_EMAIL_TOKEN_SQL
            = "SELECT " + COLS + " FROM app_user WHERE email_token = ? LIMIT 1";
    private static final String FIND_PAGE_BASE_SQL
            = "SELECT " + COLS + " FROM app_user";
    private static final String COUNT_BASE_SQL
            = "SELECT COUNT(*) FROM app_user";

    private static final String UPDATE_ACTIVE_STATUS_SQL
            = "UPDATE app_user SET active = ? WHERE id = ?";
    private static final String INSERT_USER_SQL
            = "INSERT INTO app_user (email, password_hash, full_name, role, active, must_change_password) "
            + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String UPDATE_EMAIL_SQL
            = "UPDATE app_user SET email = ? WHERE id = ?";
    private static final String UPDATE_PASSWORD_SQL
            = "UPDATE app_user SET password_hash = ?, password_changed_at = CURRENT_TIMESTAMP WHERE id = ?";
    private static final String RESET_PASSWORD_SQL
            = "UPDATE app_user SET password_hash = ?, must_change_password = 1 WHERE id = ?";
    private static final String UPDATE_FULL_NAME_SQL
            = "UPDATE app_user SET full_name = ? WHERE id = ?";
    private static final String COMPLETE_ONBOARDING_SQL
            = "UPDATE app_user SET password_hash = ?, must_change_password = 0, "
            + "activated_at = CURRENT_TIMESTAMP, password_changed_at = CURRENT_TIMESTAMP "
            + "WHERE id = ?";
    private static final String ADMIN_UPDATE_USER_SQL
            = "UPDATE app_user SET full_name = ?, email = ?, role = ? WHERE id = ?";
    private static final String SET_EMAIL_TOKEN_SQL
            = "UPDATE app_user SET email_token = ?, email_token_expires_at = ? WHERE id = ?";
    private static final String ACTIVATE_ACCOUNT_SQL
            = "UPDATE app_user SET active = 1, email_token = NULL, email_token_expires_at = NULL WHERE id = ?";
    private static final String DELETE_BY_ID_SQL
            = "DELETE FROM app_user WHERE id = ?";
    private static final String INCREMENT_FAILED_ATTEMPTS_SQL
            = "UPDATE app_user SET failed_login_attempts = failed_login_attempts + 1 WHERE id = ?";
    private static final String LOCK_ACCOUNT_SQL
            = "UPDATE app_user SET locked_until = ?, failed_login_attempts = ? WHERE id = ?";
    private static final String RESET_FAILED_ATTEMPTS_SQL
            = "UPDATE app_user SET failed_login_attempts = 0, locked_until = NULL WHERE id = ?";

    public User findByLoginIdentifier(String identifier) throws SQLException {
        return queryOne(FIND_BY_LOGIN_IDENTIFIER_SQL, this::mapUser, identifier);
    }

    public User findByEmail(String email) throws SQLException {
        return queryOne(FIND_BY_EMAIL_SQL, this::mapUser, email);
    }

    public User findById(Long id) throws SQLException {
        return queryOne(FIND_BY_ID_SQL, this::mapUser, id);
    }

    public User findByEmailToken(String token) throws SQLException {
        return queryOne(FIND_BY_EMAIL_TOKEN_SQL, this::mapUser, token);
    }

    public List<User> findAll() throws SQLException {
        return queryList(FIND_ALL_SQL, this::mapUser);
    }

    public boolean updateActiveStatus(Long userId, boolean active) throws SQLException {
        return execute(UPDATE_ACTIVE_STATUS_SQL, active, userId) > 0;
    }

    public boolean insert(User user) throws SQLException {
        return execute(INSERT_USER_SQL,
                user.getEmail(), user.getPasswordHash(), user.getFullName(),
                user.getRole().name(), user.isActive(), user.isMustChangePassword()) > 0;
    }

    public long insertAndGetId(User user) throws SQLException {
        return executeAndGetId(INSERT_USER_SQL,
                user.getEmail(), user.getPasswordHash(), user.getFullName(),
                user.getRole().name(), user.isActive(), user.isMustChangePassword());
    }

    public boolean updateEmail(Long userId, String email) throws SQLException {
        return execute(UPDATE_EMAIL_SQL, email, userId) > 0;
    }

    public boolean updatePassword(Long userId, String passwordHash) throws SQLException {
        return execute(UPDATE_PASSWORD_SQL, passwordHash, userId) > 0;
    }

    public boolean resetPassword(Long userId, String passwordHash) throws SQLException {
        return execute(RESET_PASSWORD_SQL, passwordHash, userId) > 0;
    }

    public boolean updateFullName(Long userId, String fullName) throws SQLException {
        return execute(UPDATE_FULL_NAME_SQL, fullName, userId) > 0;
    }

    public boolean completeOnboarding(Long userId, String passwordHash) throws SQLException {
        return execute(COMPLETE_ONBOARDING_SQL, passwordHash, userId) > 0;
    }

    public boolean adminUpdateUser(Long id, String fullName, String email, String role) throws SQLException {
        return execute(ADMIN_UPDATE_USER_SQL, fullName, email, role, id) > 0;
    }

    public boolean setEmailToken(Long userId, String token, Timestamp expiresAt) throws SQLException {
        return execute(SET_EMAIL_TOKEN_SQL, token, expiresAt, userId) > 0;
    }

    public boolean activateAccount(Long userId) throws SQLException {
        return execute(ACTIVATE_ACCOUNT_SQL, userId) > 0;
    }

    public boolean deleteById(Long userId) throws SQLException {
        return execute(DELETE_BY_ID_SQL, userId) > 0;
    }

    public void incrementFailedAttempts(Long userId) throws SQLException {
        execute(INCREMENT_FAILED_ATTEMPTS_SQL, userId);
    }

    public void lockAccount(Long userId, Timestamp lockedUntil, int attempts) throws SQLException {
        execute(LOCK_ACCOUNT_SQL, lockedUntil, attempts, userId);
    }

    public void resetFailedAttempts(Long userId) throws SQLException {
        execute(RESET_FAILED_ATTEMPTS_SQL, userId);
    }

    public List<User> findFiltered(UserFilter filter) throws SQLException {
        String sql = FIND_PAGE_BASE_SQL + buildWhereClause(filter) + " ORDER BY created_at DESC, id DESC";
        return queryList(sql, this::mapUser, collectFilterParams(filter).toArray());
    }

    public List<User> findPage(UserFilter filter, int offset, int limit) throws SQLException {
        String sql = FIND_PAGE_BASE_SQL + buildWhereClause(filter)
                + " ORDER BY created_at DESC, id DESC LIMIT ? OFFSET ?";
        List<Object> params = collectFilterParams(filter);
        params.add(limit);
        params.add(offset);
        return queryList(sql, this::mapUser, params.toArray());
    }

    public int countFiltered(UserFilter filter) throws SQLException {
        String sql = COUNT_BASE_SQL + buildWhereClause(filter);
        return queryCount(sql, collectFilterParams(filter).toArray());
    }

    private String buildWhereClause(UserFilter filter) {
        if (filter == null || filter.isEmpty()) {
            return "";
        }
        List<String> conditions = new ArrayList<>();
        if (filter.getSearchTerm() != null && !filter.getSearchTerm().isBlank()) {
            conditions.add("(LOWER(full_name) LIKE ? ESCAPE '\\' OR LOWER(email) LIKE ? ESCAPE '\\')");
        }
        if (filter.getRole() != null && !filter.getRole().isBlank()) {
            conditions.add("role = ?");
        }
        if (filter.getStatus() != null && !filter.getStatus().isBlank()) {
            switch (filter.getStatus().toLowerCase(Locale.ROOT)) {
                case "active":
                    conditions.add("active = 1 AND must_change_password = 0");
                    break;
                case "invited":
                    conditions.add("must_change_password = 1");
                    break;
                case "suspended":
                    conditions.add("active = 0");
                    break;
            }
        }
        return conditions.isEmpty() ? "" : " WHERE " + String.join(" AND ", conditions);
    }

    private List<Object> collectFilterParams(UserFilter filter) {
        List<Object> params = new ArrayList<>();
        if (filter == null) {
            return params;
        }
        if (filter.getSearchTerm() != null && !filter.getSearchTerm().isBlank()) {
            String term = filter.getSearchTerm().trim().toLowerCase(Locale.ROOT)
                    .replace("\\", "\\\\")
                    .replace("%", "\\%")
                    .replace("_", "\\_");
            String pattern = "%" + term + "%";
            params.add(pattern);
            params.add(pattern);
        }
        if (filter.getRole() != null && !filter.getRole().isBlank()) {
            params.add(filter.getRole());
        }
        return params;
    }

    private User mapUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setFullName(rs.getString("full_name"));
        user.setRole(UserRole.valueOf(rs.getString("role")));
        user.setActive(rs.getBoolean("active"));
        user.setMustChangePassword(rs.getBoolean("must_change_password"));
        user.setActivatedAt(rs.getTimestamp("activated_at"));
        user.setPasswordChangedAt(rs.getTimestamp("password_changed_at"));
        user.setEmailToken(rs.getString("email_token"));
        user.setEmailTokenExpiresAt(rs.getTimestamp("email_token_expires_at"));
        user.setFailedLoginAttempts(rs.getInt("failed_login_attempts"));
        user.setLockedUntil(rs.getTimestamp("locked_until"));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        return user;
    }
}
