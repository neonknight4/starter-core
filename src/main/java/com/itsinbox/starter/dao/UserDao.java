package com.itsinbox.starter.dao;

import com.itsinbox.starter.model.User;
import com.itsinbox.starter.model.UserRole;
import com.itsinbox.starter.util.DatabaseProvider;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDao {

    private static final String FIND_BY_LOGIN_IDENTIFIER_SQL
            = "SELECT id, email, password_hash, full_name, role, active "
            + "FROM app_user WHERE email = ? LIMIT 1";
    private static final String FIND_BY_EMAIL_SQL
            = "SELECT id, email, password_hash, full_name, role, active "
            + "FROM app_user WHERE email = ? LIMIT 1";
    private static final String FIND_ALL_SQL
            = "SELECT id, email, password_hash, full_name, role, active "
            + "FROM app_user ORDER BY created_at DESC, id DESC";
    private static final String UPDATE_ACTIVE_STATUS_SQL
            = "UPDATE app_user SET active = ? WHERE id = ?";
    private static final String INSERT_USER_SQL
            = "INSERT INTO app_user (email, password_hash, full_name, role, active) "
            + "VALUES (?, ?, ?, ?, ?)";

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
        return user;
    }
}
