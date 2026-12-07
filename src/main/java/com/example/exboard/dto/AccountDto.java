package com.example.exboard.dto;

import lombok.Getter;

@Getter
public class AccountDto {

    private final String userId;
    private final String passwordHash;

    public AccountDto(String userId, String passwordHash) {
        this.userId = userId;
        this.passwordHash = passwordHash;
    }
}
