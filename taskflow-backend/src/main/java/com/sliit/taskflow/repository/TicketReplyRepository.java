package com.sliit.taskflow.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sliit.taskflow.entity.TicketReply;

@Repository
public interface TicketReplyRepository extends JpaRepository<TicketReply, String> {
    
    List<TicketReply> findByTicketIdOrderByCreatedAtAsc(String ticketId);
    
    List<TicketReply> findByAuthorIdOrderByCreatedAtDesc(String authorId);
    
    @Query("SELECT tr FROM TicketReply tr WHERE tr.ticket.id = :ticketId AND " +
           "(:includeInternal = true OR tr.isInternal = false) " +
           "ORDER BY tr.createdAt ASC")
    List<TicketReply> findByTicketIdWithVisibility(@Param("ticketId") String ticketId, 
                                                  @Param("includeInternal") boolean includeInternal);
    
    @Query("SELECT COUNT(tr) FROM TicketReply tr WHERE tr.ticket.id = :ticketId")
    long countByTicketId(@Param("ticketId") String ticketId);
    
    @Query("SELECT COUNT(tr) FROM TicketReply tr WHERE tr.author.id = :authorId")
    long countByAuthorId(@Param("authorId") String authorId);
    
    @Query("SELECT tr FROM TicketReply tr WHERE tr.author.id = :authorId " +
           "ORDER BY tr.createdAt DESC LIMIT 10")
    List<TicketReply> findTop10ByAuthorIdOrderByCreatedAtDesc(@Param("authorId") String authorId);
}