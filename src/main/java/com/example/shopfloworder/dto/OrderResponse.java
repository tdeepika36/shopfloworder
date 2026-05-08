package com.example.shopfloworder.dto;



import com.example.shopfloworder.model.OrderItem;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
public class OrderResponse {
    private String orderId;
    private String customerId;
    private List<OrderItem> items;
    private String status;
    private BigDecimal totalAmount;
    private Instant createdAt;
}