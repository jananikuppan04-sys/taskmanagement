package com.janani.taskmanagement.repository;

import com.janani.taskmanagement.entity.Notification;
import com.janani.taskmanagement.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByRecipientOrderByCreatedAtDesc(User recipient);

    boolean existsByRecipientAndMessageAndRelatedTaskId(User recipient, String message, Long relatedTaskId);
}
