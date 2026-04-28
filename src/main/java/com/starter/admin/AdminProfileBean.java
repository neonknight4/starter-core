package com.starter.admin;

import com.starter.user.User;
import com.starter.user.UserService;
import com.starter.user.avatar.UserAvatarDao;
import com.starter.util.LocaleUtil;
import com.starter.util.PasswordUtil;
import com.starter.util.SessionKeys;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ComponentSystemEvent;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.sql.SQLException;
import java.util.Locale;

@Named
@ViewScoped
public class AdminProfileBean implements Serializable {

    private final UserService userService = new UserService();
    private final UserAvatarDao avatarDao = new UserAvatarDao();

    private String section;
    private String msg;

    private String fullName;
    private String email;
    private String currentPassword;
    private String newPassword;
    private String confirmPassword;

    public void init(ComponentSystemEvent event) {
        if (FacesContext.getCurrentInstance().isPostback()) {
            return;
        }
        User currentUser = getCurrentUser();
        if (currentUser != null) {
            fullName = currentUser.getFullName();
            email = currentUser.getEmail();
        }
        if (msg != null) {
            processAvatarMsg();
        }
    }

    private void processAvatarMsg() {
        switch (msg) {
            case "avatar_saved" ->
                addMessage(FacesMessage.SEVERITY_INFO, message("profile.avatar.saved"), null);
            case "avatar_too_large" ->
                addMessage(FacesMessage.SEVERITY_ERROR, message("admin.profile.message.error"), message("profile.avatar.too_large"));
            case "avatar_bad_type" ->
                addMessage(FacesMessage.SEVERITY_ERROR, message("admin.profile.message.error"), message("profile.avatar.bad_type"));
            case "avatar_empty" ->
                addMessage(FacesMessage.SEVERITY_ERROR, message("admin.profile.message.error"), message("profile.avatar.empty"));
            default ->
                addMessage(FacesMessage.SEVERITY_ERROR, message("admin.profile.message.error"), message("common.error.retry"));
        }
    }

    public void saveFullName() {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return;
        }
        if (isBlank(fullName)) {
            addMessage(FacesMessage.SEVERITY_ERROR, message("admin.profile.message.error"), message("profile.fullname.blank"));
            return;
        }
        try {
            userService.updateFullName(currentUser.getId(), fullName);
            currentUser.setFullName(fullName.trim());
        } catch (SQLException ex) {
            addMessage(FacesMessage.SEVERITY_ERROR, message("common.error.db.title"), message("common.error.db.body"));
            return;
        }
        addMessage(FacesMessage.SEVERITY_INFO, message("profile.fullname.changed"), null);
    }

    public void saveEmail() {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return;
        }
        if (isBlank(email)) {
            addMessage(FacesMessage.SEVERITY_ERROR, message("admin.profile.message.error"), message("profile.email.blank"));
            return;
        }
        try {
            String error = userService.updateEmail(currentUser.getId(), email);
            if ("taken".equals(error)) {
                addMessage(FacesMessage.SEVERITY_ERROR, message("admin.profile.message.error"), message("profile.email.taken"));
                return;
            }
            currentUser.setEmail(email.trim().toLowerCase(Locale.ROOT));
        } catch (SQLException ex) {
            addMessage(FacesMessage.SEVERITY_ERROR, message("common.error.db.title"), message("common.error.db.body"));
            return;
        }
        addMessage(FacesMessage.SEVERITY_INFO, message("profile.email.changed"), null);
    }

    public void savePassword() {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return;
        }
        if (isBlank(currentPassword) || isBlank(newPassword) || isBlank(confirmPassword)) {
            addMessage(FacesMessage.SEVERITY_ERROR, message("admin.profile.message.error"), message("profile.password.blank"));
            clearPasswordFields();
            return;
        }
        if (!newPassword.equals(confirmPassword)) {
            addMessage(FacesMessage.SEVERITY_ERROR, message("admin.profile.message.error"), message("profile.password.mismatch"));
            clearPasswordFields();
            return;
        }
        if (newPassword.length() < 8) {
            addMessage(FacesMessage.SEVERITY_ERROR, message("admin.profile.message.error"), message("profile.password.short"));
            clearPasswordFields();
            return;
        }
        try {
            boolean updated = userService.updatePassword(currentUser.getId(), currentPassword, currentUser.getPasswordHash(), newPassword);
            if (!updated) {
                addMessage(FacesMessage.SEVERITY_ERROR, message("admin.profile.message.error"), message("profile.password.wrong_current"));
                clearPasswordFields();
                return;
            }
            currentUser.setPasswordHash(PasswordUtil.hash(newPassword));
        } catch (SQLException ex) {
            addMessage(FacesMessage.SEVERITY_ERROR, message("common.error.db.title"), message("common.error.db.body"));
            return;
        }
        clearPasswordFields();
        addMessage(FacesMessage.SEVERITY_INFO, message("profile.password.changed"), null);
    }

    public boolean isHasAvatar() {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return false;
        }
        try {
            return avatarDao.findByUserId(currentUser.getId()) != null;
        } catch (SQLException ex) {
            return false;
        }
    }

    public String getInitials(User user) {
        if (user == null || user.getFullName() == null) {
            return "?";
        }
        String[] parts = user.getFullName().trim().split("\\s+");
        if (parts.length >= 2 && !parts[0].isEmpty() && !parts[1].isEmpty()) {
            return String.valueOf(Character.toUpperCase(parts[0].charAt(0)))
                    + Character.toUpperCase(parts[1].charAt(0));
        }
        if (parts.length == 1 && !parts[0].isEmpty()) {
            return String.valueOf(Character.toUpperCase(parts[0].charAt(0)));
        }
        return "?";
    }

    private void clearPasswordFields() {
        currentPassword = null;
        newPassword = null;
        confirmPassword = null;
    }

    private User getCurrentUser() {
        return (User) FacesContext.getCurrentInstance().getExternalContext()
                .getSessionMap().get(SessionKeys.CURRENT_USER);
    }

    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, summary, detail));
    }

    private String message(String key) {
        Locale locale = FacesContext.getCurrentInstance().getViewRoot() == null
                ? null
                : FacesContext.getCurrentInstance().getViewRoot().getLocale();
        return LocaleUtil.message(
                locale == null ? LocaleUtil.resolveLocale((String) null) : locale, key);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public String getSection() {
        return section;
    }

    public void setSection(String section) {
        this.section = section;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCurrentPassword() {
        return currentPassword;
    }

    public void setCurrentPassword(String currentPassword) {
        this.currentPassword = currentPassword;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}
