package com.example.shopfloworder.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {
    @Bean
    public WebClient userServiceClient() {
        return WebClient.builder()
                .baseUrl("http://localhost:8081")
                .build();

    }
    @Bean
    public WebClient productServiceClient() {
        return WebClient.builder()
                .baseUrl("http://localhost:8080")
                .build();

    }

}
