package com.janani.taskmanagement.dto;

import com.janani.taskmanagement.entity.Task;
import com.janani.taskmanagement.entity.TaskPriority;
import com.janani.taskmanagement.entity.TaskStatus;

import java.time.LocalDateTime;

public class TaskResponse {

    private Long id;
    private String title;
    private String description;
    private TaskPriority priority;
    private TaskStatus status;
    private UserSummary createdBy;
    private UserSummary assignedTo;
    private LocalDateTime dueDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime closedAt;

    public TaskResponse() {
    }

    // Factory method to build from entity (never exposes password)
    public static TaskResponse from(Task task) {
        TaskResponse dto = new TaskResponse();
        dto.id = task.getId();
        dto.title = task.getTitle();
        dto.description = task.getDescription();
        dto.priority = task.getPriority();
        dto.status = task.getStatus();
        dto.dueDate = task.getDueDate();
        dto.createdAt = task.getCreatedAt();
        dto.updatedAt = task.getUpdatedAt();
        dto.closedAt = task.getClosedAt();

        if (task.getCreatedBy() != null) {
            dto.createdBy = UserSummary.from(task.getCreatedBy());
        }
        if (task.getAssignedTo() != null) {
            dto.assignedTo = UserSummary.from(task.getAssignedTo());
        }
        return dto;
    }

    // Getters

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public TaskPriority getPriority() { return priority; }
    public TaskStatus getStatus() { return status; }
    public UserSummary getCreatedBy() { return createdBy; }
    public UserSummary getAssignedTo() { return assignedTo; }
    public LocalDateTime getDueDate() { return dueDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public LocalDateTime getClosedAt() { return closedAt; }

    // Setters

    public void setId(Long id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setPriority(TaskPriority priority) { this.priority = priority; }
    public void setStatus(TaskStatus status) { this.status = status; }
    public void setCreatedBy(UserSummary createdBy) { this.createdBy = createdBy; }
    public void setAssignedTo(UserSummary assignedTo) { this.assignedTo = assignedTo; }
    public void setDueDate(LocalDateTime dueDate) { this.dueDate = dueDate; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public void setClosedAt(LocalDateTime closedAt) { this.closedAt = closedAt; }
}
