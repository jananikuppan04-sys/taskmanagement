package com.janani.taskmanagement.dto;

public class UserPerformanceReport {

    private Long userId;
    private String name;
    private String email;
    private long assignedTaskCount;
    private long completedTaskCount;
    private long openTaskCount;

    public UserPerformanceReport() {}

    public UserPerformanceReport(Long userId, String name, String email,
                                 long assignedTaskCount, long completedTaskCount, long openTaskCount) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.assignedTaskCount = assignedTaskCount;
        this.completedTaskCount = completedTaskCount;
        this.openTaskCount = openTaskCount;
    }

    public Long getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public long getAssignedTaskCount() { return assignedTaskCount; }
    public long getCompletedTaskCount() { return completedTaskCount; }
    public long getOpenTaskCount() { return openTaskCount; }

    public void setUserId(Long userId) { this.userId = userId; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setAssignedTaskCount(long assignedTaskCount) { this.assignedTaskCount = assignedTaskCount; }
    public void setCompletedTaskCount(long completedTaskCount) { this.completedTaskCount = completedTaskCount; }
    public void setOpenTaskCount(long openTaskCount) { this.openTaskCount = openTaskCount; }
}
