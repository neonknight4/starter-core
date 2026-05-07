package com.starter.auth;

public class AccountLockedException extends RuntimeException {

    private final Long userId;

    public AccountLockedException(Long userId) {
        this.userId = userId;
    }

    public Long getUserId() {
        return userId;
    }
}
