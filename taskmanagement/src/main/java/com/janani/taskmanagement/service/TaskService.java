package com.janani.taskmanagement.service;

import com.janani.taskmanagement.dto.TaskHistoryResponse;
import com.janani.taskmanagement.dto.TaskRequest;
import com.janani.taskmanagement.dto.TaskResponse;
import com.janani.taskmanagement.entity.*;
import com.janani.taskmanagement.exception.AccessDeniedException;
import com.janani.taskmanagement.exception.TaskNotFoundException;
import com.janani.taskmanagement.repository.TaskHistoryRepository;
import com.janani.taskmanagement.repository.TaskRepository;
import com.janani.taskmanagement.repository.UserRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskHistoryRepository taskHistoryRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public TaskService(TaskRepository taskRepository,
                       TaskHistoryRepository taskHistoryRepository,
                       UserRepository userRepository,
                       NotificationService notificationService) {
        this.taskRepository = taskRepository;
        this.taskHistoryRepository = taskHistoryRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    // ── Helper ─────────────────────────────────────────────────────────────────

    public User loadUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
    }

    public Task loadTask(Long taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException(taskId));
    }

    public boolean isAdmin(User user) {
        return user.getRole() == Role.ADMIN;
    }

    public boolean isCreator(Task task, User user) {
        return task.getCreatedBy().getId().equals(user.getId());
    }

    public boolean isAssignee(Task task, User user) {
        return task.getAssignedTo() != null &&
               task.getAssignedTo().getId().equals(user.getId());
    }

    private void recordHistory(Task task, User actor, String action, String details) {
        TaskHistory history = new TaskHistory(task, actor, action, details);
        taskHistoryRepository.save(history);
    }

    // ── Create ─────────────────────────────────────────────────────────────────

    public TaskResponse createTask(TaskRequest request, String actorEmail) {
        User actor = loadUser(actorEmail);

        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority() != null ? request.getPriority() : TaskPriority.MEDIUM);
        task.setStatus(TaskStatus.OPEN);
        task.setCreatedBy(actor);
        task.setDueDate(request.getDueDate());

        Task saved = taskRepository.save(task);
        recordHistory(saved, actor, "CREATED",
                "Task '" + saved.getTitle() + "' created with priority " + saved.getPriority());

        return TaskResponse.from(saved);
    }

    // ── Read ───────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<TaskResponse> listTasks(String actorEmail) {
        User actor = loadUser(actorEmail);

        List<Task> tasks;
        if (isAdmin(actor)) {
            tasks = taskRepository.findAll();
        } else {
            tasks = taskRepository.findByCreatedByOrAssignedTo(actor);
        }

        return tasks.stream()
                .map(TaskResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TaskResponse getTask(Long taskId, String actorEmail) {
        User actor = loadUser(actorEmail);
        Task task = loadTask(taskId);

        if (!isAdmin(actor) && !isCreator(task, actor) && !isAssignee(task, actor)) {
            throw new AccessDeniedException("You do not have access to this task");
        }

        return TaskResponse.from(task);
    }

    // ── Update ─────────────────────────────────────────────────────────────────

    public TaskResponse updateTask(Long taskId, TaskRequest request, String actorEmail) {
        User actor = loadUser(actorEmail);
        Task task = loadTask(taskId);

        if (!isAdmin(actor) && !isCreator(task, actor)) {
            throw new AccessDeniedException("Only the task creator or ADMIN can edit a task");
        }

        StringBuilder changes = new StringBuilder();

        if (request.getTitle() != null && !request.getTitle().equals(task.getTitle())) {
            changes.append("title: '").append(task.getTitle()).append("' -> '").append(request.getTitle()).append("'; ");
            task.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            task.setDescription(request.getDescription());
            changes.append("description updated; ");
        }
        if (request.getPriority() != null && request.getPriority() != task.getPriority()) {
            changes.append("priority: ").append(task.getPriority()).append(" -> ").append(request.getPriority()).append("; ");
            task.setPriority(request.getPriority());
        }
        if (request.getDueDate() != null) {
            task.setDueDate(request.getDueDate());
            changes.append("dueDate updated; ");
        }

        Task saved = taskRepository.save(task);
        recordHistory(saved, actor, "EDITED",
                changes.length() > 0 ? changes.toString() : "No changes detected");

        return TaskResponse.from(saved);
    }

    // ── Delete ─────────────────────────────────────────────────────────────────

    public void deleteTask(Long taskId, String actorEmail) {
        User actor = loadUser(actorEmail);
        Task task = loadTask(taskId);

        if (!isAdmin(actor) && !isCreator(task, actor)) {
            throw new AccessDeniedException("Only the task creator or ADMIN can delete a task");
        }

        recordHistory(task, actor, "DELETED",
                "Task '" + task.getTitle() + "' deleted");
        taskHistoryRepository.deleteAll(taskHistoryRepository.findByTaskOrderByCreatedAtAsc(task));
        taskRepository.delete(task);
    }

    // ── Assign ─────────────────────────────────────────────────────────────────

    public TaskResponse assignTask(Long taskId, Long userId, String actorEmail) {
        User actor = loadUser(actorEmail);
        Task task = loadTask(taskId);

        if (!isAdmin(actor) && !isCreator(task, actor)) {
            throw new AccessDeniedException("Only the task creator or ADMIN can assign a task");
        }

        User assignee = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with id: " + userId));

        String previousAssignee = task.getAssignedTo() != null
                ? task.getAssignedTo().getEmail()
                : "nobody";

        task.setAssignedTo(assignee);
        Task saved = taskRepository.save(task);

        recordHistory(saved, actor, "ASSIGNED",
                "Task assigned from " + previousAssignee + " to " + assignee.getEmail());

        // Notify assignee
        notificationService.send(assignee,
                "You have been assigned task: " + saved.getTitle(),
                "TASK_ASSIGNED", saved.getId());

        return TaskResponse.from(saved);
    }

    // ── Status Change ──────────────────────────────────────────────────────────

    public TaskResponse changeStatus(Long taskId, TaskStatus newStatus, String actorEmail) {
        User actor = loadUser(actorEmail);
        Task task = loadTask(taskId);

        if (!isAdmin(actor) && !isCreator(task, actor) && !isAssignee(task, actor)) {
            throw new AccessDeniedException("You do not have permission to change status of this task");
        }

        if (!isAdmin(actor) && !isCreator(task, actor) && isAssignee(task, actor)) {
            if (newStatus != TaskStatus.IN_PROGRESS && newStatus != TaskStatus.COMPLETED) {
                throw new IllegalStateException(
                        "Assigned user can only change status to IN_PROGRESS or COMPLETED");
            }
        }

        if (task.getStatus() == TaskStatus.CLOSED) {
            throw new IllegalStateException("Task is CLOSED. Use the reopen endpoint first");
        }

        TaskStatus previousStatus = task.getStatus();
        task.setStatus(newStatus);
        Task saved = taskRepository.save(task);

        recordHistory(saved, actor, "STATUS_CHANGED",
                "Status changed from " + previousStatus + " to " + newStatus);

        // Notify task creator if status changed by someone else
        if (!isCreator(task, actor)) {
            notificationService.send(saved.getCreatedBy(),
                    "Task '" + saved.getTitle() + "' status changed to " + newStatus,
                    "STATUS_CHANGED", saved.getId());
        }
        // Notify assignee if changed by creator
        if (saved.getAssignedTo() != null && !isAssignee(task, actor)) {
            notificationService.send(saved.getAssignedTo(),
                    "Task '" + saved.getTitle() + "' status changed to " + newStatus,
                    "STATUS_CHANGED", saved.getId());
        }

        return TaskResponse.from(saved);
    }

    // ── Close ──────────────────────────────────────────────────────────────────

    public TaskResponse closeTask(Long taskId, String actorEmail) {
        User actor = loadUser(actorEmail);
        Task task = loadTask(taskId);

        if (!isAdmin(actor) && !isCreator(task, actor)) {
            throw new AccessDeniedException("Only the task creator or ADMIN can close a task");
        }
        if (task.getStatus() == TaskStatus.CLOSED) {
            throw new IllegalStateException("Task is already CLOSED");
        }

        TaskStatus previous = task.getStatus();
        task.setStatus(TaskStatus.CLOSED);
        task.setClosedAt(LocalDateTime.now());
        Task saved = taskRepository.save(task);

        recordHistory(saved, actor, "CLOSED",
                "Task closed (was " + previous + ")");

        // Notify assignee
        if (saved.getAssignedTo() != null) {
            notificationService.send(saved.getAssignedTo(),
                    "Task '" + saved.getTitle() + "' has been closed",
                    "TASK_CLOSED", saved.getId());
        }

        return TaskResponse.from(saved);
    }

    // ── Reopen ─────────────────────────────────────────────────────────────────

    public TaskResponse reopenTask(Long taskId, String actorEmail) {
        User actor = loadUser(actorEmail);
        Task task = loadTask(taskId);

        if (!isAdmin(actor) && !isCreator(task, actor)) {
            throw new AccessDeniedException("Only the task creator or ADMIN can reopen a task");
        }
        if (task.getStatus() != TaskStatus.CLOSED) {
            throw new IllegalStateException("Task is not CLOSED, cannot reopen");
        }

        task.setStatus(TaskStatus.OPEN);
        task.setClosedAt(null);
        Task saved = taskRepository.save(task);

        recordHistory(saved, actor, "REOPENED",
                "Task reopened; status reset to OPEN");

        // Notify assignee
        if (saved.getAssignedTo() != null) {
            notificationService.send(saved.getAssignedTo(),
                    "Task '" + saved.getTitle() + "' has been reopened",
                    "TASK_REOPENED", saved.getId());
        }

        return TaskResponse.from(saved);
    }

    // ── History ────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<TaskHistoryResponse> getHistory(Long taskId, String actorEmail) {
        User actor = loadUser(actorEmail);
        Task task = loadTask(taskId);

        if (!isAdmin(actor) && !isCreator(task, actor) && !isAssignee(task, actor)) {
            throw new AccessDeniedException("You do not have access to this task's history");
        }

        return taskHistoryRepository.findByTaskOrderByCreatedAtAsc(task)
                .stream()
                .map(TaskHistoryResponse::from)
                .collect(Collectors.toList());
    }
}
