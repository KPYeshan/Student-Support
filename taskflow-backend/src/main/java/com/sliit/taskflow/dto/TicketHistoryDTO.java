package com.sliit.taskflow.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class TicketHistoryDTO {
    
    private String id;
    
    @NotNull(message = "Ticket ID is required")
    private String ticketId;
    
    @NotBlank(message = "Action is required")
    private String action;
    
    private String details;
    
    @NotNull(message = "Performed by ID is required")
    private String performedById;
    
    private UserDTO performedBy;
    
    private LocalDateTime createdAt;

    // Constructors
    public TicketHistoryDTO() {}

    public TicketHistoryDTO(String id, String ticketId, String action, String details, String performedById, LocalDateTime createdAt) {
        this.id = id;
        this.ticketId = ticketId;
        this.action = action;
        this.details = details;
        this.performedById = performedById;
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

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public String getPerformedById() {
        return performedById;
    }

    public void setPerformedById(String performedById) {
        this.performedById = performedById;
    }

    public UserDTO getPerformedBy() {
        return performedBy;
    }

    public void setPerformedBy(UserDTO performedBy) {
        this.performedBy = performedBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}