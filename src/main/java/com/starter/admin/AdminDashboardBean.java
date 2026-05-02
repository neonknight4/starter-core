package com.starter.admin;

import com.starter.audit.AuditEvent;
import com.starter.audit.AuditLogService;
import com.starter.user.User;
import com.starter.user.UserFilter;
import com.starter.user.UserRole;
import com.starter.user.UserService;
import com.starter.util.LocaleUtil;
import com.starter.util.SessionKeys;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;
import java.io.Serializable;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Named
@ViewScoped
public class AdminDashboardBean implements Serializable {

    private static final int PAGE_SIZE = 10;

    private final UserService userService = new UserService();
    private final AuditLogService auditLogService = new AuditLogService();
    private List<User> users;
    private List<User> pagedUsers;
    private int currentPage = 1;
    private int totalFilteredCount = -1;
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

    public List<User> getPagedUsers() {
        if (pagedUsers == null) {
            int offset = (currentPage - 1) * PAGE_SIZE;
            try {
                pagedUsers = userService.findPage(buildFilter(), offset, PAGE_SIZE);
            } catch (SQLException ex) {
                pagedUsers = Collections.emptyList();
            }
        }
        return pagedUsers;
    }

    public int getTotalFilteredCount() {
        if (totalFilteredCount < 0) {
            try {
                totalFilteredCount = userService.countFiltered(buildFilter());
            } catch (SQLException ex) {
                totalFilteredCount = 0;
            }
        }
        return totalFilteredCount;
    }

    public int getTotalPages() {
        int total = getTotalFilteredCount();
        return total == 0 ? 1 : (int) Math.ceil((double) total / PAGE_SIZE);
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public boolean isFirstPage() {
        return currentPage <= 1;
    }

    public boolean isLastPage() {
        return currentPage >= getTotalPages();
    }

    public String prevPage() {
        if (!isFirstPage()) {
            currentPage--;
            pagedUsers = null;
        }
        return null;
    }

    public String nextPage() {
        if (!isLastPage()) {
            currentPage++;
            pagedUsers = null;
        }
        return null;
    }

    public String goToPage(int page) {
        int target = Math.max(1, Math.min(page, getTotalPages()));
        if (target != currentPage) {
            currentPage = target;
            pagedUsers = null;
        }
        return null;
    }

    public List<Integer> getVisiblePages() {
        int total = getTotalPages();
        if (total <= 7) {
            List<Integer> pages = new ArrayList<>();
            for (int i = 1; i <= total; i++) {
                pages.add(i);
            }
            return pages;
        }
        Set<Integer> pageSet = new LinkedHashSet<>();
        pageSet.add(1);
        for (int i = Math.max(2, currentPage - 2); i <= Math.min(total - 1, currentPage + 2); i++) {
            pageSet.add(i);
        }
        pageSet.add(total);
        List<Integer> result = new ArrayList<>();
        int prev = 0;
        for (int p : pageSet) {
            if (prev > 0 && p - prev > 1) {
                result.add(-1);
            }
            result.add(p);
            prev = p;
        }
        return result;
    }

    public int getTotalUsers() {
        return getUsers().size();
    }

    public int getActiveUsers() {
        return (int) getUsers().stream().filter(User::isActive).count();
    }

    public int getAdminUsers() {
        return (int) getUsers().stream().filter(u -> u.getRole().isAdminAreaRole()).count();
    }

    public int getRegularUsers() {
        return (int) getUsers().stream().filter(u -> !u.getRole().isAdminAreaRole()).count();
    }

    public int getInactiveUsers() {
        return getTotalUsers() - getActiveUsers();
    }

    public int getPendingOnboardingCount() {
        return (int) getUsers().stream().filter(User::isMustChangePassword).count();
    }

    public int getSuperadminUsers() {
        return (int) getUsers().stream().filter(u -> u.getRole() == UserRole.SUPERADMIN).count();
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
        return getTotalFilteredCount();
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
            auditLogService.log(AuditEvent.USER_CREATED, currentUser.getId(), null, getRemoteAddr(), "email: " + normalizedEmail + ", role: " + requestedRole.name());
        } catch (SQLException ex) {
            addMessage(FacesMessage.SEVERITY_ERROR, message("common.error.db.title"), message("admin.dashboard.message.create_db_error.body"));
            return null;
        }
        users = null;
        pagedUsers = null;
        totalFilteredCount = -1;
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
            auditLogService.log(AuditEvent.PASSWORD_RESET, currentUser != null ? currentUser.getId() : null, user.getId(), getRemoteAddr(), null);
        } catch (SQLException ex) {
            addMessage(FacesMessage.SEVERITY_ERROR, message("common.error.db.title"), message("admin.dashboard.message.reset_db_error.body"));
            return null;
        }
        users = null;
        pagedUsers = null;
        totalFilteredCount = -1;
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
        currentPage = 1;
        pagedUsers = null;
        totalFilteredCount = -1;
        return null;
    }

    public String resetFilters() {
        searchTerm = null;
        selectedRole = null;
        selectedStatus = null;
        currentPage = 1;
        pagedUsers = null;
        totalFilteredCount = -1;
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
            auditLogService.log(AuditEvent.STATUS_CHANGED, currentUser != null ? currentUser.getId() : null, user.getId(), getRemoteAddr(), "active: " + nextStatus);
            users = null;
            pagedUsers = null;
            totalFilteredCount = -1;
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
            return String.valueOf(Character.toUpperCase(parts[0].charAt(0))) + Character.toUpperCase(parts[1].charAt(0));
        }
        if (parts.length == 1 && !parts[0].isEmpty()) {
            return String.valueOf(Character.toUpperCase(parts[0].charAt(0)));
        }
        return "?";
    }

    public String getRoleLabel(User user) {
        return user == null || user.getRole() == null ? "" : getRoleLabel(user.getRole());
    }

    public String getRoleLabel(UserRole role) {
        if (role == null) {
            return "";
        }
        return switch (role) {
            case SUPERADMIN ->
                message("role.superadmin");
            case ADMIN ->
                message("role.admin");
            case REGULAR_USER ->
                message("role.regular_user");
        };
    }

    public String getRoleBadgeClass(User user) {
        if (user == null || user.getRole() == null) {
            return "badge badge-user";
        }
        if (user.getRole() == UserRole.SUPERADMIN) {
            return "badge badge-superadmin";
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
        if (user == null) return "";
        if (user.isMustChangePassword()) return message("common.onboarding.pending");
        if (user.hasEmailTokenPending()) return message("common.onboarding.email_pending");
        return message("common.onboarding.completed");
    }

    public String getOnboardingStatusClass(User user) {
        if (user != null && user.hasEmailTokenPending()) return "status-badge status-badge-email";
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

    public String getResetPasswordInput() {
        return resetPasswordInput;
    }

    public void setResetPasswordInput(String resetPasswordInput) {
        this.resetPasswordInput = resetPasswordInput;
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

    private UserFilter buildFilter() {
        UserFilter filter = new UserFilter();
        filter.setSearchTerm(searchTerm);
        filter.setRole(selectedRole);
        filter.setStatus(selectedStatus);
        return filter;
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

    private String getRemoteAddr() {
        return ((HttpServletRequest) FacesContext.getCurrentInstance().getExternalContext().getRequest()).getRemoteAddr();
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
