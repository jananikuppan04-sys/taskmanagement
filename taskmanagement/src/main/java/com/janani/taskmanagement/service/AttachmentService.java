package com.janani.taskmanagement.service;

import com.janani.taskmanagement.dto.AttachmentResponse;
import com.janani.taskmanagement.entity.Attachment;
import com.janani.taskmanagement.entity.Task;
import com.janani.taskmanagement.entity.User;
import com.janani.taskmanagement.exception.AccessDeniedException;
import com.janani.taskmanagement.repository.AttachmentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class AttachmentService {

    @Value("${app.upload.dir}")
    private String uploadDir;

    private final AttachmentRepository attachmentRepository;
    private final TaskService taskService;
    private final NotificationService notificationService;

    public AttachmentService(AttachmentRepository attachmentRepository,
                             TaskService taskService,
                             NotificationService notificationService) {
        this.attachmentRepository = attachmentRepository;
        this.taskService = taskService;
        this.notificationService = notificationService;
    }

    private boolean canAccessTask(Task task, User user) {
        return taskService.isAdmin(user)
                || taskService.isCreator(task, user)
                || taskService.isAssignee(task, user);
    }

    public AttachmentResponse uploadFile(Long taskId, MultipartFile file, String actorEmail) {
        User actor = taskService.loadUser(actorEmail);
        Task task = taskService.loadTask(taskId);

        if (!canAccessTask(task, actor)) {
            throw new AccessDeniedException("You do not have access to this task");
        }

        try {
            // Ensure upload directory exists
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(uploadPath);

            String originalFilename = file.getOriginalFilename();
            String storedFilename = UUID.randomUUID().toString() + "_" +
                    (originalFilename != null ? originalFilename : "file");

            Path targetPath = uploadPath.resolve(storedFilename);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            Attachment attachment = new Attachment();
            attachment.setTask(task);
            attachment.setUploadedBy(actor);
            attachment.setOriginalFileName(originalFilename != null ? originalFilename : "file");
            attachment.setStoredFileName(storedFilename);
            attachment.setFileType(file.getContentType());
            attachment.setFileSize(file.getSize());
            attachment.setFilePath(targetPath.toString());

            Attachment saved = attachmentRepository.save(attachment);

            // Notify relevant participants
            if (!taskService.isCreator(task, actor)) {
                notificationService.send(task.getCreatedBy(),
                        actor.getEmail() + " uploaded a file to task: " + task.getTitle(),
                        "ATTACHMENT_UPLOADED", task.getId());
            }
            if (task.getAssignedTo() != null && !task.getAssignedTo().getId().equals(actor.getId())) {
                notificationService.send(task.getAssignedTo(),
                        actor.getEmail() + " uploaded a file to task: " + task.getTitle(),
                        "ATTACHMENT_UPLOADED", task.getId());
            }

            return AttachmentResponse.from(saved);

        } catch (IOException e) {
            throw new RuntimeException("Failed to store file: " + e.getMessage(), e);
        }
    }

    @Transactional(readOnly = true)
    public List<AttachmentResponse> listAttachments(Long taskId, String actorEmail) {
        User actor = taskService.loadUser(actorEmail);
        Task task = taskService.loadTask(taskId);

        if (!canAccessTask(task, actor)) {
            throw new AccessDeniedException("You do not have access to this task");
        }

        return attachmentRepository.findByTaskOrderByUploadedAtAsc(task)
                .stream()
                .map(AttachmentResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Object[] getDownloadResource(Long attachmentId, String actorEmail) {
        User actor = taskService.loadUser(actorEmail);
        Attachment attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new RuntimeException("Attachment not found: " + attachmentId));

        Task task = attachment.getTask();
        if (!canAccessTask(task, actor)) {
            throw new AccessDeniedException("You do not have access to this attachment");
        }

        try {
            Path filePath = Paths.get(attachment.getFilePath()).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists()) {
                throw new RuntimeException("File not found: " + attachment.getOriginalFileName());
            }
            return new Object[]{resource, attachment.getOriginalFileName(),
                    attachment.getFileType() != null ? attachment.getFileType() : "application/octet-stream"};
        } catch (MalformedURLException e) {
            throw new RuntimeException("Could not read file: " + e.getMessage(), e);
        }
    }

    public void deleteAttachment(Long attachmentId, String actorEmail) {
        User actor = taskService.loadUser(actorEmail);
        Attachment attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new RuntimeException("Attachment not found: " + attachmentId));

        Task task = attachment.getTask();
        boolean isUploader = attachment.getUploadedBy().getId().equals(actor.getId());

        if (!taskService.isAdmin(actor) && !taskService.isCreator(task, actor) && !isUploader) {
            throw new AccessDeniedException("You cannot delete this attachment");
        }

        // Delete file from disk
        try {
            Path filePath = Paths.get(attachment.getFilePath()).normalize();
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            // Log but continue — still remove DB record
        }

        attachmentRepository.delete(attachment);
    }
}
