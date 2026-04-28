package com.starter.language;

import com.starter.util.dao.BaseDao;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class AppLanguageDao extends BaseDao {

    private static final String FIND_ACTIVE_SQL = """
            SELECT id, code, display_name, native_name, active, display_order
            FROM app_language
            WHERE active = 1
            ORDER BY display_order ASC, id ASC
            """;

    public List<AppLanguage> findActive() throws SQLException {
        return queryList(FIND_ACTIVE_SQL, this::mapLanguage);
    }

    private AppLanguage mapLanguage(ResultSet rs) throws SQLException {
        AppLanguage language = new AppLanguage();
        language.setId(rs.getLong("id"));
        language.setCode(rs.getString("code"));
        language.setDisplayName(rs.getString("display_name"));
        language.setNativeName(rs.getString("native_name"));
        language.setActive(rs.getBoolean("active"));
        language.setDisplayOrder(rs.getInt("display_order"));
        return language;
    }
}
