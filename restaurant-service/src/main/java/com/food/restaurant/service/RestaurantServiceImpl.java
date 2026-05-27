package com.food.restaurant.service;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.food.restaurant.dto.CategoryRequestDTO;
import com.food.restaurant.dto.MenuItemRequestDTO;
import com.food.restaurant.dto.MenuItemResponseDTO;
import com.food.restaurant.dto.RestaurantRequestDTO;
import com.food.restaurant.dto.RestaurantResponseDTO;
import com.food.restaurant.entity.Category;
import com.food.restaurant.entity.MenuItem;
import com.food.restaurant.entity.Restaurant;
import com.food.restaurant.repository.CategoryRepository;
import com.food.restaurant.repository.MenuItemRepository;
import com.food.restaurant.repository.RestaurantRepository;
import org.springframework.cache.annotation.Cacheable;   
import org.springframework.cache.annotation.CacheEvict;  
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RestaurantServiceImpl implements RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final CategoryRepository categoryRepository;
    private final MenuItemRepository menuItemRepository;

    @Override
    @CacheEvict(value = "restaurants", allEntries = true)
    public RestaurantResponseDTO addRestaurant(RestaurantRequestDTO request) {

        Restaurant restaurant = Restaurant.builder()
                .name(request.getName())
                .description(request.getDescription())
                .address(request.getAddress())
                .city(request.getCity())
                .rating(0.0)
                .isOpen(true)
                .build();

        Restaurant saved = restaurantRepository.save(restaurant);

        return mapRestaurant(saved);
    }

    @Override
    @Cacheable(value = "restaurants", key = "#page + '-' + #size")
    public List<RestaurantResponseDTO> getAllRestaurants(int page, int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Restaurant> restaurantPage = restaurantRepository.findAll(pageable);

        return restaurantPage.getContent()
                .stream()
                .map(this::mapRestaurant)
                .toList();
    }

    @Override
    public Category addCategory(CategoryRequestDTO request) {

        Category category = Category.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();

        return categoryRepository.save(category);
    }

    @Override
    @CacheEvict(value = "menuByRestaurant", key = "#request.restaurantId")
    public MenuItemResponseDTO addMenuItem(MenuItemRequestDTO request) {

        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        MenuItem item = MenuItem.builder()
                .restaurant(restaurant)
                .category(category)
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .isAvailable(true)
                .build();

        MenuItem saved = menuItemRepository.save(item);

        return mapMenu(saved);
    }

    @Override
    @Cacheable(value = "menuByRestaurant", key = "#restaurantId")
    public List<MenuItemResponseDTO> getMenuByRestaurant(Long restaurantId) {

        return menuItemRepository.findByRestaurantId(restaurantId)
                .stream()
                .map(this::mapMenu)
                .toList();
    }

    @Override
    public List<MenuItemResponseDTO> getMenuByCategory(Long categoryId) {
        return menuItemRepository.findByCategoryId(categoryId)
                .stream()
                .map(this::mapMenu)
                .toList();
    }

    private RestaurantResponseDTO mapRestaurant(Restaurant r) {
        return RestaurantResponseDTO.builder()
                .id(r.getId())
                .name(r.getName())
                .description(r.getDescription())
                .address(r.getAddress())
                .city(r.getCity())
                .rating(r.getRating())
                .isOpen(r.getIsOpen())
                .build();
    }

    private MenuItemResponseDTO mapMenu(MenuItem m) {
        return MenuItemResponseDTO.builder()
                .id(m.getId())
                .restaurantId(m.getRestaurant().getId())
                .name(m.getName())
                .description(m.getDescription())
                .price(m.getPrice())
                .isAvailable(m.getIsAvailable())
                .build();
    }
}
