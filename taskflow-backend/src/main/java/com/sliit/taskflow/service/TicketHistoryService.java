package com.sliit.taskflow.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sliit.taskflow.dto.TicketHistoryDTO;
import com.sliit.taskflow.entity.Ticket;
import com.sliit.taskflow.entity.TicketHistory;
import com.sliit.taskflow.entity.User;
import com.sliit.taskflow.repository.TicketHistoryRepository;
import com.sliit.taskflow.repository.TicketRepository;
import com.sliit.taskflow.repository.UserRepository;

@Service
@Transactional
public class TicketHistoryService {

    @Autowired
    private TicketHistoryRepository ticketHistoryRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    public List<TicketHistoryDTO> getHistoryByTicket(String ticketId) {
        return ticketHistoryRepository.findByTicketIdOrderByCreatedAtDesc(ticketId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Optional<TicketHistoryDTO> getHistoryById(String id) {
        return ticketHistoryRepository.findById(id)
                .map(this::convertToDTO);
    }

    public List<TicketHistoryDTO> getHistoryByUser(String userId) {
        return ticketHistoryRepository.findByPerformedByIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<TicketHistoryDTO> getHistoryByAction(String action) {
        return ticketHistoryRepository.findByActionOrderByCreatedAtDesc(action)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public TicketHistoryDTO createHistoryEntry(String ticketId, String action, String details, String performedById) {
        // Validate ticket exists
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        // Validate user exists
        User performedBy = userRepository.findById(performedById)
                .orElseThrow(() -> new RuntimeException("User not found"));

        TicketHistory history = new TicketHistory(ticket, action, details, performedBy);
        TicketHistory savedHistory = ticketHistoryRepository.save(history);

        return convertToDTO(savedHistory);
    }

    public long getHistoryCountByTicket(String ticketId) {
        return ticketHistoryRepository.countByTicketId(ticketId);
    }

    public List<TicketHistoryDTO> getRecentHistoryByUser(String userId, int limit) {
        return ticketHistoryRepository.findTop10ByPerformedByIdOrderByCreatedAtDesc(userId)
                .stream()
                .limit(limit)
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<TicketHistoryDTO> getActivitySummary(int limit) {
        return ticketHistoryRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .limit(limit)
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Conversion methods
    private TicketHistoryDTO convertToDTO(TicketHistory history) {
        TicketHistoryDTO dto = new TicketHistoryDTO();
        dto.setId(history.getId());
        dto.setTicketId(history.getTicket().getId());
        dto.setAction(history.getAction());
        dto.setDetails(history.getDetails());
        dto.setCreatedAt(history.getCreatedAt());
        dto.setPerformedById(history.getPerformedBy().getId());

        // Convert related entities
        dto.setPerformedBy(userService.convertToDTO(history.getPerformedBy()));

        return dto;
    }
}