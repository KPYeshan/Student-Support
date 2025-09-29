package com.sliit.taskflow.service;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sliit.taskflow.dto.TicketDTO;
import com.sliit.taskflow.entity.Category;
import com.sliit.taskflow.entity.Priority;
import com.sliit.taskflow.entity.Role;
import com.sliit.taskflow.entity.Status;
import com.sliit.taskflow.entity.Ticket;
import com.sliit.taskflow.entity.TicketHistory;
import com.sliit.taskflow.entity.User;
import com.sliit.taskflow.repository.TicketHistoryRepository;
import com.sliit.taskflow.repository.TicketRepository;
import com.sliit.taskflow.repository.UserRepository;

@Service
@Transactional
public class TicketService {

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TicketHistoryRepository ticketHistoryRepository;

    @Autowired
    private UserService userService;

    public List<TicketDTO> getAllTickets() {
        return ticketRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<TicketDTO> getTicketsWithFilters(String status, String category, String priority, String assigneeId, String studentId) {
        Status statusEnum = status != null ? Status.fromValue(status) : null;
        Category categoryEnum = category != null ? Category.fromValue(category) : null;
        Priority priorityEnum = priority != null ? Priority.fromValue(priority) : null;

        return ticketRepository.findTicketsWithFilters(statusEnum, categoryEnum, priorityEnum, assigneeId, studentId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Optional<TicketDTO> getTicketById(String id) {
        return ticketRepository.findById(id)
                .map(this::convertToDTO);
    }

    public Optional<TicketDTO> getTicketByNumber(String ticketNumber) {
        return ticketRepository.findByTicketNumber(ticketNumber)
                .map(this::convertToDTO);
    }

    public List<TicketDTO> getTicketsByStudent(String studentId) {
        return ticketRepository.findByStudentIdOrderByCreatedAtDesc(studentId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<TicketDTO> getTicketsByAssignee(String assigneeId) {
        return ticketRepository.findByAssigneeIdOrderByCreatedAtDesc(assigneeId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public TicketDTO createTicket(TicketDTO ticketDTO, String currentUserId) {
        // Validate student exists and is a student
        User student = userRepository.findById(ticketDTO.getStudentId())
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        if (student.getRole() != Role.STUDENT) {
            throw new RuntimeException("Only students can be assigned as ticket creators");
        }

        Ticket ticket = convertToEntity(ticketDTO);
        ticket.setStudent(student);
        ticket.setTicketNumber(generateTicketNumber());
        
        // Set defaults
        if (ticket.getPriority() == null) {
            ticket.setPriority(Priority.MEDIUM);
        }
        if (ticket.getStatus() == null) {
            ticket.setStatus(Status.OPEN);
        }

        Ticket savedTicket = ticketRepository.save(ticket);

        // Create history entry
        createHistoryEntry(savedTicket, "created", "Ticket created", currentUserId);

        return convertToDTO(savedTicket);
    }

    public TicketDTO updateTicket(String id, TicketDTO ticketDTO, String currentUserId) {
        Ticket existingTicket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        String historyDetails = "";
        
        // Track changes for history
        if (ticketDTO.getSubject() != null && !ticketDTO.getSubject().equals(existingTicket.getSubject())) {
            historyDetails += "Subject changed from '" + existingTicket.getSubject() + "' to '" + ticketDTO.getSubject() + "'; ";
            existingTicket.setSubject(ticketDTO.getSubject());
        }
        
        if (ticketDTO.getDescription() != null && !ticketDTO.getDescription().equals(existingTicket.getDescription())) {
            existingTicket.setDescription(ticketDTO.getDescription());
        }
        
        if (ticketDTO.getCategory() != null && !ticketDTO.getCategory().equals(existingTicket.getCategory())) {
            historyDetails += "Category changed from '" + existingTicket.getCategory() + "' to '" + ticketDTO.getCategory() + "'; ";
            existingTicket.setCategory(ticketDTO.getCategory());
        }
        
        if (ticketDTO.getPriority() != null && !ticketDTO.getPriority().equals(existingTicket.getPriority())) {
            historyDetails += "Priority changed from '" + existingTicket.getPriority() + "' to '" + ticketDTO.getPriority() + "'; ";
            existingTicket.setPriority(ticketDTO.getPriority());
        }
        
        if (ticketDTO.getStatus() != null && !ticketDTO.getStatus().equals(existingTicket.getStatus())) {
            historyDetails += "Status changed from '" + existingTicket.getStatus() + "' to '" + ticketDTO.getStatus() + "'; ";
            existingTicket.setStatus(ticketDTO.getStatus());
            
            // Set resolved time if status is resolved
            if (ticketDTO.getStatus() == Status.RESOLVED) {
                existingTicket.setResolvedAt(LocalDateTime.now());
            }
        }
        
        if (ticketDTO.getAssigneeId() != null) {
            User assignee = userRepository.findById(ticketDTO.getAssigneeId())
                    .orElseThrow(() -> new RuntimeException("Assignee not found"));
            
            String oldAssignee = existingTicket.getAssignee() != null ? existingTicket.getAssignee().getFullName() : "Unassigned";
            historyDetails += "Assigned from '" + oldAssignee + "' to '" + assignee.getFullName() + "'; ";
            existingTicket.setAssignee(assignee);
        }

        if (ticketDTO.getRating() != null) {
            existingTicket.setRating(ticketDTO.getRating());
        }
        
        if (ticketDTO.getFeedback() != null) {
            existingTicket.setFeedback(ticketDTO.getFeedback());
        }

        Ticket updatedTicket = ticketRepository.save(existingTicket);

        // Create history entry if there were changes
        if (!historyDetails.isEmpty()) {
            createHistoryEntry(updatedTicket, "updated", historyDetails.trim(), currentUserId);
        }

        return convertToDTO(updatedTicket);
    }

    public TicketDTO assignTicket(String ticketId, String assigneeId, String currentUserId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        User assignee = userRepository.findById(assigneeId)
                .orElseThrow(() -> new RuntimeException("Assignee not found"));

        String oldAssignee = ticket.getAssignee() != null ? ticket.getAssignee().getFullName() : "Unassigned";
        ticket.setAssignee(assignee);
        
        if (ticket.getStatus() == Status.OPEN) {
            ticket.setStatus(Status.IN_PROGRESS);
        }

        Ticket updatedTicket = ticketRepository.save(ticket);

        // Create history entry
        String details = "Assigned from '" + oldAssignee + "' to '" + assignee.getFullName() + "'";
        createHistoryEntry(updatedTicket, "assigned", details, currentUserId);

        return convertToDTO(updatedTicket);
    }

    public TicketDTO resolveTicket(String ticketId, String resolution, String currentUserId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        ticket.setStatus(Status.RESOLVED);
        ticket.setResolvedAt(LocalDateTime.now());

        Ticket updatedTicket = ticketRepository.save(ticket);

        // Create history entry
        createHistoryEntry(updatedTicket, "resolved", "Ticket resolved: " + resolution, currentUserId);

        return convertToDTO(updatedTicket);
    }

    public void deleteTicket(String id) {
        if (!ticketRepository.existsById(id)) {
            throw new RuntimeException("Ticket not found");
        }
        ticketRepository.deleteById(id);
    }

    // Utility methods
    private String generateTicketNumber() {
        String prefix = "HD-" + Year.now().getValue() + "-";
        Integer maxNumber = ticketRepository.findMaxTicketNumberForPrefix(prefix + "%");
        int nextNumber = maxNumber != null ? maxNumber + 1 : 1;
        return prefix + String.format("%03d", nextNumber);
    }

    private void createHistoryEntry(Ticket ticket, String action, String details, String performedById) {
        User performedBy = userRepository.findById(performedById)
                .orElseThrow(() -> new RuntimeException("User not found"));

        TicketHistory history = new TicketHistory(ticket, action, details, performedBy);
        ticketHistoryRepository.save(history);
    }

    // Conversion methods
    private TicketDTO convertToDTO(Ticket ticket) {
        TicketDTO dto = new TicketDTO();
        dto.setId(ticket.getId());
        dto.setTicketNumber(ticket.getTicketNumber());
        dto.setSubject(ticket.getSubject());
        dto.setDescription(ticket.getDescription());
        dto.setCategory(ticket.getCategory());
        dto.setPriority(ticket.getPriority());
        dto.setStatus(ticket.getStatus());
        dto.setCreatedAt(ticket.getCreatedAt());
        dto.setUpdatedAt(ticket.getUpdatedAt());
        dto.setResolvedAt(ticket.getResolvedAt());
        dto.setRating(ticket.getRating());
        dto.setFeedback(ticket.getFeedback());

        // Convert related entities
        if (ticket.getStudent() != null) {
            dto.setStudent(userService.convertToDTO(ticket.getStudent()));
            dto.setStudentId(ticket.getStudent().getId());
        }
        if (ticket.getAssignee() != null) {
            dto.setAssignee(userService.convertToDTO(ticket.getAssignee()));
            dto.setAssigneeId(ticket.getAssignee().getId());
        }

        return dto;
    }

    private Ticket convertToEntity(TicketDTO dto) {
        Ticket ticket = new Ticket();
        ticket.setId(dto.getId());
        ticket.setTicketNumber(dto.getTicketNumber());
        ticket.setSubject(dto.getSubject());
        ticket.setDescription(dto.getDescription());
        ticket.setCategory(dto.getCategory());
        ticket.setPriority(dto.getPriority());
        ticket.setStatus(dto.getStatus());
        ticket.setRating(dto.getRating());
        ticket.setFeedback(dto.getFeedback());
        return ticket;
    }
}