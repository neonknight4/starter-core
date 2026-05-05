package com.starter.admin;

import com.starter.audit.AuditEvent;
import com.starter.audit.AuditLogService;
import com.starter.auth.AuthService;
import com.starter.user.User;
import com.starter.user.avatar.UserAvatarDao;
import com.starter.util.LocaleUtil;
import com.starter.util.SessionKeys;
import java.io.Serializable;
import java.sql.SQLException;
import java.util.Locale;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Named
@SessionScoped
public class AdminLoginBean implements Serializable {

    private final AuthService authService = new AuthService();
    private final UserAvatarDao avatarDao = new UserAvatarDao();
    private final AuditLogService auditLogService = new AuditLogService();

    private String email;
    private String password;

    public String login() {
        try {
            String ip = ((HttpServletRequest) FacesContext.getCurrentInstance().getExternalContext().getRequest()).getRemoteAddr();
            User user = authService.loginAdminUser(email, password);
            if (user == null) {
                auditLogService.log(AuditEvent.LOGIN_FAILURE, null, null, ip, "identifier: " + email);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR,
                                message("admin.login.error.title"), message("admin.login.error.invalid")));
                return null;
            }

            auditLogService.log(AuditEvent.LOGIN_SUCCESS, user.getId(), null, ip, null);
            HttpSession old = (HttpSession) FacesContext.getCurrentInstance()
                    .getExternalContext().getSession(false);
            if (old != null) {
                old.invalidate();
            }
            HttpSession session = (HttpSession) FacesContext.getCurrentInstance()
                    .getExternalContext().getSession(true);
            session.setAttribute(SessionKeys.CURRENT_USER, user);
            clearCredentials();
            if (user.isMustChangePassword()) {
                return "/user/complete-profile.jsp?faces-redirect=true";
            }
            return "/admin/dashboard.xhtml?faces-redirect=true";
        } catch (SQLException ex) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            message("common.error.db.title"), message("common.error.db.body")));
            return null;
        }
    }

    public User getCurrentUser() {
        return (User) FacesContext.getCurrentInstance().getExternalContext()
                .getSessionMap().get(SessionKeys.CURRENT_USER);
    }

    public boolean isCurrentUserHasAvatar() {
        User user = getCurrentUser();
        if (user == null) {
            return false;
        }
        try {
            return avatarDao.findByUserId(user.getId()) != null;
        } catch (SQLException ex) {
            return false;
        }
    }

    public String getDisplayRole() {
        User user = getCurrentUser();
        return user == null || user.getRole() == null ? "" : message("role." + user.getRole().name().toLowerCase(Locale.ROOT));
    }

    public String getDataRole() {
        User user = getCurrentUser();
        if (user == null || user.getRole() == null) {
            return "admin";
        }
        return user.getRole().name().toLowerCase(Locale.ROOT);
    }

    public String getCurrentTheme() {
        Object theme = FacesContext.getCurrentInstance().getExternalContext()
                .getSessionMap().get(SessionKeys.THEME);
        return theme != null ? theme.toString() : "dark";
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    private void clearCredentials() {
        this.email = null;
        this.password = null;
    }

    private String message(String key) {
        Locale locale = FacesContext.getCurrentInstance().getViewRoot() == null
                ? null
                : FacesContext.getCurrentInstance().getViewRoot().getLocale();
        return LocaleUtil.message(locale == null ? LocaleUtil.resolveLocale((String) null) : locale, key);
    }
}
