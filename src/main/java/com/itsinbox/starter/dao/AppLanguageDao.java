package com.itsinbox.starter.dao;

import com.itsinbox.starter.model.AppLanguage;
import com.itsinbox.starter.util.DatabaseProvider;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AppLanguageDao {

    private static final String FIND_ACTIVE_SQL = """
            SELECT id, code, display_name, native_name, active, display_order
            FROM app_language
            WHERE active = 1
            ORDER BY display_order ASC, id ASC
            """;

    public List<AppLanguage> findActive() throws SQLException {
        List<AppLanguage> languages = new ArrayList<>();
        try (Connection connection = DatabaseProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_ACTIVE_SQL);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                languages.add(mapLanguage(resultSet));
            }
        }
        return languages;
    }

    private AppLanguage mapLanguage(ResultSet resultSet) throws SQLException {
        AppLanguage language = new AppLanguage();
        language.setId(resultSet.getLong("id"));
        language.setCode(resultSet.getString("code"));
        language.setDisplayName(resultSet.getString("display_name"));
        language.setNativeName(resultSet.getString("native_name"));
        language.setActive(resultSet.getBoolean("active"));
        language.setDisplayOrder(resultSet.getInt("display_order"));
        return language;
    }
}
