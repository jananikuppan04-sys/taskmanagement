package com.janani.taskmanagement.dto;

import com.janani.taskmanagement.entity.Attachment;

import java.time.LocalDateTime;

public class AttachmentResponse {

    private Long id;
    private Long taskId;
    private UserSummary uploadedBy;
    private String originalFileName;
    private String fileType;
    private Long fileSize;
    private LocalDateTime uploadedAt;
    // filePath is intentionally NOT included

    public AttachmentResponse() {}

    public static AttachmentResponse from(Attachment attachment) {
        AttachmentResponse dto = new AttachmentResponse();
        dto.id = attachment.getId();
        dto.taskId = attachment.getTask().getId();
        dto.uploadedBy = UserSummary.from(attachment.getUploadedBy());
        dto.originalFileName = attachment.getOriginalFileName();
        dto.fileType = attachment.getFileType();
        dto.fileSize = attachment.getFileSize();
        dto.uploadedAt = attachment.getUploadedAt();
        return dto;
    }

    public Long getId() { return id; }
    public Long getTaskId() { return taskId; }
    public UserSummary getUploadedBy() { return uploadedBy; }
    public String getOriginalFileName() { return originalFileName; }
    public String getFileType() { return fileType; }
    public Long getFileSize() { return fileSize; }
    public LocalDateTime getUploadedAt() { return uploadedAt; }

    public void setId(Long id) { this.id = id; }
    public void setTaskId(Long taskId) { this.taskId = taskId; }
    public void setUploadedBy(UserSummary uploadedBy) { this.uploadedBy = uploadedBy; }
    public void setOriginalFileName(String originalFileName) { this.originalFileName = originalFileName; }
    public void setFileType(String fileType) { this.fileType = fileType; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }
    public void setUploadedAt(LocalDateTime uploadedAt) { this.uploadedAt = uploadedAt; }
}
