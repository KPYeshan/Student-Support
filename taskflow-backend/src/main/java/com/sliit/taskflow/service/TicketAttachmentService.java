package com.sliit.taskflow.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.sliit.taskflow.dto.TicketAttachmentDTO;
import com.sliit.taskflow.entity.Role;
import com.sliit.taskflow.entity.Ticket;
import com.sliit.taskflow.entity.TicketAttachment;
import com.sliit.taskflow.entity.User;
import com.sliit.taskflow.repository.TicketAttachmentRepository;
import com.sliit.taskflow.repository.TicketRepository;
import com.sliit.taskflow.repository.UserRepository;

@Service
@Transactional
public class TicketAttachmentService {

    @Autowired
    private TicketAttachmentRepository ticketAttachmentRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    public List<TicketAttachmentDTO> getAttachmentsByTicket(String ticketId) {
        return ticketAttachmentRepository.findByTicketIdOrderByCreatedAtDesc(ticketId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Optional<TicketAttachmentDTO> getAttachmentById(String id) {
        return ticketAttachmentRepository.findById(id)
                .map(this::convertToDTO);
    }

    public List<TicketAttachmentDTO> getAttachmentsByUser(String userId) {
        return ticketAttachmentRepository.findByUploadedByIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public TicketAttachmentDTO uploadAttachment(String ticketId, MultipartFile file, String currentUserId) throws IOException {
        // Validate ticket exists
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        // Validate user exists
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Validate file
        if (file.isEmpty()) {
            throw new RuntimeException("File is empty");
        }

        // Check file size (limit to 10MB)
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new RuntimeException("File size exceeds 10MB limit");
        }

        // Check file type (allow common types)
        String contentType = file.getContentType();
        if (contentType == null || !isAllowedFileType(contentType)) {
            throw new RuntimeException("File type not allowed");
        }

        // Create upload directory if it doesn't exist
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Generate unique filename
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            throw new RuntimeException("Invalid filename");
        }
        
        String fileExtension = "";
        int lastDotIndex = originalFilename.lastIndexOf(".");
        if (lastDotIndex > 0) {
            fileExtension = originalFilename.substring(lastDotIndex);
        }
        
        String uniqueFilename = UUID.randomUUID().toString() + fileExtension;
        Path filePath = uploadPath.resolve(uniqueFilename);

        // Save file to disk
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        TicketAttachment attachment = new TicketAttachment();
        attachment.setTicket(ticket);
        attachment.setUploadedBy(user);
        attachment.setFileName(originalFilename);
        attachment.setFilePath(filePath.toString());
        attachment.setFileSize(Math.toIntExact(file.getSize()));
        attachment.setMimeType(contentType);

        TicketAttachment savedAttachment = ticketAttachmentRepository.save(attachment);

        return convertToDTO(savedAttachment);
    }

    public byte[] downloadAttachment(String id, String currentUserId) throws IOException {
        TicketAttachment attachment = ticketAttachmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Attachment not found"));

        // Check if user has access to this attachment (basic authorization)
        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Students can only access attachments from their own tickets
        if (currentUser.getRole() == Role.STUDENT) {
            if (!attachment.getTicket().getStudent().getId().equals(currentUserId)) {
                throw new RuntimeException("Access denied");
            }
        }

        Path filePath = Paths.get(attachment.getFilePath());
        if (!Files.exists(filePath)) {
            throw new RuntimeException("File not found on disk");
        }

        return Files.readAllBytes(filePath);
    }

    public void deleteAttachment(String id, String currentUserId) throws IOException {
        TicketAttachment attachment = ticketAttachmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Attachment not found"));

        // Check if current user is the uploader or has admin/staff role
        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!attachment.getUploadedBy().getId().equals(currentUserId) && 
            currentUser.getRole() == Role.STUDENT) {
            throw new RuntimeException("You can only delete your own attachments");
        }

        // Delete file from disk
        Path filePath = Paths.get(attachment.getFilePath());
        if (Files.exists(filePath)) {
            Files.delete(filePath);
        }

        ticketAttachmentRepository.delete(attachment);
    }

    public long getAttachmentCountByTicket(String ticketId) {
        return ticketAttachmentRepository.countByTicketId(ticketId);
    }

    public long getTotalSizeByTicket(String ticketId) {
        Long totalSize = ticketAttachmentRepository.getTotalFileSizeByTicketId(ticketId);
        return totalSize != null ? totalSize : 0L;
    }

    // Utility methods
    private boolean isAllowedFileType(String contentType) {
        return contentType.equals("application/pdf") ||
               contentType.equals("application/msword") ||
               contentType.equals("application/vnd.openxmlformats-officedocument.wordprocessingml.document") ||
               contentType.equals("application/vnd.ms-excel") ||
               contentType.equals("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet") ||
               contentType.equals("text/plain") ||
               contentType.equals("text/csv") ||
               contentType.startsWith("image/") ||
               contentType.equals("application/zip") ||
               contentType.equals("application/x-zip-compressed");
    }

    // Conversion methods
    private TicketAttachmentDTO convertToDTO(TicketAttachment attachment) {
        TicketAttachmentDTO dto = new TicketAttachmentDTO();
        dto.setId(attachment.getId());
        dto.setTicketId(attachment.getTicket().getId());
        dto.setUploadedById(attachment.getUploadedBy().getId());
        dto.setFileName(attachment.getFileName());
        dto.setFilePath(attachment.getFilePath());
        dto.setFileSize(attachment.getFileSize());
        dto.setMimeType(attachment.getMimeType());
        dto.setCreatedAt(attachment.getCreatedAt());

        // Convert related entities
        dto.setUploadedBy(userService.convertToDTO(attachment.getUploadedBy()));

        return dto;
    }
}