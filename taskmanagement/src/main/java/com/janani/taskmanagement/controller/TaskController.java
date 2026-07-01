package com.janani.taskmanagement.controller;

import com.janani.taskmanagement.dto.TaskHistoryResponse;
import com.janani.taskmanagement.dto.TaskRequest;
import com.janani.taskmanagement.dto.TaskResponse;
import com.janani.taskmanagement.dto.TaskStatusRequest;
import com.janani.taskmanagement.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    /** POST /api/tasks - Create a new task */
    @PostMapping
    public ResponseEntity<TaskResponse> createTask(
            @Valid @RequestBody TaskRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        TaskResponse response = taskService.createTask(request, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /** GET /api/tasks - List accessible tasks */
    @GetMapping
    public ResponseEntity<List<TaskResponse>> listTasks(
            @AuthenticationPrincipal UserDetails userDetails) {

        List<TaskResponse> tasks = taskService.listTasks(userDetails.getUsername());
        return ResponseEntity.ok(tasks);
    }

    /** GET /api/tasks/{id} - Get task by ID */
    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTask(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        TaskResponse response = taskService.getTask(id, userDetails.getUsername());
        return ResponseEntity.ok(response);
    }

    /** PUT /api/tasks/{id} - Update task */
    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        TaskResponse response = taskService.updateTask(id, request, userDetails.getUsername());
        return ResponseEntity.ok(response);
    }

    /** DELETE /api/tasks/{id} - Delete task */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        taskService.deleteTask(id, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }

    /** PUT /api/tasks/{id}/assign/{userId} - Assign task to a user */
    @PutMapping("/{id}/assign/{userId}")
    public ResponseEntity<TaskResponse> assignTask(
            @PathVariable Long id,
            @PathVariable Long userId,
            @AuthenticationPrincipal UserDetails userDetails) {

        TaskResponse response = taskService.assignTask(id, userId, userDetails.getUsername());
        return ResponseEntity.ok(response);
    }

    /** PUT /api/tasks/{id}/status - Change task status */
    @PutMapping("/{id}/status")
    public ResponseEntity<TaskResponse> changeStatus(
            @PathVariable Long id,
            @Valid @RequestBody TaskStatusRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        TaskResponse response = taskService.changeStatus(id, request.getStatus(), userDetails.getUsername());
        return ResponseEntity.ok(response);
    }

    /** PUT /api/tasks/{id}/close - Close a task */
    @PutMapping("/{id}/close")
    public ResponseEntity<TaskResponse> closeTask(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        TaskResponse response = taskService.closeTask(id, userDetails.getUsername());
        return ResponseEntity.ok(response);
    }

    /** PUT /api/tasks/{id}/reopen - Reopen a closed task */
    @PutMapping("/{id}/reopen")
    public ResponseEntity<TaskResponse> reopenTask(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        TaskResponse response = taskService.reopenTask(id, userDetails.getUsername());
        return ResponseEntity.ok(response);
    }

    /** GET /api/tasks/{id}/history - Get task history */
    @GetMapping("/{id}/history")
    public ResponseEntity<List<TaskHistoryResponse>> getHistory(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        List<TaskHistoryResponse> history = taskService.getHistory(id, userDetails.getUsername());
        return ResponseEntity.ok(history);
    }
}
