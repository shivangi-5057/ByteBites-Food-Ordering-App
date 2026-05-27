package com.food.order.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.food.order.dto.AddToCartRequest;
import com.food.order.dto.CartItemResponse;
import com.food.order.dto.OrderResponse;
import com.food.order.dto.UpdateOrderStatusRequest;
import com.food.order.service.OrderService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/cart")
    public String addToCart(
            @RequestBody AddToCartRequest request,
            @RequestHeader("X-User-Email") String email) {
    	
        orderService.addToCart(email, request);
        
        return "Added to cart";
    }

    @GetMapping("/cart")
    public List<CartItemResponse> viewCart(
            @RequestHeader("X-User-Email") String email) {

        return orderService.viewCart(email);
    }

    @DeleteMapping("/cart/{cartItemId}")
    public String removeFromCart(@PathVariable Long cartItemId) {
        orderService.removeFromCart(cartItemId);
        return "Removed from cart";
    }
  
    @PostMapping("/place")
    public OrderResponse placeOrder(
            @RequestParam String address,
            @RequestHeader(value = "X-User-Email", required = false) String email,
            @RequestParam(required = false) Long userId) {
        if (userId != null) {
            return orderService.placeOrder(userId, address);
        }
        return orderService.placeOrder(email, address);
    }

    @GetMapping("/history/me")
    public List<OrderResponse> getMyHistory(
            @RequestHeader("X-User-Email") String email) {
        return orderService.getOrderHistoryByEmail(email);
    }

    @PutMapping("/{orderId}/status")
    public OrderResponse updateStatus(@PathVariable Long orderId,
                                      @RequestBody UpdateOrderStatusRequest request) {
        return orderService.updateOrderStatus(orderId, request.getStatus());
    }

    @GetMapping("/history/{userId}")
    public List<OrderResponse> getHistory(@PathVariable Long userId) {
        return orderService.getOrderHistory(userId);
    }
  
    
}
