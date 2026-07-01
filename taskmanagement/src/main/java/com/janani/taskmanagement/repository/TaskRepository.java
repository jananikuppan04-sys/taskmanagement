package com.janani.taskmanagement.repository;

import com.janani.taskmanagement.entity.Task;
import com.janani.taskmanagement.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    // Find tasks where user is creator or assigned
    @Query("SELECT t FROM Task t WHERE t.createdBy = :user OR t.assignedTo = :user")
    List<Task> findByCreatedByOrAssignedTo(@Param("user") User user);
}
