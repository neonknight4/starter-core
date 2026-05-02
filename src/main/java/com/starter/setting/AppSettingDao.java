package com.starter.setting;

import com.starter.util.dao.BaseDao;
import java.sql.SQLException;

public class AppSettingDao extends BaseDao {

    public String findValue(String key) throws SQLException {
        return queryOne(
                "SELECT setting_value FROM app_setting WHERE setting_key = ?",
                rs -> rs.getString("setting_value"),
                key
        );
    }

    public void upsert(String key, String value) throws SQLException {
        execute(
                "INSERT INTO app_setting (setting_key, setting_value) VALUES (?, ?) " +
                "ON DUPLICATE KEY UPDATE setting_value = ?",
                key, value, value
        );
    }
}
