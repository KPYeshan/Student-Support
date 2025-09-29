package com.sliit.taskflow.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sliit.taskflow.dto.TicketReplyDTO;
import com.sliit.taskflow.entity.Role;
import com.sliit.taskflow.entity.Status;
import com.sliit.taskflow.entity.Ticket;
import com.sliit.taskflow.entity.TicketHistory;
import com.sliit.taskflow.entity.TicketReply;
import com.sliit.taskflow.entity.User;
import com.sliit.taskflow.repository.TicketHistoryRepository;
import com.sliit.taskflow.repository.TicketReplyRepository;
import com.sliit.taskflow.repository.TicketRepository;
import com.sliit.taskflow.repository.UserRepository;

@Service
@Transactional
public class TicketReplyService {

    @Autowired
    private TicketReplyRepository ticketReplyRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TicketHistoryRepository ticketHistoryRepository;

    @Autowired
    private UserService userService;

    public List<TicketReplyDTO> getRepliesByTicket(String ticketId) {
        return ticketReplyRepository.findByTicketIdOrderByCreatedAtAsc(ticketId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Optional<TicketReplyDTO> getReplyById(String id) {
        return ticketReplyRepository.findById(id)
                .map(this::convertToDTO);
    }

    public TicketReplyDTO createReply(TicketReplyDTO replyDTO, String currentUserId) {
        // Validate ticket exists
        Ticket ticket = ticketRepository.findById(replyDTO.getTicketId())
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        // Validate user exists
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        TicketReply reply = convertToEntity(replyDTO);
        reply.setTicket(ticket);
        reply.setAuthor(user);

        TicketReply savedReply = ticketReplyRepository.save(reply);

        // Create history entry
        String historyDetails = "Reply added by " + user.getFullName();
        createHistoryEntry(ticket, "reply_added", historyDetails, currentUserId);

        // Update ticket status if it's resolved and a reply is added
        if (ticket.getStatus() == Status.RESOLVED) {
            ticket.setStatus(Status.IN_PROGRESS);
            ticketRepository.save(ticket);
            createHistoryEntry(ticket, "reopened", "Ticket reopened due to new reply", currentUserId);
        }

        return convertToDTO(savedReply);
    }

    public TicketReplyDTO updateReply(String id, TicketReplyDTO replyDTO, String currentUserId) {
        TicketReply existingReply = ticketReplyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reply not found"));

        // Check if current user is the author of the reply or has admin/staff role
        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!existingReply.getAuthor().getId().equals(currentUserId) && 
            currentUser.getRole() == Role.STUDENT) {
            throw new RuntimeException("You can only edit your own replies");
        }

        if (replyDTO.getMessage() != null) {
            existingReply.setMessage(replyDTO.getMessage());
        }

        TicketReply updatedReply = ticketReplyRepository.save(existingReply);

        // Create history entry
        String historyDetails = "Reply updated by " + currentUser.getFullName();
        createHistoryEntry(existingReply.getTicket(), "reply_updated", historyDetails, currentUserId);

        return convertToDTO(updatedReply);
    }

    public void deleteReply(String id, String currentUserId) {
        TicketReply reply = ticketReplyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reply not found"));

        // Check if current user is the author of the reply or has admin/staff role
        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!reply.getAuthor().getId().equals(currentUserId) && 
            currentUser.getRole() == Role.STUDENT) {
            throw new RuntimeException("You can only delete your own replies");
        }

        ticketReplyRepository.delete(reply);

        // Create history entry
        String historyDetails = "Reply deleted by " + currentUser.getFullName();
        createHistoryEntry(reply.getTicket(), "reply_deleted", historyDetails, currentUserId);
    }

    public long getReplyCountByTicket(String ticketId) {
        return ticketReplyRepository.countByTicketId(ticketId);
    }

    public List<TicketReplyDTO> getRecentRepliesByUser(String userId, int limit) {
        return ticketReplyRepository.findTop10ByAuthorIdOrderByCreatedAtDesc(userId)
                .stream()
                .limit(limit)
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Utility methods
    private void createHistoryEntry(Ticket ticket, String action, String details, String performedById) {
        User performedBy = userRepository.findById(performedById)
                .orElseThrow(() -> new RuntimeException("User not found"));

        TicketHistory history = new TicketHistory(ticket, action, details, performedBy);
        ticketHistoryRepository.save(history);
    }

    // Conversion methods
    private TicketReplyDTO convertToDTO(TicketReply reply) {
        TicketReplyDTO dto = new TicketReplyDTO();
        dto.setId(reply.getId());
        dto.setTicketId(reply.getTicket().getId());
        dto.setAuthorId(reply.getAuthor().getId());
        dto.setMessage(reply.getMessage());
        dto.setIsInternal(reply.getIsInternal());
        dto.setCreatedAt(reply.getCreatedAt());

        // Convert related entities
        dto.setAuthor(userService.convertToDTO(reply.getAuthor()));

        return dto;
    }

    private TicketReply convertToEntity(TicketReplyDTO dto) {
        TicketReply reply = new TicketReply();
        reply.setId(dto.getId());
        reply.setMessage(dto.getMessage());
        reply.setIsInternal(dto.getIsInternal());
        return reply;
    }
}