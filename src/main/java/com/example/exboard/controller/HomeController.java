package com.example.exboard.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    // 메인 JSP를 열기
    @GetMapping("/")
    public String home() {
        return "home";
    }


    // 입력 폼을 표시하고 폼 제출은 Spring Security에서 처리
    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
