package com.janani.taskmanagement.service;

import com.janani.taskmanagement.dto.TaskSummaryReport;
import com.janani.taskmanagement.dto.UserPerformanceReport;
import com.janani.taskmanagement.dto.UserSummary;
import com.janani.taskmanagement.entity.Task;
import com.janani.taskmanagement.entity.TaskStatus;
import com.janani.taskmanagement.entity.User;
import com.janani.taskmanagement.repository.TaskRepository;
import com.janani.taskmanagement.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AdminService {

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;

    public AdminService(UserRepository userRepository,
                        TaskRepository taskRepository) {
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
    }

    public List<UserSummary> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(UserSummary::from)
                .collect(Collectors.toList());
    }

    public TaskSummaryReport getTaskSummary() {
        List<Task> all = taskRepository.findAll();
        long total = all.size();
        long open = all.stream().filter(t -> t.getStatus() == TaskStatus.OPEN).count();
        long inProgress = all.stream().filter(t -> t.getStatus() == TaskStatus.IN_PROGRESS).count();
        long completed = all.stream().filter(t -> t.getStatus() == TaskStatus.COMPLETED).count();
        long closed = all.stream().filter(t -> t.getStatus() == TaskStatus.CLOSED).count();
        LocalDateTime now = LocalDateTime.now();
        long overdue = all.stream()
                .filter(t -> t.getDueDate() != null
                        && t.getDueDate().isBefore(now)
                        && t.getStatus() != TaskStatus.CLOSED
                        && t.getStatus() != TaskStatus.COMPLETED)
                .count();
        return new TaskSummaryReport(total, open, inProgress, completed, closed, overdue);
    }

    public List<UserPerformanceReport> getUserPerformance() {
        List<User> users = userRepository.findAll();
        List<Task> allTasks = taskRepository.findAll();

        return users.stream().map(user -> {
            long assigned = allTasks.stream()
                    .filter(t -> t.getAssignedTo() != null
                            && t.getAssignedTo().getId().equals(user.getId()))
                    .count();
            long completed = allTasks.stream()
                    .filter(t -> t.getAssignedTo() != null
                            && t.getAssignedTo().getId().equals(user.getId())
                            && t.getStatus() == TaskStatus.COMPLETED)
                    .count();
            long open = allTasks.stream()
                    .filter(t -> t.getAssignedTo() != null
                            && t.getAssignedTo().getId().equals(user.getId())
                            && t.getStatus() == TaskStatus.OPEN)
                    .count();
            return new UserPerformanceReport(user.getId(), user.getName(), user.getEmail(),
                    assigned, completed, open);
        }).collect(Collectors.toList());
    }
}
