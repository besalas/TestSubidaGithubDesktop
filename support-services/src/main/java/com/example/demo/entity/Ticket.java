package com.example.demo.entity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
@Entity
@Table(name = "tickets")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100)
    private String customerEmail;
    @Column(nullable = false)
    private Long productId; // Validaremos esto contra el catálogo
    @Column(nullable = false, length = 50)
    private String issueType; //"garantia,consulta"
    @Column(nullable = false, length = 500)
    private String description;
    @Column(nullable = false, length = 20)
    private String status; // Ej: "abierto,en proceso,cerrado"
    @Column(nullable = false)
    private LocalDateTime createdAt;
}