package com.starter.api.token;

import com.starter.util.dao.BaseDao;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class ApiTokenDao extends BaseDao {

    private static final String INSERT_SQL
            = "INSERT INTO api_token (user_id, token, expires_at) VALUES (?, ?, ?)";
    private static final String FIND_VALID_SQL
            = "SELECT id, user_id, token, expires_at, created_at FROM api_token "
            + "WHERE token = ? AND expires_at > CURRENT_TIMESTAMP LIMIT 1";
    private static final String DELETE_BY_TOKEN_SQL
            = "DELETE FROM api_token WHERE token = ?";
    private static final String DELETE_BY_USER_SQL
            = "DELETE FROM api_token WHERE user_id = ?";
    private static final String DELETE_EXPIRED_SQL
            = "DELETE FROM api_token WHERE expires_at <= CURRENT_TIMESTAMP";

    public void insert(long userId, String token, Timestamp expiresAt) throws SQLException {
        execute(INSERT_SQL, userId, token, expiresAt);
    }

    public ApiToken findValid(String token) throws SQLException {
        return queryOne(FIND_VALID_SQL, this::mapRow, token);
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
        t.setExpiresAt(rs.getTimestamp("expires_at"));
        t.setCreatedAt(rs.getTimestamp("created_at"));
        return t;
    }
}
