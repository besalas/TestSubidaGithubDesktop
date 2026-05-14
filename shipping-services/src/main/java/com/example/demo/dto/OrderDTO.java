package com.example.demo.dto;

import lombok.Data;

@Data
public class OrderDTO {
    private Long id;
    private String customerEmail;
    private String status;
}