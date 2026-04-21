package com.itsinbox.starter.util;

import com.itsinbox.starter.config.AppConfig;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

public final class DatabaseProvider {

    private DatabaseProvider() {
    }

    public static Connection getConnection() throws SQLException {
        Connection jndiConnection = tryJndi();
        if (jndiConnection != null) {
            return jndiConnection;
        }

        String url = AppConfig.getDbUrl();
        if (url == null) {
            throw new SQLException("Database is not configured. Set app.db.jndi or app.db.url context params.");
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("MySQL JDBC driver is not available in the application classpath.", ex);
        }

        return DriverManager.getConnection(url, AppConfig.getDbUsername(), AppConfig.getDbPassword());
    }

    private static Connection tryJndi() throws SQLException {
        String jndiName = AppConfig.getDbJndiName();
        if (jndiName == null) {
            return null;
        }

        try {
            InitialContext context = new InitialContext();
            DataSource dataSource = (DataSource) context.lookup(jndiName);
            return dataSource.getConnection();
        } catch (NamingException ex) {
            throw new SQLException("JNDI datasource lookup failed for " + jndiName, ex);
        }
    }
}
