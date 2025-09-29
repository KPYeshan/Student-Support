package com.sliit.taskflow.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.sliit.taskflow.entity.Category;
import com.sliit.taskflow.entity.Priority;
import com.sliit.taskflow.entity.Status;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class TicketDTO {
    
    private String id;
    private String ticketNumber;
    
    @NotBlank(message = "Subject is required")
    private String subject;
    
    @NotBlank(message = "Description is required")
    private String description;
    
    @NotNull(message = "Category is required")
    private Category category;
    
    private Priority priority = Priority.MEDIUM;
    private Status status = Status.OPEN;
    
    private String studentId;
    private UserDTO student;
    
    private String assigneeId;
    private UserDTO assignee;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime resolvedAt;
    
    private Integer rating;
    private String feedback;
    
    // Related data
    private List<TicketReplyDTO> replies;
    private List<TicketAttachmentDTO> attachments;
    private List<TicketHistoryDTO> history;

    // Constructors
    public TicketDTO() {}

    public TicketDTO(String id, String ticketNumber, String subject, String description, Category category, Priority priority, Status status) {
        this.id = id;
        this.ticketNumber = ticketNumber;
        this.subject = subject;
        this.description = description;
        this.category = category;
        this.priority = priority;
        this.status = status;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTicketNumber() {
        return ticketNumber;
    }

    public void setTicketNumber(String ticketNumber) {
        this.ticketNumber = ticketNumber;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public UserDTO getStudent() {
        return student;
    }

    public void setStudent(UserDTO student) {
        this.student = student;
    }

    public String getAssigneeId() {
        return assigneeId;
    }

    public void setAssigneeId(String assigneeId) {
        this.assigneeId = assigneeId;
    }

    public UserDTO getAssignee() {
        return assignee;
    }

    public void setAssignee(UserDTO assignee) {
        this.assignee = assignee;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public List<TicketReplyDTO> getReplies() {
        return replies;
    }

    public void setReplies(List<TicketReplyDTO> replies) {
        this.replies = replies;
    }

    public List<TicketAttachmentDTO> getAttachments() {
        return attachments;
    }

    public void setAttachments(List<TicketAttachmentDTO> attachments) {
        this.attachments = attachments;
    }

    public List<TicketHistoryDTO> getHistory() {
        return history;
    }

    public void setHistory(List<TicketHistoryDTO> history) {
        this.history = history;
    }
}