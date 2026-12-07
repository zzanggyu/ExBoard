package com.example.exboard.controller;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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

    // ===== 게시글 조회 =====
    // 페이지 범위와 조회 시작 위치를 계산하고 목록 화면에 전달
    @GetMapping("/posts")
    public String posts(@RequestParam(name = "page", defaultValue = "1") long page,
                        @RequestParam(name = "searchType", defaultValue = "title") String searchType,
                        @RequestParam(name = "keyword", defaultValue = "") String keyword,
                        Model model) {
        String criterion = "author".equals(searchType) ? "author" : "title";
        String searchText = keyword.strip();
        long totalPosts = postService.countPosts(criterion, searchText);
        long totalPages = Math.max(1L, Math.ceilDiv(totalPosts, PAGE_SIZE));
        long currentPage = Math.clamp(page, 1L, totalPages);
        long offset = (currentPage - 1) * PAGE_SIZE;

        model.addAttribute("posts", postService.findPosts(offset, PAGE_SIZE, criterion, searchText));
        model.addAttribute("searchType", criterion);
        model.addAttribute("keyword", searchText);
        model.addAttribute("offset", offset);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("firstPageLink", Math.max(1L, currentPage - 2));
        model.addAttribute("lastPageLink", Math.min(totalPages, currentPage + 2));
        return "posts/list";
    }

    // ===== 게시글 상세(댓글) 조회 =====
    // 글 한 건을 조회하고 목록으로 돌아갈 페이지 번호를 전달
    @GetMapping("/posts/{idx}")
    public String detail(@PathVariable("idx") long idx,
                         @RequestParam(name = "page", defaultValue = "1") long page,
                         Principal principal, Model model) {
        var post = postService.findPostByIdx(idx)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("post", post);
        // 버튼 표시를 결정하고, 실제 수정 및 삭제 권한은 SQL 조건에서도 검사
        model.addAttribute("canManagePost", principal != null && principal.getName().equals(post.getAuthorId()));
        model.addAttribute("listPage", Math.max(1L, page));
        if (post.getDepth() == 0) {
            model.addAttribute("replies", postService.findReplies(idx));
        }
        return "posts/detail";
    }

    // ===== 게시글 등록 =====
    // 글쓰기 화면을 열고 취소 시 돌아갈 목록 페이지를 전달
    @GetMapping("/posts/new")
    public String write(@RequestParam(name = "page", defaultValue = "1") long page, Model model) {
        model.addAttribute("listPage", Math.max(1L, page));
        return "posts/write";
    }

    // 입력을 확인하고 등록에 성공하면 게시글 목록으로 이동
    @PostMapping("/posts")
    public String create(@RequestParam("title") String title,
                         @RequestParam("contents") String contents,
                         @RequestParam(name = "page", defaultValue = "1") long page,
                         Principal principal, Model model) {
        long listPage = Math.max(1L, page);
        if (title.isBlank() || contents.isBlank()) {
            model.addAttribute("error", "제목과 본문을 모두 입력하세요.");
            model.addAttribute("title", title);
            model.addAttribute("contents", contents);
            model.addAttribute("listPage", listPage);
            return "posts/write";
        }

        // 작성자 ID는 서버가 확인한 로그인 정보에서 가져옴
        postService.createPost(principal.getName(), title.strip(), contents);
        return "redirect:/posts";
    }

    // ===== 게시글 수정 =====
    // 로그인한 작성자에게 기존 제목과 본문을 채운 수정 폼을 표시
    @GetMapping("/posts/{idx}/edit")
    public String edit(@PathVariable("idx") long idx,
                       @RequestParam(name = "page", defaultValue = "1") long page,
                       Principal principal, Model model) {
        var post = postService.findPostForEdit(idx, principal.getName());
        model.addAttribute("editIdx", idx);
        model.addAttribute("title", post.getTitle());
        model.addAttribute("contents", post.getContents());
        model.addAttribute("listPage", Math.max(1L, page));
        return "posts/write";
    }

    // 수정에 성공하면 같은 게시글의 상세 화면으로 이동
    @PostMapping("/posts/{idx}/edit")
    public String update(@PathVariable("idx") long idx,
                         @RequestParam("title") String title,
                         @RequestParam("contents") String contents,
                         @RequestParam(name = "page", defaultValue = "1") long page,
                         Principal principal, Model model) {
        long listPage = Math.max(1L, page);
        if (title.isBlank() || contents.isBlank()) {
            postService.findPostForEdit(idx, principal.getName());
            model.addAttribute("error", "제목과 본문을 모두 입력하세요.");
            model.addAttribute("editIdx", idx);
            model.addAttribute("title", title);
            model.addAttribute("contents", contents);
            model.addAttribute("listPage", listPage);
            return "posts/write";
        }

        postService.updatePost(idx, principal.getName(), title.strip(), contents);
        return "redirect:/posts/" + idx + "?page=" + listPage;
    }

    // ===== 게시글 삭제 =====
    // 로그인한 작성자의 글을 삭제한 뒤 보고 있던 목록으로 이동
    @PostMapping("/posts/{idx}/delete")
    public String delete(@PathVariable("idx") long idx,
                         @RequestParam(name = "page", defaultValue = "1") long page,
                         Principal principal) {
        postService.deletePost(idx, principal.getName());
        return "redirect:/posts?page=" + Math.max(1L, page);
    }

    // ===== 댓글 등록 =====
    // 댓글을 저장한 뒤 원글의 댓글 영역으로 돌아감
    @GetMapping("/posts/{idx}/replies/new")
    public String openReplyForm(@PathVariable("idx") long idx,
                                @RequestParam(name = "page", defaultValue = "1") long page) {
        return replyRedirect(idx, page);
    }

    @PostMapping("/posts/{idx}/replies")
    public String createReply(@PathVariable("idx") long idx,
                              @RequestParam("replyContents") String contents,
                              @RequestParam(name = "page", defaultValue = "1") long page,
                              Principal principal, RedirectAttributes redirect) {
        if (contents.isBlank()) {
            redirect.addFlashAttribute("replyError", "댓글 내용을 입력하세요.");
        } else if (!postService.createReply(idx, principal.getName(), contents.strip())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return replyRedirect(idx, page);
    }

    // ===== 댓글 수정 =====
    // 댓글 수정
    @PostMapping("/posts/{idx}/replies/{replyIdx}/edit")
    public String updateReply(@PathVariable("idx") long idx,
                              @PathVariable("replyIdx") long replyIdx,
                              @RequestParam("replyContents") String contents,
                              @RequestParam(name = "page", defaultValue = "1") long page,
                              Principal principal, RedirectAttributes redirect) {
        if (contents.isBlank()) {
            redirect.addFlashAttribute("replyError", "댓글 내용을 입력하세요.");
        } else {
            postService.updateReply(replyIdx, principal.getName(), contents.strip(), idx);
        }
        return replyRedirect(idx, page);
    }

    // ===== 댓글 삭제 =====
    // 댓글 삭제
    @PostMapping("/posts/{idx}/replies/{replyIdx}/delete")
    public String deleteReply(@PathVariable("idx") long idx,
                              @PathVariable("replyIdx") long replyIdx,
                              @RequestParam(name = "page", defaultValue = "1") long page,
                              Principal principal) {
        postService.deleteReply(replyIdx, principal.getName(), idx);
        return replyRedirect(idx, page);
    }

    // ===== DB 연결 확인 =====
    @GetMapping("/db-check")
    @ResponseBody
    public Integer checkDatabase() {
        return jdbcTemplate.queryForObject("SELECT 1", Integer.class);
    }

    // ===== 응답 경로 생성 =====
    private String replyRedirect(long idx, long page) {
        return "redirect:/posts/" + idx + "?page=" + Math.max(1L, page) + "#replies-heading";
    }
}