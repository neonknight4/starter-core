package com.starter.user.avatar;

import com.starter.util.dao.BaseDao;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class UserAvatarDao extends BaseDao {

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
        return queryOne(FIND_BY_USER_ID_SQL, this::mapAvatar, userId);
    }

    public void save(UserAvatar avatar) throws SQLException {
        execute(SAVE_SQL, avatar.getUserId(), avatar.getFilePath(),
                avatar.getOriginalName(), avatar.getMimeType(), avatar.getFileSize());
    }

    public void deleteByUserId(Long userId) throws SQLException {
        execute(DELETE_BY_USER_ID_SQL, userId);
    }

    public Set<Long> findUserIdsWithAvatar(List<Long> userIds) throws SQLException {
        if (userIds == null || userIds.isEmpty()) return Collections.emptySet();
        String placeholders = String.join(",", Collections.nCopies(userIds.size(), "?"));
        String sql = "SELECT user_id FROM user_avatar WHERE user_id IN (" + placeholders + ")";
        List<Long> ids = queryList(sql, rs -> rs.getLong("user_id"), userIds.toArray());
        return new HashSet<>(ids);
    }

    private UserAvatar mapAvatar(ResultSet rs) throws SQLException {
        UserAvatar avatar = new UserAvatar();
        avatar.setId(rs.getLong("id"));
        avatar.setUserId(rs.getLong("user_id"));
        avatar.setFilePath(rs.getString("file_path"));
        avatar.setOriginalName(rs.getString("original_name"));
        avatar.setMimeType(rs.getString("mime_type"));
        avatar.setFileSize(rs.getLong("file_size"));
        avatar.setUploadedAt(rs.getTimestamp("uploaded_at"));
        return avatar;
    }
}
