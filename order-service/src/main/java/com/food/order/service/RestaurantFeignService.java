package com.food.order.service;

import org.springframework.stereotype.Service;

import com.food.order.client.RestaurantClient;
import com.food.order.dto.MenuItemResponse;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RestaurantFeignService {

    private final RestaurantClient restaurantClient;

    @CircuitBreaker(name = "restaurantService", fallbackMethod = "restaurantServiceFallback")
    public MenuItemResponse fetchMenuItem(Long menuItemId) {
        return restaurantClient.getMenuItem(menuItemId);
    }

    public MenuItemResponse restaurantServiceFallback(Long menuItemId, Throwable ex) {

        System.out.println("🔥 Circuit Breaker Triggered: " + ex.getMessage());

        throw new RuntimeException("Restaurant service is currently unavailable. Please try again later.");
    }
}
