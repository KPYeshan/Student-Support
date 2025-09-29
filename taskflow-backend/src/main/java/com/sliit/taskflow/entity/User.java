package com.sliit.taskflow.entity;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "users")
@EntityListeners(AuditingEntityListener.class)
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @NotBlank
    @Column(name = "user_id", unique = true, nullable = false)
    private String userId; // Student/Staff ID like IT24100001

    @Email
    @NotBlank
    @Column(unique = true, nullable = false)
    private String email;

    @NotBlank
    @Column(nullable = false)
    private String password;

    @NotBlank
    @Column(name = "first_name", nullable = false)
    private String firstName;

    @NotBlank
    @Column(name = "last_name", nullable = false)
    private String lastName;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    // One-to-many relationships
    @OneToMany(mappedBy = "student", fetch = FetchType.LAZY)
    private List<Ticket> submittedTickets;

    @OneToMany(mappedBy = "assignee", fetch = FetchType.LAZY)
    private List<Ticket> assignedTickets;

    @OneToMany(mappedBy = "author", fetch = FetchType.LAZY)
    private List<TicketReply> ticketReplies;

    @OneToMany(mappedBy = "uploadedBy", fetch = FetchType.LAZY)
    private List<TicketAttachment> ticketAttachments;

    @OneToMany(mappedBy = "performedBy", fetch = FetchType.LAZY)
    private List<TicketHistory> ticketHistory;

    // Constructors
    public User() {}

    public User(String userId, String email, String password, String firstName, String lastName, Role role) {
        this.userId = userId;
        this.email = email;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.role = role;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getLastLogin() {
        return lastLogin;
    }

    public void setLastLogin(LocalDateTime lastLogin) {
        this.lastLogin = lastLogin;
    }

    public List<Ticket> getSubmittedTickets() {
        return submittedTickets;
    }

    public void setSubmittedTickets(List<Ticket> submittedTickets) {
        this.submittedTickets = submittedTickets;
    }

    public List<Ticket> getAssignedTickets() {
        return assignedTickets;
    }

    public void setAssignedTickets(List<Ticket> assignedTickets) {
        this.assignedTickets = assignedTickets;
    }

    public List<TicketReply> getTicketReplies() {
        return ticketReplies;
    }

    public void setTicketReplies(List<TicketReply> ticketReplies) {
        this.ticketReplies = ticketReplies;
    }

    public List<TicketAttachment> getTicketAttachments() {
        return ticketAttachments;
    }

    public void setTicketAttachments(List<TicketAttachment> ticketAttachments) {
        this.ticketAttachments = ticketAttachments;
    }

    public List<TicketHistory> getTicketHistory() {
        return ticketHistory;
    }

    public void setTicketHistory(List<TicketHistory> ticketHistory) {
        this.ticketHistory = ticketHistory;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }
}