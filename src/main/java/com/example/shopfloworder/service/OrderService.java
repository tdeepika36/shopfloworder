package com.example.shopfloworder.service;



import com.example.shopfloworder.client.ProductClient;
import com.example.shopfloworder.client.UserClient;
import com.example.shopfloworder.dto.CreateOrderRequest;
import com.example.shopfloworder.dto.OrderDetailsResponse;
import com.example.shopfloworder.dto.OrderResponse;
import com.example.shopfloworder.event.OrderEventProducer;
import com.example.shopfloworder.model.Order;
import com.example.shopfloworder.model.OrderItem;
import com.example.shopfloworder.model.OrderStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final UserClient userClient;
    private final ProductClient productClient;
    private final OrderEventProducer orderEventProducer;

    private final Map<String, Order> orders = new ConcurrentHashMap<>();
    private final Map<String, OrderResponse> idempotencyStore = new ConcurrentHashMap<>();

    public Mono<OrderResponse> createOrder(String idempotencyKey, CreateOrderRequest request) {

        if (idempotencyStore.containsKey(idempotencyKey)) {
            return Mono.just(idempotencyStore.get(idempotencyKey));
        }

        Mono<Boolean> validateUser = userClient.customerExists(request.getCustomerId())
                .flatMap(exists -> {
                    if (!exists) {
                        return Mono.error(new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Customer not found with id: " + request.getCustomerId()
                        ));
                    }
                    return Mono.just(true);
                });

        List<String> uniqueProductIds = request.getItems()
                .stream()
                .map(OrderItem::getProductId)
                .distinct()
                .collect(Collectors.toList());

        Mono<Object> validateProducts = productClient.getProduct(uniqueProductIds.get(0));
//                .onErrorMap(error -> new Exception (
//                        error.getMessage()
//                ));

        return Mono.zip(validateUser, validateProducts)
                .flatMap(tuple -> {
                    BigDecimal totalAmount = calculateTotal(request.getItems());

                    Order order = Order.builder()
                            .id(UUID.randomUUID().toString())
                            .customerId(request.getCustomerId())
                            .items(request.getItems())
                            .status(OrderStatus.PENDING.name())
                            .totalAmount(totalAmount)
                            .createdAt(Instant.now())
                            .build();

                    OrderResponse response = OrderResponse.builder()
                            .orderId(order.getId())
                            .customerId(order.getCustomerId())
                            .items(order.getItems())
                            .status(order.getStatus())
                            .totalAmount(order.getTotalAmount())
                            .createdAt(order.getCreatedAt())
                            .build();

                    return orderEventProducer.publishOrderPlaced(order)
                            .then(Mono.fromSupplier(() -> {
                                orders.put(order.getId(), order);
                                idempotencyStore.put(idempotencyKey, response);
                                return response;
                            }));
                });
    }
    
    private BigDecimal calculateTotal(List<OrderItem> items) {
        return items.stream()
                .map(item -> item.getPrice()
                        .multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Mono<OrderDetailsResponse> getOrderDetails(String id) {
        Order order = orders.get(id);

        if (order == null) {
            return Mono.error(new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Order not found with id: " + id
            ));
        }

        Mono<Object> customerMono = userClient.getCustomer(order.getCustomerId());

        List<String> productIds = order.getItems()
                .stream()
                .map(OrderItem::getProductId)
                .distinct()
                .collect(Collectors.toList());

        Mono<List<Object>> productMono = productClient.getProducts(productIds)
                .collectList();

        return Mono.zip(customerMono, productMono)
                .map(tuple -> OrderDetailsResponse.builder()
                        .order(order)
                        .customer(tuple.getT1())
                        .products(tuple.getT2())
                        .build());
    }

    public Flux<Order> getAllOrders() {

        return Flux.fromIterable(orders.values());
    }


}