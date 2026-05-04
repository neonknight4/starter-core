package com.starter.config;

import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Enumeration;
import java.util.Properties;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

public class AppConfig implements ServletContextListener {
    
    private static String dbJndiName;
    private static String dbUrl;
    private static String dbUsername;
    private static String dbPassword;
    private static String mailHost;
    private static String mailPort;
    private static String mailUser;
    private static String mailPassword;
    private static String mailFrom;
    private static String mailTls;
    private static String corsAllowedOrigin;
    private static final Properties LOCAL_PROPERTIES = loadLocalProperties();

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext context = sce.getServletContext();
        dbJndiName = resolve("STARTER_DB_JNDI", "starter.db.jndi", context.getInitParameter("app.db.jndi"));
        dbUrl = resolve("STARTER_DB_URL", "starter.db.url", context.getInitParameter("app.db.url"));
        dbUsername = resolve("STARTER_DB_USERNAME", "starter.db.username", context.getInitParameter("app.db.username"));
        dbPassword = resolve("STARTER_DB_PASSWORD", "starter.db.password", context.getInitParameter("app.db.password"));
        mailHost = resolve("STARTER_MAIL_HOST", "starter.mail.host", null);
        mailPort = resolve("STARTER_MAIL_PORT", "starter.mail.port", null);
        mailUser = resolve("STARTER_MAIL_USER", "starter.mail.user", null);
        mailPassword = resolve("STARTER_MAIL_PASSWORD", "starter.mail.password", null);
        mailFrom = resolve("STARTER_MAIL_FROM", "starter.mail.from", null);
        mailTls = resolve("STARTER_MAIL_TLS", "starter.mail.tls", "true");
        corsAllowedOrigin = resolve("STARTER_CORS_ORIGIN", "starter.cors.origin", null);
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        shutdownMySqlCleanupThread();
        deregisterJdbcDrivers();
    }

    public static String getDbJndiName() {
        return dbJndiName;
    }

    public static String getDbUrl() {
        return dbUrl;
    }

    public static String getDbUsername() {
        return dbUsername;
    }

    public static String getDbPassword() {
        return dbPassword;
    }

    public static String getMailHost() { return mailHost; }
    public static String getMailPort() { return mailPort; }
    public static String getMailUser() { return mailUser; }
    public static String getMailPassword() { return mailPassword; }
    public static String getMailFrom() { return mailFrom != null ? mailFrom : mailUser; }
    public static String getMailTls() { return mailTls; }
    public static String getCorsAllowedOrigin() { return corsAllowedOrigin; }

    private String resolve(String envKey, String systemPropertyKey, String fallback) {
        String envValue = trimToNull(System.getenv(envKey));
        if (envValue != null) {
            return envValue;
        }

        String systemValue = trimToNull(System.getProperty(systemPropertyKey));
        if (systemValue != null) {
            return systemValue;
        }

        String localValue = trimToNull(LOCAL_PROPERTIES.getProperty(systemPropertyKey));
        if (localValue != null) {
            return localValue;
        }

        return trimToNull(fallback);
    }

    private static Properties loadLocalProperties() {
        Properties properties = new Properties();
        try (InputStream inputStream = AppConfig.class.getClassLoader().getResourceAsStream("local-db.properties")) {
            if (inputStream != null) {
                properties.load(inputStream);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to load local-db.properties.", ex);
        }
        return properties;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private void shutdownMySqlCleanupThread() {
        AbandonedConnectionCleanupThread.checkedShutdown();
    }

    private void deregisterJdbcDrivers() {
        ClassLoader appClassLoader = AppConfig.class.getClassLoader();
        Enumeration<Driver> drivers = DriverManager.getDrivers();
        while (drivers.hasMoreElements()) {
            Driver driver = drivers.nextElement();
            if (driver.getClass().getClassLoader() != appClassLoader) {
                continue;
            }
            try {
                DriverManager.deregisterDriver(driver);
            } catch (SQLException ex) {
                throw new IllegalStateException("Unable to deregister JDBC driver " + driver.getClass().getName(), ex);
            }
        }
    }
}
