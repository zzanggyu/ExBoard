package com.example.exboard.service;

import java.util.List;
import java.util.Optional;

import org.jsoup.Jsoup;
import org.springframework.stereotype.Service;

import com.example.exboard.dto.PostDto;
import com.example.exboard.mapper.PostMapper;

@Service
public class PostService {

    private final PostMapper postMapper;

    public PostService(PostMapper postMapper) {
        this.postMapper = postMapper;
    }

    public long countPosts() {
        return postMapper.countPosts();
    }

    public List<PostDto> findPosts(long offset, int pageSize) {
        List<PostDto> posts = postMapper.findPosts(offset, pageSize);

        posts.forEach(this::prepareContentsPreview);
        return posts;
    }

    public Optional<PostDto> findPostByIdx(long idx) {
        Optional<PostDto> post = Optional.ofNullable(postMapper.findPostByIdx(idx));
        post.ifPresent(this::prepareContentsPreview);
        return post;
    }

    private void prepareContentsPreview(PostDto post) {
        String contents = post.getContents();
        String preview = contents == null ? "" : Jsoup.parseBodyFragment(contents).body().text();
        post.setContentsPreview(preview);
    }
}
