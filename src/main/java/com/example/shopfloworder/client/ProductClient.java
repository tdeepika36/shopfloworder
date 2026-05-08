package com.example.shopfloworder.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
//import org.springframework.retry.annotation.CircuitBreaker;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ProductClient {

    private final WebClient productServiceClient;

    @CircuitBreaker(name="order-service",fallbackMethod = "fallback")
    public Mono<Object> getProduct(String productId) {
        return productServiceClient.get()
                .uri("/products/{id}", productId)
                .retrieve()
                .bodyToMono(Object.class);
    }
    public Mono<String> fallback(String productId,Throwable ex)
    {
        return Mono.just("Product service cannot be reached");
    }

//    @CircuitBreaker(name="order-service",fallbackMethod = "fallback")
//    public Mono<Boolean> productsExist(List<String> productIds) {
//        return Flux.fromIterable(productIds)
//                .flatMap(this::getProduct, 10)
//                .then(Mono.just(true));
//    }

    public Flux<Object> getProducts(List<String> productIds) {
        return Flux.fromIterable(productIds)
                .flatMap(this::getProduct, 10);


    }
}


