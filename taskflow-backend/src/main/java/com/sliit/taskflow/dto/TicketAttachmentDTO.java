package com.sliit.taskflow.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class TicketAttachmentDTO {
    
    private String id;
    
    @NotNull(message = "Ticket ID is required")
    private String ticketId;
    
    @NotBlank(message = "File name is required")
    private String fileName;
    
    private String filePath;
    
    @NotNull(message = "File size is required")
    private Integer fileSize;
    
    @NotBlank(message = "MIME type is required")
    private String mimeType;
    
    @NotNull(message = "Uploaded by ID is required")
    private String uploadedById;
    
    private UserDTO uploadedBy;
    
    private LocalDateTime createdAt;

    // Constructors
    public TicketAttachmentDTO() {}

    public TicketAttachmentDTO(String id, String ticketId, String fileName, String filePath, Integer fileSize, String mimeType, String uploadedById, LocalDateTime createdAt) {
        this.id = id;
        this.ticketId = ticketId;
        this.fileName = fileName;
        this.filePath = filePath;
        this.fileSize = fileSize;
        this.mimeType = mimeType;
        this.uploadedById = uploadedById;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTicketId() {
        return ticketId;
    }

    public void setTicketId(String ticketId) {
        this.ticketId = ticketId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public Integer getFileSize() {
        return fileSize;
    }

    public void setFileSize(Integer fileSize) {
        this.fileSize = fileSize;
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }

    public String getUploadedById() {
        return uploadedById;
    }

    public void setUploadedById(String uploadedById) {
        this.uploadedById = uploadedById;
    }

    public UserDTO getUploadedBy() {
        return uploadedBy;
    }

    public void setUploadedBy(UserDTO uploadedBy) {
        this.uploadedBy = uploadedBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}