package com.example.exboard.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.exboard.dto.PostDto;

@Mapper
public interface PostMapper {

    List<PostDto> findPosts(@Param("offset") long offset, @Param("pageSize") int pageSize,
                            @Param("searchType") String searchType, @Param("pattern") String pattern);

    PostDto findPostByIdx(@Param("idx") long idx);

    long countPosts(@Param("searchType") String searchType, @Param("pattern") String pattern);

    List<PostDto> findReplies(@Param("parentIdx") long parentIdx);

    int insertReply(@Param("parentIdx") long parentIdx, @Param("authorId") String authorId,
                    @Param("userName") String userName, @Param("contents") String contents);
    
    int insertPost(@Param("post") PostDto post, @Param("authorId") String authorId);

    int updateOwnedPost(@Param("idx") long idx, @Param("authorId") String authorId,
                        @Param("title") String title, @Param("contents") String contents);

    int updateCommtents(@Param("idx") long idx, @Param("authorId") String authorId,
    					@Param("contents") String contents, @Param("parentIdx") long parentIdx);

    int deleteOwnedPost(@Param("idx") long idx, @Param("authorId") String authorId);

    int deleteComments(@Param("idx") long idx, @Param("authorId") String authorId,
    					@Param("parentIdx") long parentIdx);


}
