package com.sliit.taskflow.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sliit.taskflow.dto.TicketDTO;
import com.sliit.taskflow.service.TicketService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tickets")
@CrossOrigin(origins = "*")
public class TicketController {

    @Autowired
    private TicketService ticketService;

    @GetMapping
    public ResponseEntity<List<TicketDTO>> getAllTickets(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String assigneeId,
            @RequestParam(required = false) String studentId) {
        
        List<TicketDTO> tickets;
        if (status != null || category != null || priority != null || assigneeId != null || studentId != null) {
            tickets = ticketService.getTicketsWithFilters(status, category, priority, assigneeId, studentId);
        } else {
            tickets = ticketService.getAllTickets();
        }
        return ResponseEntity.ok(tickets);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketDTO> getTicketById(@PathVariable String id) {
        Optional<TicketDTO> ticket = ticketService.getTicketById(id);
        return ticket.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/number/{ticketNumber}")
    public ResponseEntity<TicketDTO> getTicketByNumber(@PathVariable String ticketNumber) {
        Optional<TicketDTO> ticket = ticketService.getTicketByNumber(ticketNumber);
        return ticket.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<TicketDTO>> getTicketsByStudent(@PathVariable String studentId) {
        List<TicketDTO> tickets = ticketService.getTicketsByStudent(studentId);
        return ResponseEntity.ok(tickets);
    }

    @GetMapping("/assignee/{assigneeId}")
    public ResponseEntity<List<TicketDTO>> getTicketsByAssignee(@PathVariable String assigneeId) {
        List<TicketDTO> tickets = ticketService.getTicketsByAssignee(assigneeId);
        return ResponseEntity.ok(tickets);
    }

    @PostMapping
    public ResponseEntity<TicketDTO> createTicket(@Valid @RequestBody TicketDTO ticketDTO, 
                                                @RequestHeader("X-User-Id") String currentUserId) {
        try {
            TicketDTO createdTicket = ticketService.createTicket(ticketDTO, currentUserId);
            return ResponseEntity.ok(createdTicket);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<TicketDTO> updateTicket(@PathVariable String id, 
                                                @Valid @RequestBody TicketDTO ticketDTO,
                                                @RequestHeader("X-User-Id") String currentUserId) {
        try {
            TicketDTO updatedTicket = ticketService.updateTicket(id, ticketDTO, currentUserId);
            return ResponseEntity.ok(updatedTicket);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/{id}/assign")
    public ResponseEntity<TicketDTO> assignTicket(@PathVariable String id, 
                                                @RequestBody AssignTicketRequest request,
                                                @RequestHeader("X-User-Id") String currentUserId) {
        try {
            TicketDTO updatedTicket = ticketService.assignTicket(id, request.getAssigneeId(), currentUserId);
            return ResponseEntity.ok(updatedTicket);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/{id}/resolve")
    public ResponseEntity<TicketDTO> resolveTicket(@PathVariable String id, 
                                                 @RequestBody ResolveTicketRequest request,
                                                 @RequestHeader("X-User-Id") String currentUserId) {
        try {
            TicketDTO updatedTicket = ticketService.resolveTicket(id, request.getResolution(), currentUserId);
            return ResponseEntity.ok(updatedTicket);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTicket(@PathVariable String id) {
        try {
            ticketService.deleteTicket(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Helper classes
    public static class AssignTicketRequest {
        private String assigneeId;

        public String getAssigneeId() {
            return assigneeId;
        }

        public void setAssigneeId(String assigneeId) {
            this.assigneeId = assigneeId;
        }
    }

    public static class ResolveTicketRequest {
        private String resolution;

        public String getResolution() {
            return resolution;
        }

        public void setResolution(String resolution) {
            this.resolution = resolution;
        }
    }
}