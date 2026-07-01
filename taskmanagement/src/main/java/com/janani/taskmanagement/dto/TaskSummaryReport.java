package com.janani.taskmanagement.dto;

public class TaskSummaryReport {

    private long totalTasks;
    private long openTasks;
    private long inProgressTasks;
    private long completedTasks;
    private long closedTasks;
    private long overdueTasks;

    public TaskSummaryReport() {}

    public TaskSummaryReport(long totalTasks, long openTasks, long inProgressTasks,
                             long completedTasks, long closedTasks, long overdueTasks) {
        this.totalTasks = totalTasks;
        this.openTasks = openTasks;
        this.inProgressTasks = inProgressTasks;
        this.completedTasks = completedTasks;
        this.closedTasks = closedTasks;
        this.overdueTasks = overdueTasks;
    }

    public long getTotalTasks() { return totalTasks; }
    public long getOpenTasks() { return openTasks; }
    public long getInProgressTasks() { return inProgressTasks; }
    public long getCompletedTasks() { return completedTasks; }
    public long getClosedTasks() { return closedTasks; }
    public long getOverdueTasks() { return overdueTasks; }

    public void setTotalTasks(long totalTasks) { this.totalTasks = totalTasks; }
    public void setOpenTasks(long openTasks) { this.openTasks = openTasks; }
    public void setInProgressTasks(long inProgressTasks) { this.inProgressTasks = inProgressTasks; }
    public void setCompletedTasks(long completedTasks) { this.completedTasks = completedTasks; }
    public void setClosedTasks(long closedTasks) { this.closedTasks = closedTasks; }
    public void setOverdueTasks(long overdueTasks) { this.overdueTasks = overdueTasks; }
}
