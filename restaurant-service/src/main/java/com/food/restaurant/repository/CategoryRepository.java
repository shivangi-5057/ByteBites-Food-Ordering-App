package com.food.restaurant.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.food.restaurant.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
