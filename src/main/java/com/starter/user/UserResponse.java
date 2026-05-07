package com.starter.user;

public class UserResponse {

    public Long id;
    public String email;
    public String fullName;
    public String role;
    public boolean active;
    public boolean mustChangePassword;
    public Long activatedAt;
    public Long passwordChangedAt;
    public boolean hasAvatar;
    public boolean locked;

    public static UserResponse from(User user) {
        return from(user, false);
    }

    public static UserResponse from(User user, boolean hasAvatar) {
        UserResponse r = new UserResponse();
        r.id = user.getId();
        r.email = user.getEmail();
        r.fullName = user.getFullName();
        r.role = user.getRole() == null ? null : user.getRole().name();
        r.active = user.isActive();
        r.mustChangePassword = user.isMustChangePassword();
        r.activatedAt = user.getActivatedAt() == null ? null : user.getActivatedAt().getTime();
        r.passwordChangedAt = user.getPasswordChangedAt() == null ? null : user.getPasswordChangedAt().getTime();
        r.hasAvatar = hasAvatar;
        r.locked = user.isLocked();
        return r;
    }
}
