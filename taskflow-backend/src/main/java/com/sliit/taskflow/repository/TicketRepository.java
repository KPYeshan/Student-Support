package com.sliit.taskflow.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sliit.taskflow.entity.Category;
import com.sliit.taskflow.entity.Priority;
import com.sliit.taskflow.entity.Status;
import com.sliit.taskflow.entity.Ticket;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, String>, JpaSpecificationExecutor<Ticket> {
    
    Optional<Ticket> findByTicketNumber(String ticketNumber);
    
    List<Ticket> findByStudentId(String studentId);
    
    List<Ticket> findByAssigneeId(String assigneeId);
    
    List<Ticket> findByStatus(Status status);
    
    List<Ticket> findByCategory(Category category);
    
    List<Ticket> findByPriority(Priority priority);
    
    List<Ticket> findByStudentIdOrderByCreatedAtDesc(String studentId);
    
    List<Ticket> findByAssigneeIdOrderByCreatedAtDesc(String assigneeId);
    
    @Query("SELECT t FROM Ticket t WHERE " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:category IS NULL OR t.category = :category) AND " +
           "(:priority IS NULL OR t.priority = :priority) AND " +
           "(:assigneeId IS NULL OR t.assignee.id = :assigneeId) AND " +
           "(:studentId IS NULL OR t.student.id = :studentId) " +
           "ORDER BY t.createdAt DESC")
    List<Ticket> findTicketsWithFilters(@Param("status") Status status,
                                       @Param("category") Category category,
                                       @Param("priority") Priority priority,
                                       @Param("assigneeId") String assigneeId,
                                       @Param("studentId") String studentId);
    
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.student.id = :studentId")
    long countByStudentId(@Param("studentId") String studentId);
    
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.assignee.id = :assigneeId")
    long countByAssigneeId(@Param("assigneeId") String assigneeId);
    
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.status = :status")
    long countByStatus(@Param("status") Status status);
    
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.student.id = :studentId AND t.status = :status")
    long countByStudentIdAndStatus(@Param("studentId") String studentId, @Param("status") Status status);
    
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.assignee.id = :assigneeId AND t.status = :status")
    long countByAssigneeIdAndStatus(@Param("assigneeId") String assigneeId, @Param("status") Status status);
    
    @Query("SELECT t FROM Ticket t WHERE t.createdAt BETWEEN :startDate AND :endDate")
    List<Ticket> findTicketsCreatedBetween(@Param("startDate") LocalDateTime startDate, 
                                         @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT MAX(CAST(SUBSTRING(t.ticketNumber, LENGTH(t.ticketNumber) - 2, 3) AS integer)) " +
           "FROM Ticket t WHERE t.ticketNumber LIKE :prefix")
    Integer findMaxTicketNumberForPrefix(@Param("prefix") String prefix);
}