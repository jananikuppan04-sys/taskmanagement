package com.janani.taskmanagement.repository;

import com.janani.taskmanagement.entity.Comment;
import com.janani.taskmanagement.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByTaskOrderByCreatedAtAsc(Task task);
}
