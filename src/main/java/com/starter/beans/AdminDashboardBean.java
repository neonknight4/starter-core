package com.starter.beans;

import com.starter.model.User;
import com.starter.model.UserRole;
import com.starter.service.UserService;
import com.starter.util.LocaleUtil;
import com.starter.util.SessionKeys;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Named
@ViewScoped
public class AdminDashboardBean implements Serializable {
    
    private final UserService userService = new UserService();
    private List<User> users;
    private String searchTerm;
    private String selectedRole;
    private String selectedStatus;
    private String newUserFullName;
    private String newUserEmail;
    private String newUserPassword;
    private String newUserRole;
    private Long resetTargetUserId;
    private String resetPasswordInput;

    public List<User> getUsers() {
        if (users != null) {
            return users;
        }

        try {
            users = userService.findAllUsers();
        } catch (SQLException ex) {
            users = Collections.emptyList();
        }
        return users;
    }

    public List<User> getFilteredUsers() {
        return getUsers().stream()
                .filter(this::matchesSearch)
                .filter(this::matchesRole)
                .filter(this::matchesStatus)
                .collect(Collectors.toList());
    }

    public int getTotalUsers() {
        return getUsers().size();
    }

    public int getActiveUsers() {
        return (int) getUsers().stream().filter(User::isActive).count();
    }

    public int getAdminUsers() {
        return (int) getUsers().stream().filter(user -> user.getRole().isAdminAreaRole()).count();
    }

    public int getRegularUsers() {
        return (int) getUsers().stream().filter(user -> !user.getRole().isAdminAreaRole()).count();
    }

    public int getInactiveUsers() {
        return getTotalUsers() - getActiveUsers();
    }

    public int getPendingOnboardingCount() {
        return (int) getUsers().stream().filter(User::isMustChangePassword).count();
    }

    public int getSuperadminUsers() {
        return (int) getUsers().stream().filter(user -> user.getRole() == UserRole.SUPERADMIN).count();
    }

    public String getAdoptionLabel() {
        if (getTotalUsers() == 0) {
            return message("admin.dashboard.adoption.empty");
        }
        return message("admin.dashboard.adoption.count", getActiveUsers(), getTotalUsers());
    }

    public int getActivePercent() {
        if (getTotalUsers() == 0) {
            return 0;
        }
        return Math.round((getActiveUsers() * 100f) / getTotalUsers());
    }

    public String getPrimaryInsight() {
        if (getTotalUsers() == 0) {
            return message("admin.dashboard.insight.empty");
        }
        if (getInactiveUsers() > 0) {
            return message("admin.dashboard.insight.inactive");
        }
        if (getAdminUsers() == 1) {
            return message("admin.dashboard.insight.single_admin");
        }
        return message("admin.dashboard.insight.stable");
    }

    public String getRoleSummary() {
        return message("admin.dashboard.role.summary", getAdminUsers(), getRegularUsers());
    }

    public User getNewestUser() {
        List<User> currentUsers = getUsers();
        return currentUsers.isEmpty() ? null : currentUsers.get(0);
    }

    public int getFilteredCount() {
        return getFilteredUsers().size();
    }

    public List<SelectItem> getAssignableRoleOptions() {
        List<SelectItem> options = new ArrayList<>();
        for (UserRole role : getAssignableRoles()) {
            options.add(new SelectItem(role.name(), getRoleLabel(role)));
        }
        return options;
    }

    public boolean isCurrentUserSuperadmin() {
        User currentUser = getCurrentUser();
        return currentUser != null && currentUser.getRole() == UserRole.SUPERADMIN;
    }

    public String getCreationScopeLabel() {
        return isCurrentUserSuperadmin()
                ? message("admin.dashboard.creation.scope.superadmin")
                : message("admin.dashboard.creation.scope.admin");
    }

    public String createUser() {
        User currentUser = getCurrentUser();
        if (currentUser == null || currentUser.getRole() == null) {
            addMessage(FacesMessage.SEVERITY_ERROR, message("admin.dashboard.message.invalid_session.title"), message("admin.dashboard.message.invalid_session.body"));
            return null;
        }

        if (isBlank(newUserFullName) || isBlank(newUserEmail) || isBlank(newUserPassword) || isBlank(newUserRole)) {
            addMessage(FacesMessage.SEVERITY_ERROR, message("admin.dashboard.message.missing_data.title"), message("admin.dashboard.message.missing_data.body"));
            return null;
        }

        UserRole requestedRole;
        try {
            requestedRole = UserRole.valueOf(newUserRole);
        } catch (IllegalArgumentException ex) {
            addMessage(FacesMessage.SEVERITY_ERROR, message("admin.dashboard.message.invalid_role.title"), message("admin.dashboard.message.invalid_role.body"));
            return null;
        }

        if (!canCurrentUserAssign(requestedRole)) {
            addMessage(FacesMessage.SEVERITY_ERROR, message("admin.dashboard.message.action_denied.title"), message("admin.dashboard.message.action_denied.body"));
            return null;
        }

        String normalizedEmail = normalizeEmail(newUserEmail);
        try {
            if (userService.emailExists(normalizedEmail)) {
                addMessage(FacesMessage.SEVERITY_ERROR, message("admin.dashboard.message.email_exists.title"), message("admin.dashboard.message.email_exists.body"));
                return null;
            }

            boolean created = userService.createUser(normalizedEmail, newUserPassword, newUserFullName, requestedRole.name());
            if (!created) {
                addMessage(FacesMessage.SEVERITY_ERROR, message("admin.dashboard.message.user_not_created.title"), message("admin.dashboard.message.user_not_created.body"));
                return null;
            }
        } catch (SQLException ex) {
            addMessage(FacesMessage.SEVERITY_ERROR, message("common.error.db.title"), message("admin.dashboard.message.create_db_error.body"));
            return null;
        }

        users = null;
        clearCreateUserForm();
        addMessage(FacesMessage.SEVERITY_INFO, message("admin.dashboard.message.user_created.title"), message("admin.dashboard.message.user_created.body", getRoleLabel(requestedRole).toLowerCase(Locale.ROOT)));
        return null;
    }

    public String selectResetTarget(User user) {
        Long targetId = user != null ? user.getId() : null;
        resetTargetUserId = targetId != null && targetId.equals(resetTargetUserId) ? null : targetId;
        resetPasswordInput = null;
        return null;
    }

    public boolean isResetTargetSelected(User user) {
        return user != null && user.getId() != null && user.getId().equals(resetTargetUserId);
    }

    public String resetUserPassword(User user) {
        if (user == null || user.getId() == null) {
            addMessage(FacesMessage.SEVERITY_ERROR, message("admin.dashboard.message.action_failed.title"), message("admin.dashboard.message.user_missing.body"));
            return null;
        }

        User currentUser = getCurrentUser();
        if (currentUser != null && currentUser.getId().equals(user.getId())) {
            addMessage(FacesMessage.SEVERITY_ERROR, message("admin.dashboard.message.action_denied.title"), message("admin.dashboard.message.reset_self.body"));
            return null;
        }

        if (isBlank(resetPasswordInput)) {
            addMessage(FacesMessage.SEVERITY_ERROR, message("admin.dashboard.message.action_failed.title"), message("admin.dashboard.message.reset_blank.body"));
            return null;
        }

        try {
            boolean updated = userService.resetPassword(user.getId(), resetPasswordInput);
            if (!updated) {
                addMessage(FacesMessage.SEVERITY_ERROR, message("admin.dashboard.message.action_failed.title"), message("admin.dashboard.message.reset_db_error.body"));
                return null;
            }
        } catch (SQLException ex) {
            addMessage(FacesMessage.SEVERITY_ERROR, message("common.error.db.title"), message("admin.dashboard.message.reset_db_error.body"));
            return null;
        }

        users = null;
        resetTargetUserId = null;
        resetPasswordInput = null;
        addMessage(FacesMessage.SEVERITY_INFO, message("admin.dashboard.message.reset_done.title"), message("admin.dashboard.message.reset_done.body", user.getFullName()));
        return null;
    }

    public String resetCreateUserForm() {
        clearCreateUserForm();
        return null;
    }

    public String applyFilters() {
        return null;
    }

    public String resetFilters() {
        searchTerm = null;
        selectedRole = null;
        selectedStatus = null;
        return null;
    }

    public String toggleUserStatus(User user) {
        if (user == null || user.getId() == null) {
            addMessage(FacesMessage.SEVERITY_ERROR, message("admin.dashboard.message.action_failed.title"), message("admin.dashboard.message.user_missing.body"));
            return null;
        }

        User currentUser = getCurrentUser();
        boolean nextStatus = !user.isActive();
        if (currentUser != null && currentUser.getId() != null
                && currentUser.getId().equals(user.getId()) && !nextStatus) {
            addMessage(FacesMessage.SEVERITY_ERROR, message("admin.dashboard.message.action_denied.title"), message("admin.dashboard.message.self_deactivate.body"));
            return null;
        }

        try {
            boolean updated = userService.updateUserActiveStatus(user.getId(), nextStatus);
            if (!updated) {
                addMessage(FacesMessage.SEVERITY_ERROR, message("admin.dashboard.message.action_failed.title"), message("admin.dashboard.message.status_unchanged.body"));
                return null;
            }

            users = null;
            addMessage(FacesMessage.SEVERITY_INFO,
                    nextStatus ? message("admin.dashboard.message.activated.title") : message("admin.dashboard.message.deactivated.title"),
                    nextStatus ? message("admin.dashboard.message.activated.body", user.getFullName()) : message("admin.dashboard.message.deactivated.body", user.getFullName()));
        } catch (SQLException ex) {
            addMessage(FacesMessage.SEVERITY_ERROR, message("common.error.db.title"), message("admin.dashboard.message.status_db_error.body"));
        }
        return null;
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

    public String getRoleLabel(User user) {
        if (user == null || user.getRole() == null) {
            return "";
        }

        return getRoleLabel(user.getRole());
    }

    public String getRoleLabel(UserRole role) {
        if (role == null) {
            return "";
        }

        return switch (role) {
            case SUPERADMIN -> message("role.superadmin");
            case ADMIN -> message("role.admin");
            case REGULAR_USER -> message("role.regular_user");
        };
    }

    public String getRoleBadgeClass(User user) {
        if (user == null || user.getRole() == null) {
            return "badge badge-user";
        }
        return user.getRole().isAdminAreaRole() ? "badge badge-admin" : "badge badge-user";
    }

    public String getStatusLabel(User user) {
        return user != null && user.isActive() ? message("common.status.active") : message("common.status.inactive");
    }

    public String getStatusDotClass(User user) {
        return user != null && user.isActive() ? "status-dot status-active" : "status-dot status-suspended";
    }

    public String getActionButtonClass(User user) {
        return user != null && user.isActive() ? "btn-ghost btn-ghost-danger" : "btn-primary-sm";
    }

    public String getActionLabel(User user) {
        return user != null && user.isActive() ? message("common.action.deactivate") : message("common.action.activate");
    }

    public String getOnboardingStatusLabel(User user) {
        if (user == null) {
            return "";
        }
        return user.isMustChangePassword() ? message("common.onboarding.pending") : message("common.onboarding.completed");
    }

    public String getOnboardingStatusClass(User user) {
        return "status-badge";
    }

    public String getSearchTerm() {
        return searchTerm;
    }

    public void setSearchTerm(String searchTerm) {
        this.searchTerm = searchTerm;
    }

    public String getSelectedRole() {
        return selectedRole;
    }

    public void setSelectedRole(String selectedRole) {
        this.selectedRole = selectedRole;
    }

    public String getSelectedStatus() {
        return selectedStatus;
    }

    public void setSelectedStatus(String selectedStatus) {
        this.selectedStatus = selectedStatus;
    }

    public String getNewUserFullName() {
        return newUserFullName;
    }

    public void setNewUserFullName(String newUserFullName) {
        this.newUserFullName = newUserFullName;
    }

    public String getNewUserEmail() {
        return newUserEmail;
    }

    public void setNewUserEmail(String newUserEmail) {
        this.newUserEmail = newUserEmail;
    }

    public String getNewUserPassword() {
        return newUserPassword;
    }

    public void setNewUserPassword(String newUserPassword) {
        this.newUserPassword = newUserPassword;
    }

    public String getNewUserRole() {
        if (newUserRole == null) {
            List<UserRole> assignableRoles = getAssignableRoles();
            return assignableRoles.isEmpty() ? null : assignableRoles.get(0).name();
        }
        return newUserRole;
    }

    public void setNewUserRole(String newUserRole) {
        this.newUserRole = newUserRole;
    }

    private boolean matchesSearch(User user) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return true;
        }

        String normalizedSearch = searchTerm.trim().toLowerCase(Locale.ROOT);
        return user.getFullName().toLowerCase(Locale.ROOT).contains(normalizedSearch)
                || user.getEmail().toLowerCase(Locale.ROOT).contains(normalizedSearch);
    }

    private boolean matchesRole(User user) {
        if (selectedRole == null || selectedRole.isBlank()) {
            return true;
        }
        return user.getRole().name().equals(selectedRole);
    }

    private boolean matchesStatus(User user) {
        if (selectedStatus == null || selectedStatus.isBlank()) {
            return true;
        }
        return ("ACTIVE".equals(selectedStatus) && user.isActive())
                || ("INACTIVE".equals(selectedStatus) && !user.isActive());
    }

    private List<UserRole> getAssignableRoles() {
        User currentUser = getCurrentUser();
        if (currentUser == null || currentUser.getRole() == null) {
            return Collections.emptyList();
        }

        if (currentUser.getRole() == UserRole.SUPERADMIN) {
            return List.of(UserRole.SUPERADMIN, UserRole.ADMIN, UserRole.REGULAR_USER);
        }
        if (currentUser.getRole() == UserRole.ADMIN) {
            return List.of(UserRole.ADMIN, UserRole.REGULAR_USER);
        }
        return Collections.emptyList();
    }

    private boolean canCurrentUserAssign(UserRole role) {
        return getAssignableRoles().contains(role);
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private void clearCreateUserForm() {
        newUserFullName = null;
        newUserEmail = null;
        newUserPassword = null;
        newUserRole = null;
    }

    private User getCurrentUser() {
        return (User) FacesContext.getCurrentInstance().getExternalContext()
                .getSessionMap().get(SessionKeys.CURRENT_USER);
    }

    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, summary, detail));
    }

    private String message(String key, Object... args) {
        Locale locale = FacesContext.getCurrentInstance().getViewRoot() == null
                ? LocaleUtil.resolveLocale((String) null)
                : FacesContext.getCurrentInstance().getViewRoot().getLocale();
        return LocaleUtil.format(locale, key, args);
    }
}
