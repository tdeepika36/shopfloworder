package com.example.shopfloworder.controller;


import com.example.shopfloworder.dto.CreateOrderRequest;
import com.example.shopfloworder.dto.OrderDetailsResponse;
import com.example.shopfloworder.dto.OrderResponse;
import com.example.shopfloworder.model.Order;
import com.example.shopfloworder.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;


@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @PostMapping
    public Mono<OrderResponse> createOrder(@RequestHeader("Idempotency-Key") String idempotencyKey,
                                           @RequestBody CreateOrderRequest request) {
        return orderService.createOrder(idempotencyKey, request);
    }

    @GetMapping("/{id}")
    public Mono<OrderDetailsResponse> getOrder(@PathVariable String id) {

        return orderService.getOrderDetails(id);
    }

    @GetMapping
    public Flux<Order> getAllOrders() {
        return orderService.getAllOrders();
    }


//    @PostMapping("/test")
//    public Mono<String> createOrder() {
//        List<OrderItem> a = new ArrayList<>(1);
//        Order items=new Order("1", "3", a, "CONFIRMED", BigDecimal.valueOf(250.0), Instant.now());
//        return Mono.fromFuture(kafkaTemplate.send("orders.placed", "1", items.toString()))
//                .map(t->t.getProducerRecord())
//                .map(u->u.value());
////

}

