package com.food.order.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.food.order.entity.CartItem;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByCartId(Long cartId);
    List<CartItem> findByCartIdIn(List<Long> cartIds);
    Optional<CartItem> findByCartIdAndMenuItemId(Long cartId, Long menuItemId);
}
