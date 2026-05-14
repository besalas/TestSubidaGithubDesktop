package com.example.demo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ShipmentRequestDTO {

    @NotNull(message = "El ID de la orden es obligatorio")
    private Long orderId;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Formato de correo inválido")
    private String customerEmail;

    @NotBlank(message = "La dirección de envío es obligatoria")
    private String shippingAddress;

    @NotBlank(message = "La empresa de transporte es obligatoria")
    private String carrier;
}