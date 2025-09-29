package com.sliit.taskflow.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class TicketReplyDTO {
    
    private String id;
    
    @NotNull(message = "Ticket ID is required")
    private String ticketId;
    
    @NotNull(message = "Author ID is required")
    private String authorId;
    
    private UserDTO author;
    
    @NotBlank(message = "Message is required")
    private String message;
    
    private Boolean isInternal = false;
    
    private LocalDateTime createdAt;

    // Constructors
    public TicketReplyDTO() {}

    public TicketReplyDTO(String id, String ticketId, String authorId, String message, Boolean isInternal, LocalDateTime createdAt) {
        this.id = id;
        this.ticketId = ticketId;
        this.authorId = authorId;
        this.message = message;
        this.isInternal = isInternal;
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

    public String getAuthorId() {
        return authorId;
    }

    public void setAuthorId(String authorId) {
        this.authorId = authorId;
    }

    public UserDTO getAuthor() {
        return author;
    }

    public void setAuthor(UserDTO author) {
        this.author = author;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Boolean getIsInternal() {
        return isInternal;
    }

    public void setIsInternal(Boolean isInternal) {
        this.isInternal = isInternal;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}