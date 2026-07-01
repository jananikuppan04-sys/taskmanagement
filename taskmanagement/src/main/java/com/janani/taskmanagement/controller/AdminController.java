package com.janani.taskmanagement.controller;

import com.janani.taskmanagement.dto.TaskSummaryReport;
import com.janani.taskmanagement.dto.UserPerformanceReport;
import com.janani.taskmanagement.dto.UserSummary;
import com.janani.taskmanagement.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserSummary>> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @GetMapping("/reports/task-summary")
    public ResponseEntity<TaskSummaryReport> getTaskSummary() {
        return ResponseEntity.ok(adminService.getTaskSummary());
    }

    @GetMapping("/reports/user-performance")
    public ResponseEntity<List<UserPerformanceReport>> getUserPerformance() {
        return ResponseEntity.ok(adminService.getUserPerformance());
    }
}
