package com.example.exboard.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.exboard.dto.AccountDto;

@Mapper
public interface AccountMapper {

    AccountDto findByUserId(@Param("userId") String userId);

    String findUserName(@Param("userId") String userId);
}
