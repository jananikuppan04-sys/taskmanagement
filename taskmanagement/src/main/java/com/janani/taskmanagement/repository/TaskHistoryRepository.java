package com.janani.taskmanagement.repository;

import com.janani.taskmanagement.entity.Task;
import com.janani.taskmanagement.entity.TaskHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskHistoryRepository extends JpaRepository<TaskHistory, Long> {

    List<TaskHistory> findByTaskOrderByCreatedAtAsc(Task task);
}
