package com.example.shopfloworder.client;


//import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class UserClient {
    private final WebClient userServiceClient;


    public Mono<Boolean> customerExists(String customerId){
        return userServiceClient.get()
                .uri("/users/{id}",customerId)
                .retrieve()
                .bodyToMono(Object.class)
                .map(user->true)
                .onErrorReturn(false);
    }
    public Mono<Object> getCustomer(String customerId){
        return userServiceClient.get()
                .uri("/users/{id}",customerId)
                .retrieve()
                .bodyToMono(Object.class);
    }

}
