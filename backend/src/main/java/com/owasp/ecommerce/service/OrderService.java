package com.owasp.ecommerce.service;

import com.owasp.ecommerce.dto.OrderDto.*;
import com.owasp.ecommerce.exception.BadRequestException;
import com.owasp.ecommerce.exception.ResourceNotFoundException;
import com.owasp.ecommerce.model.*;
import com.owasp.ecommerce.repository.OrderRepository;
import com.owasp.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Order Service demonstrating OWASP A01:2025 - Broken Access Control mitigation
 * All methods verify resource ownership before allowing access
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    /**
     * SECURE: Creates order for the authenticated user only
     */
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request, User user) {
        Order order = Order.builder()
                .orderNumber(generateOrderNumber())
                .user(user)
                .shippingAddress(request.getShippingAddress())
                .paymentMethod(request.getPaymentMethod())
                .status(OrderStatus.PENDING)
                .build();

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemRequest itemRequest : request.getItems()) {
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product", itemRequest.getProductId()));

            if (product.getStockQuantity() < itemRequest.getQuantity()) {
                throw new BadRequestException("Insufficient stock for product: " + product.getName());
            }

            OrderItem orderItem = OrderItem.builder()
                    .product(product)
                    .quantity(itemRequest.getQuantity())
                    .unitPrice(product.getPrice())
                    .build();

            order.addItem(orderItem);
            totalAmount = totalAmount.add(orderItem.getSubtotal());

            // Update stock
            product.setStockQuantity(product.getStockQuantity() - itemRequest.getQuantity());
            productRepository.save(product);
        }

        order.setTotalAmount(totalAmount);
        order = orderRepository.save(order);

        log.info("Order created: {} for user {} - Total: {}",
                order.getOrderNumber(), user.getEmail(), totalAmount);

        return toOrderResponse(order);
    }

    /**
     * SECURE: Get order by ID with ownership verification (OWASP A01)
     */
    public OrderResponse getOrderById(Long orderId, User user) {
        Order order = orderRepository.findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> {
                    // Check if order exists but belongs to another user
                    if (orderRepository.existsById(orderId)) {
                        log.warn("Access control violation: User {} attempted to access order {}",
                                user.getEmail(), orderId);
                        throw new AccessDeniedException("You don't have access to this order");
                    }
                    return new ResourceNotFoundException("Order", orderId);
                });
        return toOrderResponse(order);
    }

    /**
     * SECURE: Get orders for authenticated user only (OWASP A01)
     */
    public Page<OrderResponse> getUserOrders(User user, Pageable pageable) {
        return orderRepository.findByUserId(user.getId(), pageable)
                .map(this::toOrderResponse);
    }

    /**
     * Admin only: Get all orders
     */
    public Page<OrderResponse> getAllOrders(Pageable pageable) {
        return orderRepository.findAll(pageable)
                .map(this::toOrderResponse);
    }

    /**
     * Admin only: Update order status
     */
    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, UpdateOrderStatusRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));

        order.setStatus(request.getStatus());
        order = orderRepository.save(order);

        log.info("Order {} status updated to {}", order.getOrderNumber(), request.getStatus());
        return toOrderResponse(order);
    }

    /**
     * VULNERABLE: Direct object reference without ownership check
     * Used for OWASP demonstration only!
     */
    public OrderResponse getOrderByIdVulnerable(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
        return toOrderResponse(order);
    }

    public BigDecimal getTotalRevenue() {
        BigDecimal revenue = orderRepository.getTotalRevenue();
        return revenue != null ? revenue : BigDecimal.ZERO;
    }

    public long getRecentOrdersCount() {
        return orderRepository.countRecentOrders(LocalDateTime.now().minusDays(7));
    }

    private String generateOrderNumber() {
        return "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private OrderResponse toOrderResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .items(order.getItems().stream()
                        .map(this::toOrderItemResponse)
                        .toList())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .shippingAddress(order.getShippingAddress())
                .paymentMethod(order.getPaymentMethod())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }

    private OrderItemResponse toOrderItemResponse(OrderItem item) {
        return OrderItemResponse.builder()
                .productId(item.getProduct().getId())
                .productName(item.getProduct().getName())
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .subtotal(item.getSubtotal())
                .build();
    }
}
