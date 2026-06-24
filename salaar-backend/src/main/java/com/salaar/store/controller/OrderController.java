package com.salaar.store.controller;

import com.salaar.store.dto.OrderDtos.*;
import com.salaar.store.model.User;
import com.salaar.store.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * GET /api/orders
     * Returns all orders for the authenticated user (newest first).
     */
    @GetMapping
    public ResponseEntity<?> getOrders(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(orderService.getOrders(user.getId()));
    }

    /**
     * GET /api/orders/{id}
     * Returns a single order with full item details.
     * 404 if order doesn't belong to this user.
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getOrder(@AuthenticationPrincipal User user,
                                      @PathVariable Long id) {
        try {
            return ResponseEntity.ok(orderService.getOrder(user.getId(), id));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(Map.of("error", "Order not found"));
        }
    }

    /**
     * POST /api/orders
     * Places a new order from the cart payload.
     */
    @PostMapping
    public ResponseEntity<?> placeOrder(@AuthenticationPrincipal User user,
                                        @Valid @RequestBody PlaceOrderRequest req) {
        try {
            return ResponseEntity.ok(orderService.placeOrder(user.getId(), req));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
