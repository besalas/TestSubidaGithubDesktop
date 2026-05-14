package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "shipments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Shipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long orderId; // order-services

    @Column(nullable = false, length = 100)
    private String customerEmail;

    @Column(nullable = false, length = 255)
    private String shippingAddress;

    @Column(nullable = false, length = 50)
    private String carrier; // Ej: "Chilexpress Starken"

    @Column(nullable = false, length = 100)
    private String trackingNumber;

    @Column(nullable = false, length = 50)
    private String status; // 

    @Column(nullable = false)
    private LocalDateTime estimatedDelivery;
}