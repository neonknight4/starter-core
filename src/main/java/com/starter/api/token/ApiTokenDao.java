package com.starter.api.token;

import com.starter.util.dao.BaseDao;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class ApiTokenDao extends BaseDao {

    private static final String INSERT_SQL
            = "INSERT INTO api_token (user_id, token, refresh_token, expires_at, refresh_expires_at) "
            + "VALUES (?, ?, ?, ?, ?)";
    private static final String FIND_VALID_SQL
            = "SELECT id, user_id, token, refresh_token, expires_at, refresh_expires_at, created_at "
            + "FROM api_token WHERE token = ? AND expires_at > CURRENT_TIMESTAMP LIMIT 1";
    private static final String FIND_VALID_REFRESH_SQL
            = "SELECT id, user_id, token, refresh_token, expires_at, refresh_expires_at, created_at "
            + "FROM api_token WHERE refresh_token = ? AND refresh_expires_at > CURRENT_TIMESTAMP LIMIT 1";
    private static final String UPDATE_ACCESS_TOKEN_SQL
            = "UPDATE api_token SET token = ?, expires_at = ? WHERE id = ?";
    private static final String DELETE_BY_TOKEN_SQL
            = "DELETE FROM api_token WHERE token = ?";
    private static final String DELETE_BY_USER_SQL
            = "DELETE FROM api_token WHERE user_id = ?";
    private static final String DELETE_EXPIRED_SQL
            = "DELETE FROM api_token WHERE refresh_expires_at <= CURRENT_TIMESTAMP "
            + "OR (refresh_expires_at IS NULL AND expires_at <= CURRENT_TIMESTAMP)";

    public void insert(long userId, String token, String refreshToken,
            Timestamp expiresAt, Timestamp refreshExpiresAt) throws SQLException {
        execute(INSERT_SQL, userId, token, refreshToken, expiresAt, refreshExpiresAt);
    }

    public ApiToken findValid(String token) throws SQLException {
        return queryOne(FIND_VALID_SQL, this::mapRow, token);
    }

    public ApiToken findValidByRefreshToken(String refreshToken) throws SQLException {
        return queryOne(FIND_VALID_REFRESH_SQL, this::mapRow, refreshToken);
    }

    public void updateAccessToken(long id, String newToken, Timestamp newExpiresAt) throws SQLException {
        execute(UPDATE_ACCESS_TOKEN_SQL, newToken, newExpiresAt, id);
    }

    public void deleteByToken(String token) throws SQLException {
        execute(DELETE_BY_TOKEN_SQL, token);
    }

    public void deleteByUserId(long userId) throws SQLException {
        execute(DELETE_BY_USER_SQL, userId);
    }

    public void deleteExpired() throws SQLException {
        execute(DELETE_EXPIRED_SQL);
    }

    private ApiToken mapRow(ResultSet rs) throws SQLException {
        ApiToken t = new ApiToken();
        t.setId(rs.getLong("id"));
        t.setUserId(rs.getLong("user_id"));
        t.setToken(rs.getString("token"));
        t.setRefreshToken(rs.getString("refresh_token"));
        t.setExpiresAt(rs.getTimestamp("expires_at"));
        t.setRefreshExpiresAt(rs.getTimestamp("refresh_expires_at"));
        t.setCreatedAt(rs.getTimestamp("created_at"));
        return t;
    }
}
