package com.owasp.ecommerce.controller.api;

import com.owasp.ecommerce.dto.ApiResponse;
import com.owasp.ecommerce.dto.OrderDto.*;
import com.owasp.ecommerce.model.User;
import com.owasp.ecommerce.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Order Controller - SECURE implementation (OWASP A01:2025)
 * All endpoints verify resource ownership
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Order management endpoints")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @Operation(summary = "Create order", description = "Creates a new order for the authenticated user")
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            @AuthenticationPrincipal User user) {
        OrderResponse order = orderService.createOrder(request, user);
        return ResponseEntity.ok(ApiResponse.success("Order created successfully", order));
    }

    @GetMapping
    @Operation(summary = "Get my orders", description = "Returns paginated list of user's orders")
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> getMyOrders(
            @AuthenticationPrincipal User user,
            @PageableDefault(size = 10) Pageable pageable) {
        Page<OrderResponse> orders = orderService.getUserOrders(user, pageable);
        return ResponseEntity.ok(ApiResponse.success(orders));
    }

    /**
     * SECURE: Get order with ownership verification (OWASP A01)
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get order details", description = "Returns order details (only if owned by authenticated user)")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(
            @PathVariable Long id,
            @AuthenticationPrincipal User user) {
        OrderResponse order = orderService.getOrderById(id, user);
        return ResponseEntity.ok(ApiResponse.success(order));
    }
}
