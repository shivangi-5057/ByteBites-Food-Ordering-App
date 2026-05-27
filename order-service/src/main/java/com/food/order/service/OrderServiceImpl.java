package com.food.order.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.food.order.dto.AddToCartRequest;
import com.food.order.dto.CartItemResponse;
import com.food.order.dto.MenuItemResponse;
import com.food.order.dto.OrderResponse;
import com.food.order.entity.Cart;
import com.food.order.entity.CartItem;
import com.food.order.entity.Order;
import com.food.order.entity.OrderItem;
import com.food.order.enums.OrderStatus;
import com.food.order.repository.CartItemRepository;
import com.food.order.repository.CartRepository;
import com.food.order.repository.OrderItemRepository;
import com.food.order.repository.OrderRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final RestaurantFeignService restaurantFeignService;
    private final UserFeignService userFeignService;

    private Cart getOrCreatePrimaryCart(Long userId) {
        List<Cart> carts = cartRepository.findAllByUserIdOrderByIdAsc(userId);
        if (!carts.isEmpty()) {
            return carts.get(0);
        }
        return cartRepository.save(Cart.builder().userId(userId).build());
    }

    private List<Long> getAllCartIds(Long userId) {
        return cartRepository.findAllByUserIdOrderByIdAsc(userId)
                .stream()
                .map(Cart::getId)
                .toList();
    }

    @Override
    public void addToCart(String email, AddToCartRequest request) {

        Long userId = userFeignService.getUserIdByEmail(email);
        Cart cart = getOrCreatePrimaryCart(userId);

        MenuItemResponse menuItem =
                restaurantFeignService.fetchMenuItem(request.getMenuItemId());

        if (!menuItem.getIsAvailable()) {
            throw new RuntimeException("Menu item not available");
        }

        Optional<CartItem> existing =
                cartItemRepository.findByCartIdAndMenuItemId(cart.getId(), menuItem.getId());

        if (existing.isPresent()) {
            CartItem item = existing.get();
            item.setQuantity(item.getQuantity() + request.getQuantity());
            item.setPriceAtTime(menuItem.getPrice());
            cartItemRepository.save(item);
            return;
        }

        CartItem item = CartItem.builder()
                .cart(cart)
                .menuItemId(menuItem.getId())
                .quantity(request.getQuantity())
                .priceAtTime(menuItem.getPrice())
                .build();

        cartItemRepository.save(item);
    }

    @Override
    public List<CartItemResponse> viewCart(String email) {
        Long userId = userFeignService.getUserIdByEmail(email);

        List<Long> cartIds = getAllCartIds(userId);
        if (cartIds.isEmpty()) {
            return List.of();
        }

        return cartItemRepository.findByCartIdIn(cartIds)
                .stream()
                .map(ci -> CartItemResponse.builder()
                        .cartItemId(ci.getId())
                        .menuItemId(ci.getMenuItemId())
                        .quantity(ci.getQuantity())
                        .priceAtTime(ci.getPriceAtTime())
                        .build())
                .toList();
    }

    @Override
    public void removeFromCart(Long cartItemId) {
        cartItemRepository.deleteById(cartItemId);
    }

    @Override
    public OrderResponse placeOrder(String email, String address) {
        Long userId = userFeignService.getUserIdByEmail(email);
        return placeOrder(userId, address);
    }

    @Override
    public OrderResponse placeOrder(Long userId, String address) {

        List<Long> cartIds = getAllCartIds(userId);
        if (cartIds.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        List<CartItem> cartItems = cartItemRepository.findByCartIdIn(cartIds);
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        double total = cartItems.stream()
                .mapToDouble(ci -> ci.getPriceAtTime() * ci.getQuantity())
                .sum();

        MenuItemResponse firstItem =
                restaurantFeignService.fetchMenuItem(cartItems.get(0).getMenuItemId());
        Long restaurantId = firstItem.getRestaurantId() != null ? firstItem.getRestaurantId() : 1L;

        Order order = Order.builder()
                .userId(userId)
                .restaurantId(restaurantId)
                .totalAmount(total)
                .status(OrderStatus.CREATED)
                .deliveryAddress(address)
                .build();

        Order savedOrder = orderRepository.save(order);

        for (CartItem ci : cartItems) {
            OrderItem orderItem = OrderItem.builder()
                    .order(savedOrder)
                    .menuItemId(ci.getMenuItemId())
                    .quantity(ci.getQuantity())
                    .priceAtTime(ci.getPriceAtTime())
                    .build();

            orderItemRepository.save(orderItem);
        }

        cartItemRepository.deleteAll(cartItems);

        return OrderResponse.builder()
                .orderId(savedOrder.getId())
                .totalAmount(total)
                .status(savedOrder.getStatus().name())
                .build();
    }

    @Override
    public OrderResponse updateOrderStatus(Long orderId, OrderStatus newStatus) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getStatus() == OrderStatus.DELIVERED ||
            order.getStatus() == OrderStatus.CANCELLED) {
            throw new RuntimeException("Cannot update completed order");
        }

        order.setStatus(newStatus);
        Order updated = orderRepository.save(order);

        return OrderResponse.builder()
                .orderId(updated.getId())
                .totalAmount(updated.getTotalAmount())
                .status(updated.getStatus().name())
                .build();
    }

    @Override
    public List<OrderResponse> getOrderHistoryByEmail(String email) {
        Long userId = userFeignService.getUserIdByEmail(email);
        return getOrderHistory(userId);
    }

    @Override
    public List<OrderResponse> getOrderHistory(Long userId) {

        return orderRepository.findByUserId(userId)
                .stream()
                .map(o -> OrderResponse.builder()
                        .orderId(o.getId())
                        .totalAmount(o.getTotalAmount())
                        .status(o.getStatus().name())
                        .build())
                .toList();
    }
}
