package com.food.order.service;

import java.util.List;

import com.food.order.dto.AddToCartRequest;
import com.food.order.dto.CartItemResponse;
import com.food.order.dto.OrderResponse;
import com.food.order.enums.OrderStatus;

public interface OrderService {

	void addToCart(String email, AddToCartRequest request);

	List<CartItemResponse> viewCart(String email);

    void removeFromCart(Long cartItemId);

    OrderResponse placeOrder(String email, String address);

    OrderResponse placeOrder(Long userId, String address);

    List<OrderResponse> getOrderHistory(Long userId);

    List<OrderResponse> getOrderHistoryByEmail(String email);
    
    OrderResponse updateOrderStatus(Long orderId, OrderStatus status);
}
