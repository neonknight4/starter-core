package com.starter.setting;

import java.sql.SQLException;

public class AppSettingService {

    private static final String KEY_REGISTRATION = "registration.enabled";
    private static final long CACHE_TTL_MS = 60_000;

    private static volatile Boolean registrationEnabledCache = null;
    private static volatile long cacheTimestamp = 0;

    private final AppSettingDao dao = new AppSettingDao();

    public boolean isRegistrationEnabled() throws SQLException {
        long now = System.currentTimeMillis();
        if (registrationEnabledCache != null && now - cacheTimestamp < CACHE_TTL_MS) {
            return registrationEnabledCache;
        }
        String val = dao.findValue(KEY_REGISTRATION);
        registrationEnabledCache = "true".equalsIgnoreCase(val);
        cacheTimestamp = now;
        return registrationEnabledCache;
    }

    public void setRegistrationEnabled(boolean enabled) throws SQLException {
        dao.upsert(KEY_REGISTRATION, String.valueOf(enabled));
        registrationEnabledCache = enabled;
        cacheTimestamp = System.currentTimeMillis();
    }
}
