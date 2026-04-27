package com.itsinbox.starter.service;

import com.itsinbox.starter.dao.AppLanguageDao;
import com.itsinbox.starter.model.AppLanguage;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AppLanguageService {

    private final AppLanguageDao appLanguageDao = new AppLanguageDao();

    public List<AppLanguage> findActiveLanguages() throws SQLException {
        return appLanguageDao.findActive();
    }

    public Map<String, String> findActiveLanguageOptions() throws SQLException {
        Map<String, String> options = new LinkedHashMap<>();
        for (AppLanguage language : findActiveLanguages()) {
            options.put(language.getCode(), language.getNativeName());
        }
        return options;
    }
}
