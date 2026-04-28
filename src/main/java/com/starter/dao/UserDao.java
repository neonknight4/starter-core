package com.starter.dao;

import com.starter.model.User;
import com.starter.model.UserFilter;
import com.starter.model.UserRole;
import com.starter.util.DatabaseProvider;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class UserDao {

    private static final String FIND_BY_LOGIN_IDENTIFIER_SQL
            = "SELECT id, email, password_hash, full_name, role, active, "
            + "must_change_password, activated_at, password_changed_at "
            + "FROM app_user WHERE email = ? LIMIT 1";
    private static final String FIND_BY_EMAIL_SQL
            = "SELECT id, email, password_hash, full_name, role, active, "
            + "must_change_password, activated_at, password_changed_at "
            + "FROM app_user WHERE email = ? LIMIT 1";
    private static final String FIND_ALL_SQL
            = "SELECT id, email, password_hash, full_name, role, active, "
            + "must_change_password, activated_at, password_changed_at "
            + "FROM app_user ORDER BY created_at DESC, id DESC";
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
    private static final String FIND_BY_ID_SQL
            = "SELECT id, email, password_hash, full_name, role, active, "
            + "must_change_password, activated_at, password_changed_at "
            + "FROM app_user WHERE id = ? LIMIT 1";
    private static final String ADMIN_UPDATE_USER_SQL
            = "UPDATE app_user SET full_name = ?, email = ?, role = ? WHERE id = ?";
    private static final String FIND_PAGE_BASE_SQL
            = "SELECT id, email, password_hash, full_name, role, active, "
            + "must_change_password, activated_at, password_changed_at FROM app_user";
    private static final String COUNT_BASE_SQL
            = "SELECT COUNT(*) FROM app_user";

    public User findByLoginIdentifier(String identifier) throws SQLException {
        try (Connection connection = DatabaseProvider.getConnection(); PreparedStatement statement = connection.prepareStatement(FIND_BY_LOGIN_IDENTIFIER_SQL)) {
            statement.setString(1, identifier);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                return mapUser(resultSet);
            }
        }
    }

    public List<User> findAll() throws SQLException {
        List<User> users = new ArrayList<>();
        try (Connection connection = DatabaseProvider.getConnection(); PreparedStatement statement = connection.prepareStatement(FIND_ALL_SQL); ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                users.add(mapUser(resultSet));
            }
        }
        return users;
    }

    public User findByEmail(String email) throws SQLException {
        try (Connection connection = DatabaseProvider.getConnection(); PreparedStatement statement = connection.prepareStatement(FIND_BY_EMAIL_SQL)) {
            statement.setString(1, email);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                return mapUser(resultSet);
            }
        }
    }

    public boolean updateActiveStatus(Long userId, boolean active) throws SQLException {
        try (Connection connection = DatabaseProvider.getConnection(); PreparedStatement statement = connection.prepareStatement(UPDATE_ACTIVE_STATUS_SQL)) {
            statement.setBoolean(1, active);
            statement.setLong(2, userId);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean insert(User user) throws SQLException {
        try (Connection connection = DatabaseProvider.getConnection(); PreparedStatement statement = connection.prepareStatement(INSERT_USER_SQL)) {
            statement.setString(1, user.getEmail());
            statement.setString(2, user.getPasswordHash());
            statement.setString(3, user.getFullName());
            statement.setString(4, user.getRole().name());
            statement.setBoolean(5, user.isActive());
            statement.setBoolean(6, user.isMustChangePassword());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean updateEmail(Long userId, String email) throws SQLException {
        try (Connection connection = DatabaseProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_EMAIL_SQL)) {
            statement.setString(1, email);
            statement.setLong(2, userId);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean updatePassword(Long userId, String passwordHash) throws SQLException {
        try (Connection connection = DatabaseProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_PASSWORD_SQL)) {
            statement.setString(1, passwordHash);
            statement.setLong(2, userId);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean resetPassword(Long userId, String passwordHash) throws SQLException {
        try (Connection connection = DatabaseProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(RESET_PASSWORD_SQL)) {
            statement.setString(1, passwordHash);
            statement.setLong(2, userId);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean updateFullName(Long userId, String fullName) throws SQLException {
        try (Connection connection = DatabaseProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_FULL_NAME_SQL)) {
            statement.setString(1, fullName);
            statement.setLong(2, userId);
            return statement.executeUpdate() > 0;
        }
    }

    public User findById(Long id) throws SQLException {
        try (Connection connection = DatabaseProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_BY_ID_SQL)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                return mapUser(resultSet);
            }
        }
    }

    public boolean adminUpdateUser(Long id, String fullName, String email, String role) throws SQLException {
        try (Connection connection = DatabaseProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(ADMIN_UPDATE_USER_SQL)) {
            statement.setString(1, fullName);
            statement.setString(2, email);
            statement.setString(3, role);
            statement.setLong(4, id);
            return statement.executeUpdate() > 0;
        }
    }

    public List<User> findPage(UserFilter filter, int offset, int limit) throws SQLException {
        String sql = FIND_PAGE_BASE_SQL + buildWhereClause(filter)
                + " ORDER BY created_at DESC, id DESC LIMIT ? OFFSET ?";
        List<User> users = new ArrayList<>();
        try (Connection connection = DatabaseProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            int idx = setFilterParams(statement, filter, 1);
            statement.setInt(idx++, limit);
            statement.setInt(idx, offset);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    users.add(mapUser(resultSet));
                }
            }
        }
        return users;
    }

    public int countFiltered(UserFilter filter) throws SQLException {
        String sql = COUNT_BASE_SQL + buildWhereClause(filter);
        try (Connection connection = DatabaseProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setFilterParams(statement, filter, 1);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt(1) : 0;
            }
        }
    }

    private String buildWhereClause(UserFilter filter) {
        if (filter == null || filter.isEmpty()) {
            return "";
        }
        List<String> conditions = new ArrayList<>();
        if (filter.getSearchTerm() != null && !filter.getSearchTerm().isBlank()) {
            conditions.add("(LOWER(full_name) LIKE ? OR LOWER(email) LIKE ?)");
        }
        if (filter.getRole() != null && !filter.getRole().isBlank()) {
            conditions.add("role = ?");
        }
        if ("ACTIVE".equals(filter.getStatus())) {
            conditions.add("active = 1");
        } else if ("INACTIVE".equals(filter.getStatus())) {
            conditions.add("active = 0");
        }
        return conditions.isEmpty() ? "" : " WHERE " + String.join(" AND ", conditions);
    }

    private int setFilterParams(PreparedStatement statement, UserFilter filter, int startIndex) throws SQLException {
        int idx = startIndex;
        if (filter == null) {
            return idx;
        }
        if (filter.getSearchTerm() != null && !filter.getSearchTerm().isBlank()) {
            String pattern = "%" + filter.getSearchTerm().trim().toLowerCase(Locale.ROOT) + "%";
            statement.setString(idx++, pattern);
            statement.setString(idx++, pattern);
        }
        if (filter.getRole() != null && !filter.getRole().isBlank()) {
            statement.setString(idx++, filter.getRole());
        }
        return idx;
    }

    public boolean completeOnboarding(Long userId, String passwordHash) throws SQLException {
        try (Connection connection = DatabaseProvider.getConnection(); PreparedStatement statement = connection.prepareStatement(COMPLETE_ONBOARDING_SQL)) {
            statement.setString(1, passwordHash);
            statement.setLong(2, userId);
            return statement.executeUpdate() > 0;
        }
    }

    private User mapUser(ResultSet resultSet) throws SQLException {
        User user = new User();
        user.setId(resultSet.getLong("id"));
        user.setEmail(resultSet.getString("email"));
        user.setPasswordHash(resultSet.getString("password_hash"));
        user.setFullName(resultSet.getString("full_name"));
        user.setRole(UserRole.valueOf(resultSet.getString("role")));
        user.setActive(resultSet.getBoolean("active"));
        user.setMustChangePassword(resultSet.getBoolean("must_change_password"));
        user.setActivatedAt(resultSet.getTimestamp("activated_at"));
        user.setPasswordChangedAt(resultSet.getTimestamp("password_changed_at"));
        return user;
    }
}
