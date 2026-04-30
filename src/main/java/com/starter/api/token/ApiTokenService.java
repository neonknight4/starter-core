package com.starter.api.token;

import com.starter.user.User;
import com.starter.user.UserDao;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.HexFormat;

public class ApiTokenService {

    private static final long ACCESS_TTL_MS  = 60L * 60 * 1000;           // 1 hour
    private static final long REFRESH_TTL_MS = 90L * 24 * 60 * 60 * 1000; // 90 days
    private static final SecureRandom RANDOM = new SecureRandom();

    private final ApiTokenDao apiTokenDao = new ApiTokenDao();
    private final UserDao userDao = new UserDao();

    public TokenPair createToken(long userId) throws SQLException {
        String accessToken  = generateToken();
        String refreshToken = generateToken();
        long now = System.currentTimeMillis();
        Timestamp accessExpiry  = new Timestamp(now + ACCESS_TTL_MS);
        Timestamp refreshExpiry = new Timestamp(now + REFRESH_TTL_MS);
        apiTokenDao.insert(userId, accessToken, refreshToken, accessExpiry, refreshExpiry);
        return new TokenPair(accessToken, refreshToken, accessExpiry);
    }

    public User validateToken(String token) throws SQLException {
        ApiToken apiToken = apiTokenDao.findValid(token);
        if (apiToken == null) {
            return null;
        }
        return userDao.findById(apiToken.getUserId());
    }

    /**
     * Rotates the access token for the given refresh token.
     * Returns null if the refresh token is missing or expired.
     */
    public TokenPair refreshAccessToken(String refreshToken) throws SQLException {
        ApiToken existing = apiTokenDao.findValidByRefreshToken(refreshToken);
        if (existing == null) {
            return null;
        }
        String newAccessToken = generateToken();
        Timestamp newExpiry = new Timestamp(System.currentTimeMillis() + ACCESS_TTL_MS);
        apiTokenDao.updateAccessToken(existing.getId(), newAccessToken, newExpiry);
        return new TokenPair(newAccessToken, refreshToken, newExpiry);
    }

    public void revokeToken(String token) throws SQLException {
        apiTokenDao.deleteByToken(token);
    }

    public void revokeAllForUser(long userId) throws SQLException {
        apiTokenDao.deleteByUserId(userId);
    }

    private static String generateToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    public static class TokenPair {
        public final String accessToken;
        public final String refreshToken;
        public final Timestamp accessExpiresAt;

        public TokenPair(String accessToken, String refreshToken, Timestamp accessExpiresAt) {
            this.accessToken    = accessToken;
            this.refreshToken   = refreshToken;
            this.accessExpiresAt = accessExpiresAt;
        }
    }
}
