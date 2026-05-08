package com.example.shopfloworder.dto;




import com.example.shopfloworder.model.OrderItem;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CreateOrderRequest {
    private String customerId;
    private List<OrderItem> items;

}
