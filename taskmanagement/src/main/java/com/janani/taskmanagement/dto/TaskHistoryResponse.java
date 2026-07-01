package com.janani.taskmanagement.dto;

import com.janani.taskmanagement.entity.TaskHistory;

import java.time.LocalDateTime;

public class TaskHistoryResponse {

    private Long id;
    private Long taskId;
    private UserSummary actor;
    private String action;
    private String details;
    private LocalDateTime createdAt;

    public TaskHistoryResponse() {
    }

    public static TaskHistoryResponse from(TaskHistory history) {
        TaskHistoryResponse dto = new TaskHistoryResponse();
        dto.id = history.getId();
        dto.taskId = history.getTask().getId();
        dto.actor = UserSummary.from(history.getActor());
        dto.action = history.getAction();
        dto.details = history.getDetails();
        dto.createdAt = history.getCreatedAt();
        return dto;
    }

    public Long getId() { return id; }
    public Long getTaskId() { return taskId; }
    public UserSummary getActor() { return actor; }
    public String getAction() { return action; }
    public String getDetails() { return details; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setId(Long id) { this.id = id; }
    public void setTaskId(Long taskId) { this.taskId = taskId; }
    public void setActor(UserSummary actor) { this.actor = actor; }
    public void setAction(String action) { this.action = action; }
    public void setDetails(String details) { this.details = details; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
