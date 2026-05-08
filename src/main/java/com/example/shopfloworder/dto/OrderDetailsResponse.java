package com.example.shopfloworder.dto;
import com.example.shopfloworder.model.Order;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetailsResponse {

    private Order order;
    private Object customer;
    private List<Object> products;
}