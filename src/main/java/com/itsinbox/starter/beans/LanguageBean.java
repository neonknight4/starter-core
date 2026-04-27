package com.itsinbox.starter.beans;

import com.itsinbox.starter.service.AppLanguageService;
import com.itsinbox.starter.util.LocaleUtil;
import com.itsinbox.starter.util.SessionKeys;
import java.io.Serializable;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Map;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

@Named
@SessionScoped
public class LanguageBean implements Serializable {

    private final AppLanguageService appLanguageService = new AppLanguageService();

    public Locale getLocale() {
        Object storedLocale = FacesContext.getCurrentInstance()
                .getExternalContext()
                .getSessionMap()
                .get(SessionKeys.LOCALE);

        if (storedLocale instanceof String languageCode) {
            return LocaleUtil.resolveLocale(languageCode);
        }

        Locale requestLocale = FacesContext.getCurrentInstance()
                .getExternalContext()
                .getRequestLocale();
        return LocaleUtil.resolveLocale(requestLocale == null ? null : requestLocale.getLanguage());
    }

    public String getCurrentLanguage() {
        return LocaleUtil.getLanguageTag(getLocale());
    }

    public Map<String, String> getSupportedLanguages() {
        try {
            Map<String, String> languages = appLanguageService.findActiveLanguageOptions();
            if (!languages.isEmpty()) {
                return languages;
            }
        } catch (SQLException ignored) {
        }
        return LocaleUtil.getDefaultSupportedLanguages();
    }
}
