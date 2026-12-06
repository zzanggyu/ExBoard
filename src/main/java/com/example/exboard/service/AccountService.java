package com.example.exboard.service;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.exboard.mapper.AccountMapper;

@Service
public class AccountService implements UserDetailsService {

    private final AccountMapper accountMapper;

    public AccountService(AccountMapper accountMapper) {
        this.accountMapper = accountMapper;
    }

    // 아이디로 계정을 찾아 저장된 비밀번호 해시를 Spring Security에 전달
    @Override
    public UserDetails loadUserByUsername(String username) {
        var account = accountMapper.findByUserId(username);
        if (account == null) {
            throw new UsernameNotFoundException("Account not found");
        }

        return User.withUsername(account.getUserId())
                .password(account.getPasswordHash())
                .roles("USER")
                .build();
    }
}
