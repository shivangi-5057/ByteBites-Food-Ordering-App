package com.food.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.food.order.dto.MenuItemResponse;

@FeignClient(name = "RESTAURANT-SERVICE")
public interface RestaurantClient {

	@GetMapping("/api/restaurants/menu/item/{id}")
    MenuItemResponse getMenuItem(@PathVariable("id") Long id);
}
