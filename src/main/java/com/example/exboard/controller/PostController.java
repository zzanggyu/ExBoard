package com.example.exboard.controller;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;

import com.example.exboard.service.PostService;

@Controller
public class PostController {

    private static final int PAGE_SIZE = 10;

    private final JdbcTemplate jdbcTemplate;
    private final PostService postService;

    public PostController(JdbcTemplate jdbcTemplate, PostService postService) {
        this.jdbcTemplate = jdbcTemplate;
        this.postService = postService;
    }

    @GetMapping("/posts")
    public String posts(@RequestParam(name = "page", defaultValue = "1") long page, Model model) {
        long totalPosts = postService.countPosts();
        long totalPages = Math.max(1L, Math.ceilDiv(totalPosts, PAGE_SIZE));
        long currentPage = Math.clamp(page, 1L, totalPages);
        long offset = (currentPage - 1) * PAGE_SIZE;

        model.addAttribute("posts", postService.findPosts(offset, PAGE_SIZE));
        model.addAttribute("offset", offset);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("firstPageLink", Math.max(1L, currentPage - 2));
        model.addAttribute("lastPageLink", Math.min(totalPages, currentPage + 2));
        return "posts/list";
    }

    @GetMapping("/posts/{idx}")
    public String detail(@PathVariable("idx") long idx,
                         @RequestParam(name = "page", defaultValue = "1") long page,
                         Model model) {
        var post = postService.findPostByIdx(idx)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("post", post);
        model.addAttribute("listPage", Math.max(1L, page));
        return "posts/detail";
    }

    @GetMapping("/db-check")
    @ResponseBody
    public Integer checkDatabase() {
        return jdbcTemplate.queryForObject("SELECT 1", Integer.class);
    }
}