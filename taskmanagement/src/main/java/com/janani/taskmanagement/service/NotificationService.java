package com.janani.taskmanagement.service;

import com.janani.taskmanagement.dto.NotificationResponse;
import com.janani.taskmanagement.entity.Notification;
import com.janani.taskmanagement.entity.User;
import com.janani.taskmanagement.repository.NotificationRepository;
import com.janani.taskmanagement.repository.UserRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(NotificationRepository notificationRepository,
                               UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    /**
     * Send a notification to a user, skipping duplicates (same recipient + message + taskId).
     */
    public void send(User recipient, String message, String type, Long relatedTaskId) {
        boolean exists = notificationRepository.existsByRecipientAndMessageAndRelatedTaskId(
                recipient, message, relatedTaskId);
        if (!exists) {
            Notification n = new Notification(recipient, message, type, relatedTaskId);
            notificationRepository.save(n);
        }
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getForUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
        return notificationRepository.findByRecipientOrderByCreatedAtDesc(user)
                .stream()
                .map(NotificationResponse::from)
                .collect(Collectors.toList());
    }

    public NotificationResponse markRead(Long notificationId, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
        Notification n = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found: " + notificationId));
        if (!n.getRecipient().getId().equals(user.getId())) {
            throw new com.janani.taskmanagement.exception.AccessDeniedException("Not your notification");
        }
        n.setRead(true);
        return NotificationResponse.from(notificationRepository.save(n));
    }

    public void markAllRead(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
        List<Notification> unread = notificationRepository.findByRecipientOrderByCreatedAtDesc(user)
                .stream()
                .filter(n -> !n.isRead())
                .collect(Collectors.toList());
        unread.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unread);
    }
}
