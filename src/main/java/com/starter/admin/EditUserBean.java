package com.starter.admin;

import com.starter.audit.AuditEvent;
import com.starter.audit.AuditLogService;
import com.starter.user.User;
import com.starter.user.UserRole;
import com.starter.user.UserService;
import com.starter.util.LocaleUtil;
import com.starter.util.SessionKeys;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ComponentSystemEvent;
import jakarta.faces.model.SelectItem;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;
import java.io.Serializable;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

@Named
@ViewScoped
public class EditUserBean implements Serializable {

    private final UserService userService = new UserService();
    private final AuditLogService auditLogService = new AuditLogService();

    private Long userId;
    private User targetUser;
    private String fullName;
    private String email;
    private String role;

    public void init(ComponentSystemEvent event) {
        if (FacesContext.getCurrentInstance().isPostback()) {
            return;
        }
        if (userId == null) {
            addMessage(FacesMessage.SEVERITY_ERROR,
                    message("admin.edit_user.message.error.title"),
                    message("admin.edit_user.message.not_found"));
            return;
        }
        try {
            targetUser = userService.findById(userId);
        } catch (SQLException ex) {
            addMessage(FacesMessage.SEVERITY_ERROR,
                    message("common.error.db.title"),
                    message("common.error.db.body"));
            return;
        }
        if (targetUser == null) {
            addMessage(FacesMessage.SEVERITY_ERROR,
                    message("admin.edit_user.message.error.title"),
                    message("admin.edit_user.message.not_found"));
            return;
        }
        fullName = targetUser.getFullName();
        email = targetUser.getEmail();
        role = targetUser.getRole() == null ? null : targetUser.getRole().name();
    }

    public String save() {
        User currentUser = getCurrentUser();
        if (currentUser == null || targetUser == null) {
            return null;
        }
        try {
            String error = userService.adminUpdateUser(currentUser.getRole(), userId, fullName, email, role);
            if (error != null) {
                addMessage(FacesMessage.SEVERITY_ERROR,
                        message("admin.edit_user.message.error.title"),
                        message("admin.edit_user.message." + error));
                return null;
            }
            String ip = ((HttpServletRequest) FacesContext.getCurrentInstance().getExternalContext().getRequest()).getRemoteAddr();
            auditLogService.log(AuditEvent.USER_UPDATED, currentUser.getId(), userId, ip, "role: " + role);
        } catch (SQLException ex) {
            addMessage(FacesMessage.SEVERITY_ERROR,
                    message("common.error.db.title"),
                    message("common.error.db.body"));
            return null;
        }
        return "/admin/dashboard.xhtml?faces-redirect=true";
    }

    public List<SelectItem> getAssignableRoleOptions() {
        User currentUser = getCurrentUser();
        if (currentUser == null || currentUser.getRole() == null) {
            return Collections.emptyList();
        }
        List<UserRole> allowed = currentUser.getRole() == UserRole.SUPERADMIN
                ? List.of(UserRole.SUPERADMIN, UserRole.ADMIN, UserRole.REGULAR_USER)
                : List.of(UserRole.ADMIN, UserRole.REGULAR_USER);
        List<SelectItem> options = new ArrayList<>();
        for (UserRole r : allowed) {
            options.add(new SelectItem(r.name(), getRoleLabel(r)));
        }
        return options;
    }

    public String getInitials(User user) {
        if (user == null || user.getFullName() == null) {
            return "?";
        }
        String[] parts = user.getFullName().trim().split("\\s+");
        if (parts.length >= 2 && !parts[0].isEmpty() && !parts[1].isEmpty()) {
            return String.valueOf(Character.toUpperCase(parts[0].charAt(0))) + Character.toUpperCase(parts[1].charAt(0));
        }
        if (parts.length == 1 && !parts[0].isEmpty()) {
            return String.valueOf(Character.toUpperCase(parts[0].charAt(0)));
        }
        return "?";
    }

    private String getRoleLabel(UserRole r) {
        return switch (r) {
            case SUPERADMIN ->
                message("role.superadmin");
            case ADMIN ->
                message("role.admin");
            case REGULAR_USER ->
                message("role.regular_user");
        };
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
        return LocaleUtil.message(locale == null ? LocaleUtil.resolveLocale((String) null) : locale, key);
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public User getTargetUser() {
        return targetUser;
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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
