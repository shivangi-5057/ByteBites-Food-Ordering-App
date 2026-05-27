package com.food.order.service;

import org.springframework.stereotype.Service;

import com.food.order.client.UserClient;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserFeignService {

    private final UserClient userClient;

    @CircuitBreaker(name = "userService", fallbackMethod = "userServiceFallback")
    public Long getUserIdByEmail(String email) {
        return userClient.getUserIdByEmail(email);
    }

    public Long userServiceFallback(String email, Throwable ex) {

        System.out.println("🔥 User Service is DOWN! Circuit Breaker triggered.");

        throw new RuntimeException(
                "User service is currently unavailable. Please try again later."
        );
    }
}