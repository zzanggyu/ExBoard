package com.example.exboard.service;

import java.util.List;
import java.util.Optional;

import org.jsoup.Jsoup;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import com.example.exboard.dto.PostDto;
import com.example.exboard.mapper.AccountMapper;
import com.example.exboard.mapper.PostMapper;

@Service
public class PostService {

    private final PostMapper postMapper;

    private final AccountMapper accountMapper;

    public PostService(PostMapper postMapper, AccountMapper accountMapper) {
        this.postMapper = postMapper;
        this.accountMapper = accountMapper;
    }

    // ===== 게시글 조회 =====
    // 전체 페이지 수를 계산할 때 사용할 게시글 건수를 조회
    public long countPosts(String searchType, String keyword) {
        return postMapper.countPosts(searchType, searchPattern(keyword));
    }

    // 요청한 페이지의 게시글을 조회하고 각 글의 본문 표시용 텍스트를 준비
    public List<PostDto> findPosts(long offset, int pageSize, String searchType, String keyword) {
        List<PostDto> posts = postMapper.findPosts(offset, pageSize, searchType, searchPattern(keyword));

        posts.forEach(this::populateContentsText);
        return posts;
    }

    // 글 번호로 상세 데이터를 조회하고, 글이 있을 때만 본문 표시용 텍스트를 준비
    public Optional<PostDto> findPostByIdx(long idx) {
        Optional<PostDto> post = Optional.ofNullable(postMapper.findPostByIdx(idx));
        post.ifPresent(this::populateContentsText);
        return post;
    }

    // ===== 게시글 등록 =====
    // 로그인 계정으로 작성자 정보를 채우고 등록한 글 번호를 반환
    public long createPost(String authorId, String title, String contents) {
        String userName = requireUserName(authorId);

        var post = new PostDto();
        post.setTitle(title);
        post.setContents(HtmlUtils.htmlEscape(contents));
        post.setUserName(userName);
        postMapper.insertPost(post, authorId);
        return post.getIdx();
    }

    // ===== 게시글 수정 =====
    // 수정 화면에서 편집할 수 있는 본인 글을 조회
    public PostDto findPostForEdit(long idx, String authorId) {
        PostDto post = postMapper.findPostByIdx(idx);
        if (post == null || post.getDepth() != 0 || !authorId.equals(post.getAuthorId())) {
            throw new AccessDeniedException("Post cannot be edited by this account");
        }

        String contents = post.getContents();
        post.setContents(contents == null ? "" : HtmlUtils.htmlUnescape(contents));
        return post;
    }

    // 저장 시점에도 글 번호와 작성자 아이디를 함께 검사
    public void updatePost(long idx, String authorId, String title, String contents) {
        if (postMapper.updateOwnedPost(idx, authorId, title, HtmlUtils.htmlEscape(contents)) == 0) {
            throw new AccessDeniedException("Post cannot be edited by this account");
        }
    }

    // ===== 게시글 삭제 =====
    // 삭제된 행이 없으면 글이 없거나 로그인 사용자의 글이 아님
    public void deletePost(long idx, String authorId) {
        if (postMapper.deleteOwnedPost(idx, authorId) == 0) {
            throw new AccessDeniedException("Post cannot be deleted by this account");
        }
    }

    // ===== 댓글 조회 =====
    // 댓글 조회
    public List<PostDto> findReplies(long parentIdx) {
        List<PostDto> replies = postMapper.findReplies(parentIdx);
        for (PostDto reply : replies) {
            populateContentsText(reply);
            if (reply.getContents() != null) {
                reply.setContents(HtmlUtils.htmlUnescape(reply.getContents()));
            }
        }
        return replies;
    }

    // ===== 댓글 등록 =====
    // 원글에 댓글을 등록하고 원글이 없으면 저장하지 않음
    public boolean createReply(long parentIdx, String authorId, String contents) {
        String userName = requireUserName(authorId);
        return postMapper.insertReply(parentIdx, authorId, userName, HtmlUtils.htmlEscape(contents)) == 1;
    }

    // ===== 댓글 수정 =====
    // 댓글 수정
    public void updateReply(long idx, String authorId, String contents, long parentIdx) {
    	if(postMapper.updateCommtents(idx, authorId, HtmlUtils.htmlEscape(contents), parentIdx) == 0 ) {
    		throw new AccessDeniedException("Post cannot be edited by this account");
    	}
    }

    // ===== 댓글 삭제 =====
    // 댓글 삭제
    public void deleteReply(long idx, String authorId, long parentIdx) {
    	if(postMapper.deleteComments(idx, authorId, parentIdx) == 0 ) {
    		throw new AccessDeniedException("Post cannot be edited by this account");
    	}
    }

    // ===== 내부 처리 =====
    private String searchPattern(String keyword) {
        if (keyword.isEmpty()) {
            return "";
        }
        return "%" + keyword.replace("~", "~~").replace("%", "~%")
                .replace("_", "~_").replace("[", "~[") + "%";
    }

    // 계정 조회
    private String requireUserName(String authorId) {
        String userName = accountMapper.findUserName(authorId);
        if (userName == null) {
            throw new AccessDeniedException("Account not found");
        }
        return userName;
    }

    // 목록과 상세 화면에서 사용할 일반 텍스트를 HTML 본문에서 추출
    private void populateContentsText(PostDto post) {
        String contents = post.getContents();
        String contentsText = contents == null ? "" : Jsoup.parseBodyFragment(contents).body().text();
        post.setContentsText(contentsText);
    }

}
