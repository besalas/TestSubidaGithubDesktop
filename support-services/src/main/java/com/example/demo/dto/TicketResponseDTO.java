package com.example.demo.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TicketResponseDTO {
    private Long id;
    private String customerEmail;
    private Long productId;
    private String issueType;
    private String description;
    private String status;
    private LocalDateTime createdAt;
}