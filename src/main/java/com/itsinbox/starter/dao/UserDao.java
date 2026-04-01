package com.itsinbox.starter.dao;

import com.itsinbox.starter.model.User;
import com.itsinbox.starter.model.UserRole;
import com.itsinbox.starter.util.DatabaseProvider;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDao {
    private static final String FIND_BY_EMAIL_SQL =
            "SELECT id, email, password_hash, full_name, role, active " +
            "FROM app_user WHERE email = ? LIMIT 1";

    public User findByEmail(String email) throws SQLException {
        try (Connection connection = DatabaseProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_BY_EMAIL_SQL)) {
            statement.setString(1, email);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }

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
    }
}
