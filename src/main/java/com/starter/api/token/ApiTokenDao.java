package com.starter.api.token;

import com.starter.util.dao.BaseDao;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.HexFormat;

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
    private static final String UPDATE_TOKENS_SQL
            = "UPDATE api_token SET token = ?, expires_at = ?, refresh_token = ? WHERE id = ?";
    private static final String DELETE_BY_TOKEN_SQL
            = "DELETE FROM api_token WHERE token = ?";
    private static final String DELETE_BY_USER_SQL
            = "DELETE FROM api_token WHERE user_id = ?";
    private static final String DELETE_EXPIRED_SQL
            = "DELETE FROM api_token WHERE refresh_expires_at <= CURRENT_TIMESTAMP "
            + "OR (refresh_expires_at IS NULL AND expires_at <= CURRENT_TIMESTAMP)";

    public void insert(long userId, String token, String refreshToken,
            Timestamp expiresAt, Timestamp refreshExpiresAt) throws SQLException {
        execute(INSERT_SQL, userId, hashToken(token), hashToken(refreshToken), expiresAt, refreshExpiresAt);
    }

    public ApiToken findValid(String token) throws SQLException {
        return queryOne(FIND_VALID_SQL, this::mapRow, hashToken(token));
    }

    public ApiToken findValidByRefreshToken(String refreshToken) throws SQLException {
        return queryOne(FIND_VALID_REFRESH_SQL, this::mapRow, hashToken(refreshToken));
    }

    public void updateTokens(long id, String newToken, Timestamp newExpiresAt, String newRefreshToken) throws SQLException {
        execute(UPDATE_TOKENS_SQL, hashToken(newToken), newExpiresAt, hashToken(newRefreshToken), id);
    }

    public void deleteByToken(String token) throws SQLException {
        execute(DELETE_BY_TOKEN_SQL, hashToken(token));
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
        t.setExpiresAt(rs.getTimestamp("expires_at"));
        t.setRefreshExpiresAt(rs.getTimestamp("refresh_expires_at"));
        t.setCreatedAt(rs.getTimestamp("created_at"));
        return t;
    }

    private static String hashToken(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 not available", ex);
        }
    }
}
