package com.example.demo.dto;

import lombok.Data;

@Data
public class OrderDTO {
    private Long id;
    private Double totalPrice;
    private String status;
}