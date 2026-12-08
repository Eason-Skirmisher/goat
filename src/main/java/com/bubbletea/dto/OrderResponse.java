package com.bubbletea.dto;

import com.bubbletea.model.OrderStatus;
import com.bubbletea.model.Promotion;

import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        Long customerId,
        OrderStatus status,
        List<CupResponse> cups,
        int subtotalFen,
        int discountFen,
        int totalFen,
        Promotion promotion,
        LocalDateTime createdAt) {
}
