package com.example.exboard.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.exboard.dto.PostDto;

@Mapper
public interface PostMapper {

    List<PostDto> findPosts(@Param("offset") long offset, @Param("pageSize") int pageSize);

    PostDto findPostByIdx(@Param("idx") long idx);

    long countPosts();
}
