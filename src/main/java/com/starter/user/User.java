package com.starter.user;

import java.io.Serializable;
import java.sql.Timestamp;

public class User implements Serializable {

    private Long id;
    private String email;
    private String passwordHash;
    private String fullName;
    private UserRole role;
    private boolean active;
    private boolean mustChangePassword;
    private Timestamp activatedAt;
    private Timestamp passwordChangedAt;
    private String emailToken;
    private Timestamp emailTokenExpiresAt;
    private int failedLoginAttempts;
    private Timestamp lockedUntil;
    private Timestamp createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public boolean isMustChangePassword() { return mustChangePassword; }
    public void setMustChangePassword(boolean mustChangePassword) { this.mustChangePassword = mustChangePassword; }

    public Timestamp getActivatedAt() { return activatedAt; }
    public void setActivatedAt(Timestamp activatedAt) { this.activatedAt = activatedAt; }

    public Timestamp getPasswordChangedAt() { return passwordChangedAt; }
    public void setPasswordChangedAt(Timestamp passwordChangedAt) { this.passwordChangedAt = passwordChangedAt; }

    public String getEmailToken() { return emailToken; }
    public void setEmailToken(String emailToken) { this.emailToken = emailToken; }

    public Timestamp getEmailTokenExpiresAt() { return emailTokenExpiresAt; }
    public void setEmailTokenExpiresAt(Timestamp emailTokenExpiresAt) { this.emailTokenExpiresAt = emailTokenExpiresAt; }

    public int getFailedLoginAttempts() { return failedLoginAttempts; }
    public void setFailedLoginAttempts(int failedLoginAttempts) { this.failedLoginAttempts = failedLoginAttempts; }

    public Timestamp getLockedUntil() { return lockedUntil; }
    public void setLockedUntil(Timestamp lockedUntil) { this.lockedUntil = lockedUntil; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public boolean isLocked() {
        return lockedUntil != null && lockedUntil.after(new Timestamp(System.currentTimeMillis()));
    }

    public boolean hasEmailTokenPending() {
        return emailToken != null;
    }

    public boolean isEmailTokenExpired() {
        return emailTokenExpiresAt == null || emailTokenExpiresAt.before(new Timestamp(System.currentTimeMillis()));
    }
}
