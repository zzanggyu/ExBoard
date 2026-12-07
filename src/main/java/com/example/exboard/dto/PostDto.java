package com.example.exboard.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PostDto {

    private long idx;
    private int depth; // 원글인지 댓글인지
    private String authorId; // ID
    private String title; // 제목
    private String userName; // 작성자
    private String contents; // 본문
    private String contentsPreview; // 본문에서 html태그 제거
    private String regDate; // 등록일
}
