package com.food.restaurant.service;

import java.util.List;

import com.food.restaurant.dto.CategoryRequestDTO;
import com.food.restaurant.dto.MenuItemRequestDTO;
import com.food.restaurant.dto.MenuItemResponseDTO;
import com.food.restaurant.dto.RestaurantRequestDTO;
import com.food.restaurant.dto.RestaurantResponseDTO;
import com.food.restaurant.entity.Category;

public interface RestaurantService {

    RestaurantResponseDTO addRestaurant(RestaurantRequestDTO request);

    List<RestaurantResponseDTO> getAllRestaurants(int page, int size);

    Category addCategory(CategoryRequestDTO request);

    MenuItemResponseDTO addMenuItem(MenuItemRequestDTO request);

    List<MenuItemResponseDTO> getMenuByRestaurant(Long restaurantId);

    List<MenuItemResponseDTO> getMenuByCategory(Long categoryId);
}
