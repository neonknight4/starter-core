package com.starter.user;

public enum UserRole {

    SUPERADMIN,
    ADMIN,
    REGULAR_USER;

    public boolean isAdminAreaRole() {
        return this == SUPERADMIN || this == ADMIN;
    }
}
