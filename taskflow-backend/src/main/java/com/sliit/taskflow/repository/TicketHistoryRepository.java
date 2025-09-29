package com.sliit.taskflow.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sliit.taskflow.entity.TicketHistory;

@Repository
public interface TicketHistoryRepository extends JpaRepository<TicketHistory, String> {
    
    List<TicketHistory> findByTicketIdOrderByCreatedAtDesc(String ticketId);
    
    List<TicketHistory> findByPerformedByIdOrderByCreatedAtDesc(String performedById);
    
    List<TicketHistory> findByAction(String action);
    
    List<TicketHistory> findByActionOrderByCreatedAtDesc(String action);
    
    @Query("SELECT th FROM TicketHistory th WHERE th.performedBy.id = :performedById " +
           "ORDER BY th.createdAt DESC LIMIT 10")
    List<TicketHistory> findTop10ByPerformedByIdOrderByCreatedAtDesc(@Param("performedById") String performedById);
    
    List<TicketHistory> findAllByOrderByCreatedAtDesc();
    
    @Query("SELECT COUNT(th) FROM TicketHistory th WHERE th.ticket.id = :ticketId")
    long countByTicketId(@Param("ticketId") String ticketId);
    
    @Query("SELECT COUNT(th) FROM TicketHistory th WHERE th.performedBy.id = :performedById")
    long countByPerformedById(@Param("performedById") String performedById);
}