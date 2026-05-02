package com.starter.admin;

import com.starter.setting.AppSettingService;
import com.starter.util.LocaleUtil;
import java.io.Serializable;
import java.sql.SQLException;
import java.util.Locale;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

@Named
@ViewScoped
public class SettingsBean implements Serializable {

    private final AppSettingService settingService = new AppSettingService();
    private boolean registrationEnabled;
    private boolean emailVerificationEnabled;

    @PostConstruct
    public void init() {
        try {
            registrationEnabled = settingService.isRegistrationEnabled();
            emailVerificationEnabled = settingService.isEmailVerificationEnabled();
        } catch (SQLException ex) {
            registrationEnabled = false;
            emailVerificationEnabled = false;
        }
    }

    public String toggleRegistration() {
        try {
            settingService.setRegistrationEnabled(!registrationEnabled);
            registrationEnabled = !registrationEnabled;
        } catch (SQLException ex) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            message("common.error.db.title"), message("common.error.db.body")));
        }
        return null;
    }

    public String toggleEmailVerification() {
        try {
            settingService.setEmailVerificationEnabled(!emailVerificationEnabled);
            emailVerificationEnabled = !emailVerificationEnabled;
        } catch (SQLException ex) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            message("common.error.db.title"), message("common.error.db.body")));
        }
        return null;
    }

    public boolean isRegistrationEnabled() {
        return registrationEnabled;
    }

    public boolean isEmailVerificationEnabled() {
        return emailVerificationEnabled;
    }

    private String message(String key) {
        Locale locale = FacesContext.getCurrentInstance().getViewRoot() == null
                ? LocaleUtil.resolveLocale((String) null)
                : FacesContext.getCurrentInstance().getViewRoot().getLocale();
        return LocaleUtil.message(locale, key);
    }
}
