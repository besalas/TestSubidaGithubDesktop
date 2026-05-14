package com.example.demo.dto;

import java.math.BigDecimal;

public record CartItemResponse(
    Long productId,
    Integer quantity,
    BigDecimal unitPrice,
    BigDecimal subTotal
) {}