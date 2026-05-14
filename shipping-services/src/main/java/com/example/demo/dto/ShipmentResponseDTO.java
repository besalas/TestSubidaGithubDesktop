package com.example.demo.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ShipmentResponseDTO {
    private Long id;
    private Long orderId;
    private String customerEmail;
    private String shippingAddress;
    private String carrier;
    private String trackingNumber;
    private String status;
    private LocalDateTime estimatedDelivery;
}