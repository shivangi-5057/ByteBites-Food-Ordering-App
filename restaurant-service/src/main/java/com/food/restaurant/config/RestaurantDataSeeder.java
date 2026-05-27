package com.food.restaurant.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.food.restaurant.entity.Category;
import com.food.restaurant.entity.MenuItem;
import com.food.restaurant.entity.Restaurant;
import com.food.restaurant.repository.CategoryRepository;
import com.food.restaurant.repository.MenuItemRepository;
import com.food.restaurant.repository.RestaurantRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RestaurantDataSeeder implements CommandLineRunner {

    private final RestaurantRepository restaurantRepository;
    private final CategoryRepository categoryRepository;
    private final MenuItemRepository menuItemRepository;

    @Override
    public void run(String... args) {
        if (restaurantRepository.count() > 0) {
            return;
        }

        Restaurant restaurant = restaurantRepository.save(Restaurant.builder()
                .name("ByteBites Kitchen")
                .description("Fresh meals delivered fast")
                .address("12 Food Street")
                .city("Mumbai")
                .rating(4.5)
                .isOpen(true)
                .build());

        Category mains = categoryRepository.save(Category.builder()
                .name("Mains")
                .description("Main course")
                .build());

        Category drinks = categoryRepository.save(Category.builder()
                .name("Drinks")
                .description("Beverages")
                .build());

        menuItemRepository.save(MenuItem.builder()
                .restaurant(restaurant)
                .category(mains)
                .name("Margherita Pizza")
                .description("Classic cheese pizza")
                .price(299.0)
                .isAvailable(true)
                .build());

        menuItemRepository.save(MenuItem.builder()
                .restaurant(restaurant)
                .category(mains)
                .name("Paneer Butter Masala")
                .description("Rich North Indian curry")
                .price(249.0)
                .isAvailable(true)
                .build());

        menuItemRepository.save(MenuItem.builder()
                .restaurant(restaurant)
                .category(drinks)
                .name("Cold Coffee")
                .description("Iced coffee with cream")
                .price(99.0)
                .isAvailable(true)
                .build());
    }
}
