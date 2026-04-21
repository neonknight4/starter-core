package com.itsinbox.starter.beans;

import com.itsinbox.starter.model.User;
import com.itsinbox.starter.model.UserRole;
import com.itsinbox.starter.service.UserService;
import com.itsinbox.starter.util.SessionKeys;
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
            return "Nema korisnika u sistemu";
        }
        return getActiveUsers() + " od " + getTotalUsers() + " naloga je aktivno";
    }

    public int getActivePercent() {
        if (getTotalUsers() == 0) {
            return 0;
        }
        return Math.round((getActiveUsers() * 100f) / getTotalUsers());
    }

    public String getPrimaryInsight() {
        if (getTotalUsers() == 0) {
            return "Sistem je spreman, ali još nema korisnika.";
        }
        if (getInactiveUsers() > 0) {
            return "Postoje nalozi koji su neaktivni i traže proveru pristupa.";
        }
        if (getAdminUsers() == 1) {
            return "Samo jedan admin nalog trenutno upravlja sistemom.";
        }
        return "Svi nalozi su aktivni i pristup izgleda stabilno.";
    }

    public String getRoleSummary() {
        return getAdminUsers() + " admin / " + getRegularUsers() + " regular user";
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
                ? "Možeš da kreiraš superadmin, admin i regular user naloge."
                : "Možeš da kreiraš admin i regular user naloge.";
    }

    public String createUser() {
        User currentUser = getCurrentUser();
        if (currentUser == null || currentUser.getRole() == null) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Sesija nije validna", "Ponovo se prijavi na admin konzolu.");
            return null;
        }

        if (isBlank(newUserFullName) || isBlank(newUserEmail) || isBlank(newUserPassword) || isBlank(newUserRole)) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Nedostaju podaci", "Popuni ime, email, lozinku i ulogu.");
            return null;
        }

        UserRole requestedRole;
        try {
            requestedRole = UserRole.valueOf(newUserRole);
        } catch (IllegalArgumentException ex) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Neispravna uloga", "Izabrana uloga nije podržana.");
            return null;
        }

        if (!canCurrentUserAssign(requestedRole)) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Akcija nije dozvoljena", "Nemaš dozvolu da kreiraš korisnika sa tom ulogom.");
            return null;
        }

        String normalizedEmail = normalizeEmail(newUserEmail);
        try {
            if (userService.emailExists(normalizedEmail)) {
                addMessage(FacesMessage.SEVERITY_ERROR, "Email već postoji", "Izaberi drugu email adresu za novi nalog.");
                return null;
            }

            boolean created = userService.createUser(normalizedEmail, newUserPassword, newUserFullName, requestedRole.name());
            if (!created) {
                addMessage(FacesMessage.SEVERITY_ERROR, "Korisnik nije dodat", "Upis u bazu nije uspeo.");
                return null;
            }
        } catch (SQLException ex) {
            addMessage(FacesMessage.SEVERITY_ERROR, "DB greška", "Kreiranje korisnika nije uspelo.");
            return null;
        }

        users = null;
        clearCreateUserForm();
        addMessage(FacesMessage.SEVERITY_INFO, "Korisnik dodat", "Novi " + getRoleLabel(requestedRole).toLowerCase(Locale.ROOT) + " nalog je uspešno kreiran.");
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
            addMessage(FacesMessage.SEVERITY_ERROR, "Akcija nije uspela", "Korisnik nije pronađen.");
            return null;
        }

        User currentUser = getCurrentUser();
        boolean nextStatus = !user.isActive();
        if (currentUser != null && currentUser.getId() != null
                && currentUser.getId().equals(user.getId()) && !nextStatus) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Akcija nije dozvoljena", "Ne možeš deaktivirati sopstveni admin nalog.");
            return null;
        }

        try {
            boolean updated = userService.updateUserActiveStatus(user.getId(), nextStatus);
            if (!updated) {
                addMessage(FacesMessage.SEVERITY_ERROR, "Akcija nije uspela", "Status korisnika nije promenjen.");
                return null;
            }

            users = null;
            addMessage(FacesMessage.SEVERITY_INFO,
                    nextStatus ? "Korisnik aktiviran" : "Korisnik deaktiviran",
                    user.getFullName() + " je sada " + (nextStatus ? "aktivan." : "neaktivan."));
        } catch (SQLException ex) {
            addMessage(FacesMessage.SEVERITY_ERROR, "DB greška", "Promena statusa nije uspela.");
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
            case SUPERADMIN -> "Superadmin";
            case ADMIN -> "Admin";
            case REGULAR_USER -> "Regular user";
        };
    }

    public String getRoleBadgeClass(User user) {
        if (user == null || user.getRole() == null) {
            return "badge badge-user";
        }
        return user.getRole().isAdminAreaRole() ? "badge badge-admin" : "badge badge-user";
    }

    public String getStatusLabel(User user) {
        return user != null && user.isActive() ? "Aktivan" : "Neaktivan";
    }

    public String getStatusDotClass(User user) {
        return user != null && user.isActive() ? "status-dot status-active" : "status-dot status-suspended";
    }

    public String getActionButtonClass(User user) {
        return user != null && user.isActive() ? "btn-ghost btn-ghost-danger" : "btn-primary-sm";
    }

    public String getActionLabel(User user) {
        return user != null && user.isActive() ? "Deaktiviraj" : "Aktiviraj";
    }

    public String getOnboardingStatusLabel(User user) {
        if (user == null) {
            return "";
        }
        return user.isMustChangePassword() ? "Čeka" : "Završen";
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
}
