package com.starter.api.token;

import com.starter.user.User;
import com.starter.user.UserDao;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.HexFormat;

public class ApiTokenService {

    private static final long TOKEN_TTL_MS = 30L * 24 * 60 * 60 * 1000;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final ApiTokenDao apiTokenDao = new ApiTokenDao();
    private final UserDao userDao = new UserDao();

    public String createToken(long userId) throws SQLException {
        String token = generateToken();
        Timestamp expiresAt = new Timestamp(System.currentTimeMillis() + TOKEN_TTL_MS);
        apiTokenDao.insert(userId, token, expiresAt);
        return token;
    }

    public User validateToken(String token) throws SQLException {
        ApiToken apiToken = apiTokenDao.findValid(token);
        if (apiToken == null) {
            return null;
        }
        return userDao.findById(apiToken.getUserId());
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
}
