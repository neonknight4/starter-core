package com.itsinbox.starter.dao;

import com.itsinbox.starter.model.UserAvatar;
import com.itsinbox.starter.util.DatabaseProvider;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserAvatarDao {

    private static final String FIND_BY_USER_ID_SQL
            = "SELECT id, user_id, file_path, original_name, mime_type, file_size, uploaded_at "
            + "FROM user_avatar WHERE user_id = ? LIMIT 1";
    private static final String SAVE_SQL
            = "INSERT INTO user_avatar (user_id, file_path, original_name, mime_type, file_size) "
            + "VALUES (?, ?, ?, ?, ?) "
            + "ON DUPLICATE KEY UPDATE "
            + "file_path = VALUES(file_path), original_name = VALUES(original_name), "
            + "mime_type = VALUES(mime_type), file_size = VALUES(file_size), "
            + "uploaded_at = CURRENT_TIMESTAMP";
    private static final String DELETE_BY_USER_ID_SQL
            = "DELETE FROM user_avatar WHERE user_id = ?";

    public UserAvatar findByUserId(Long userId) throws SQLException {
        try (Connection connection = DatabaseProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_BY_USER_ID_SQL)) {
            statement.setLong(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                return mapAvatar(resultSet);
            }
        }
    }

    public void save(UserAvatar avatar) throws SQLException {
        try (Connection connection = DatabaseProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(SAVE_SQL)) {
            statement.setLong(1, avatar.getUserId());
            statement.setString(2, avatar.getFilePath());
            statement.setString(3, avatar.getOriginalName());
            statement.setString(4, avatar.getMimeType());
            statement.setLong(5, avatar.getFileSize());
            statement.executeUpdate();
        }
    }

    public void deleteByUserId(Long userId) throws SQLException {
        try (Connection connection = DatabaseProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_BY_USER_ID_SQL)) {
            statement.setLong(1, userId);
            statement.executeUpdate();
        }
    }

    private UserAvatar mapAvatar(ResultSet resultSet) throws SQLException {
        UserAvatar avatar = new UserAvatar();
        avatar.setId(resultSet.getLong("id"));
        avatar.setUserId(resultSet.getLong("user_id"));
        avatar.setFilePath(resultSet.getString("file_path"));
        avatar.setOriginalName(resultSet.getString("original_name"));
        avatar.setMimeType(resultSet.getString("mime_type"));
        avatar.setFileSize(resultSet.getLong("file_size"));
        avatar.setUploadedAt(resultSet.getTimestamp("uploaded_at"));
        return avatar;
    }
}
