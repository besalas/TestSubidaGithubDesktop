package com.example.demo.dto;

import lombok.Data;

@Data
public class InventoryResponseDTO {
    private Long id;
    private Long productId;
    private String warehouseCode;
    private Integer availableQuantity;
}