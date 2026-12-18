package com.vyoma.dto;

import com.vyoma.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderConfirmation(
        String orderNumber,
        String customerName,
        String customerEmail,
        String deliveryAddress,
        BigDecimal totalAmount,
        OrderStatus status,
        LocalDateTime createdAt,
        List<OrderLine> items
) {
    public record OrderLine(String productName, BigDecimal unitPrice, int quantity, BigDecimal lineTotal) {
    }
}
