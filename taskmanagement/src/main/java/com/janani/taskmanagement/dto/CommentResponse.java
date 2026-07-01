package com.janani.taskmanagement.dto;

import com.janani.taskmanagement.entity.Comment;

import java.time.LocalDateTime;

public class CommentResponse {

    private Long id;
    private Long taskId;
    private UserSummary author;
    private String content;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public CommentResponse() {}

    public static CommentResponse from(Comment comment) {
        CommentResponse dto = new CommentResponse();
        dto.id = comment.getId();
        dto.taskId = comment.getTask().getId();
        dto.author = UserSummary.from(comment.getAuthor());
        dto.content = comment.getContent();
        dto.createdAt = comment.getCreatedAt();
        dto.updatedAt = comment.getUpdatedAt();
        return dto;
    }

    public Long getId() { return id; }
    public Long getTaskId() { return taskId; }
    public UserSummary getAuthor() { return author; }
    public String getContent() { return content; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public void setId(Long id) { this.id = id; }
    public void setTaskId(Long taskId) { this.taskId = taskId; }
    public void setAuthor(UserSummary author) { this.author = author; }
    public void setContent(String content) { this.content = content; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
