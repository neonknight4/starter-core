package com.starter.setting;

import java.sql.SQLException;

public class AppSettingService {

    private static final String KEY_REGISTRATION = "registration.enabled";
    private static final String KEY_EMAIL_VERIFICATION = "email.verification.enabled";
    private static final long CACHE_TTL_MS = 60_000;

    private static volatile Boolean registrationEnabledCache = null;
    private static volatile long registrationCacheTimestamp = 0;

    private static volatile Boolean emailVerificationEnabledCache = null;
    private static volatile long emailVerificationCacheTimestamp = 0;

    private final AppSettingDao dao = new AppSettingDao();

    public boolean isRegistrationEnabled() throws SQLException {
        long now = System.currentTimeMillis();
        if (registrationEnabledCache != null && now - registrationCacheTimestamp < CACHE_TTL_MS) {
            return registrationEnabledCache;
        }
        String val = dao.findValue(KEY_REGISTRATION);
        registrationEnabledCache = "true".equalsIgnoreCase(val);
        registrationCacheTimestamp = now;
        return registrationEnabledCache;
    }

    public void setRegistrationEnabled(boolean enabled) throws SQLException {
        dao.upsert(KEY_REGISTRATION, String.valueOf(enabled));
        registrationEnabledCache = enabled;
        registrationCacheTimestamp = System.currentTimeMillis();
    }

    public boolean isEmailVerificationEnabled() throws SQLException {
        long now = System.currentTimeMillis();
        if (emailVerificationEnabledCache != null && now - emailVerificationCacheTimestamp < CACHE_TTL_MS) {
            return emailVerificationEnabledCache;
        }
        String val = dao.findValue(KEY_EMAIL_VERIFICATION);
        emailVerificationEnabledCache = "true".equalsIgnoreCase(val);
        emailVerificationCacheTimestamp = now;
        return emailVerificationEnabledCache;
    }

    public void setEmailVerificationEnabled(boolean enabled) throws SQLException {
        dao.upsert(KEY_EMAIL_VERIFICATION, String.valueOf(enabled));
        emailVerificationEnabledCache = enabled;
        emailVerificationCacheTimestamp = System.currentTimeMillis();
    }
}
