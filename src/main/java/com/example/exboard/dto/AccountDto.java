package com.example.exboard.dto;

public class AccountDto {

    private final String userId;
    private final String passwordHash;

    public AccountDto(String userId, String passwordHash) {
        this.userId = userId;
        this.passwordHash = passwordHash;
    }

    public String getUserId() {
        return userId;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
}
