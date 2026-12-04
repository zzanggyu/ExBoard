package com.example.exboard.dto;

public class PostDto {

    private long idx;
    private int depth;
    private String authorId;
    private String title;
    private String userName;
    private String contents;
    private String contentsPreview;
    private String regDate;

    public String getAuthorId() {
        return authorId;
    }

    public void setAuthorId(String authorId) {
        this.authorId = authorId;
    }

    public int getDepth() {
        return depth;
    }

    public void setDepth(int depth) {
        this.depth = depth;
    }

    public long getIdx() {
        return idx;
    }

    public void setIdx(long idx) {
        this.idx = idx;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }
    
    public String getContentsPreview() {
        return contentsPreview;
    }

    public void setContentsPreview(String contentsPreview) {
        this.contentsPreview = contentsPreview;
    }

    public String getContents() {
    	return contents;
    }
    
    public void setContents(String contents) {
    	this.contents = contents;
    }
    
    public String getRegDate() {
    	return regDate;
    }
    
    public void setRegDate(String regDate) {
    	this.regDate = regDate;
    }
}
