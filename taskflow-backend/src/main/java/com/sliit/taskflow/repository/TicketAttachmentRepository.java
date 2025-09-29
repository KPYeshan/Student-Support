package com.sliit.taskflow.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sliit.taskflow.entity.TicketAttachment;

@Repository
public interface TicketAttachmentRepository extends JpaRepository<TicketAttachment, String> {
    
    List<TicketAttachment> findByTicketIdOrderByCreatedAtDesc(String ticketId);
    
    List<TicketAttachment> findByUploadedByIdOrderByCreatedAtDesc(String uploadedById);
    
    @Query("SELECT COUNT(ta) FROM TicketAttachment ta WHERE ta.ticket.id = :ticketId")
    long countByTicketId(@Param("ticketId") String ticketId);
    
    @Query("SELECT SUM(ta.fileSize) FROM TicketAttachment ta WHERE ta.ticket.id = :ticketId")
    Long getTotalFileSizeByTicketId(@Param("ticketId") String ticketId);
}