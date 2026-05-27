package com.food.restaurant.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.food.restaurant.dto.CategoryRequestDTO;
import com.food.restaurant.dto.MenuItemRequestDTO;
import com.food.restaurant.dto.MenuItemResponseDTO;
import com.food.restaurant.dto.RestaurantRequestDTO;
import com.food.restaurant.dto.RestaurantResponseDTO;
import com.food.restaurant.entity.Category;
import com.food.restaurant.entity.MenuItem;
import com.food.restaurant.repository.MenuItemRepository;
import com.food.restaurant.service.RestaurantService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantService restaurantService;
    private final MenuItemRepository menuItemRepository;

    @PostMapping
    public RestaurantResponseDTO addRestaurant(@RequestBody RestaurantRequestDTO request) {
        return restaurantService.addRestaurant(request);
    }

    @GetMapping
    public List<RestaurantResponseDTO> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        return restaurantService.getAllRestaurants(page, size);
    }

    @PostMapping("/categories")
    public Category addCategory(@RequestBody CategoryRequestDTO request) {
        return restaurantService.addCategory(request);
    }

    @PostMapping("/menu")
    public MenuItemResponseDTO addMenu(@RequestBody MenuItemRequestDTO request) {
        return restaurantService.addMenuItem(request);
    }

    @GetMapping("/{restaurantId}/menu")
    public List<MenuItemResponseDTO> getMenuByRestaurant(@PathVariable Long restaurantId) {
        return restaurantService.getMenuByRestaurant(restaurantId);
    }

    @GetMapping("/menu/category/{categoryId}")
    public List<MenuItemResponseDTO> getMenuByCategory(@PathVariable Long categoryId) {
        return restaurantService.getMenuByCategory(categoryId);
    }
    
    @GetMapping("/menu/item/{id}")
    public MenuItemResponseDTO getMenuItemById(@PathVariable Long id) {

        MenuItem item = menuItemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Menu item not found"));

        return MenuItemResponseDTO.builder()
                .id(item.getId())
                .restaurantId(item.getRestaurant().getId())
                .name(item.getName())
                .description(item.getDescription())
                .price(item.getPrice())
                .isAvailable(item.getIsAvailable())
                .build();
    }
}
