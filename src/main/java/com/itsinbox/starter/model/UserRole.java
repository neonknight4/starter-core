package com.itsinbox.starter.model;

public enum UserRole {
    
    SUPERADMIN,
    ADMIN,
    REGULAR_USER;

    public boolean isAdminAreaRole() {
        return this == SUPERADMIN || this == ADMIN;
    }
}
