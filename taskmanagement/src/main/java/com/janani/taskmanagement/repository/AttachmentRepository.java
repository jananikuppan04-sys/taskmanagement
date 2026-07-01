package com.janani.taskmanagement.repository;

import com.janani.taskmanagement.entity.Attachment;
import com.janani.taskmanagement.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AttachmentRepository extends JpaRepository<Attachment, Long> {

    List<Attachment> findByTaskOrderByUploadedAtAsc(Task task);
}
