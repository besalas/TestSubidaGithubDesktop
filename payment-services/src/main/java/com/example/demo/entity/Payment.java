package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long orderId; // ID en order-services

    @Column(nullable = false, length = 100)
    private String customerEmail;

    @Column(nullable = false)
    private Double amount; // Lo traeremos desde order-services

    @Column(nullable = false, length = 50)
    private String paymentMethod; // "TARJETA CREdito debito u otro"

    @Column(nullable = false, length = 20)
    private String status; // 

    @Column(nullable = false)
    private LocalDateTime paymentDate;
}