package com.food.order.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.food.order.entity.Cart;

public interface CartRepository extends JpaRepository<Cart, Long> {
    List<Cart> findAllByUserIdOrderByIdAsc(Long userId);
}
