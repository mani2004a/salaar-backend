package com.salaar.store.service;

import com.salaar.store.dto.OrderDtos.*;
import com.salaar.store.model.*;
import com.salaar.store.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepo;
    private final ProductRepository productRepo;
    private final UserRepository userRepo;

    private static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("499");
    private static final BigDecimal SHIPPING_COST = new BigDecimal("49");

    @Transactional
    public OrderResponse placeOrder(Long userId, PlaceOrderRequest req) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Build order details and calculate subtotal
        List<OrderDetail> details = req.getItems().stream().map(item -> {
            Product p = productRepo.findById(item.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product " + item.getProductId() + " not found"));
            return OrderDetail.builder()
                    .product(p)
                    .quantity(item.getQuantity())
                    .unitPrice(p.getPrice())
                    .build();
        }).collect(Collectors.toList());

        BigDecimal subtotal = details.stream()
                .map(d -> d.getUnitPrice().multiply(BigDecimal.valueOf(d.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal shipping = subtotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0
                ? BigDecimal.ZERO : SHIPPING_COST;

        Order order = Order.builder()
                .user(user)
                .subtotal(subtotal)
                .shipping(shipping)
                .total(subtotal.add(shipping))
                .status("Confirmed")
                .build();

        order = orderRepo.save(order);

        // Link details to saved order
        Order finalOrder = order;
        details.forEach(d -> d.setOrder(finalOrder));
        order.setOrderDetails(details);
        order = orderRepo.save(order);

        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrders(Long userId) {
        return orderRepo.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(o -> {
                    // Reload with details
                    return orderRepo.findByIdWithDetails(o.getId())
                            .map(this::toResponse)
                            .orElseThrow();
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long userId, Long orderId) {
        return orderRepo.findByIdAndUserIdWithDetails(orderId, userId)
                .map(this::toResponse)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    // ── Mapper ────────────────────────────────────────────────────────────────

    private OrderResponse toResponse(Order o) {
        List<OrderDetailResponse> items = o.getOrderDetails() == null ? List.of() :
                o.getOrderDetails().stream().map(d -> OrderDetailResponse.builder()
                        .productId(d.getProduct().getId())
                        .productName(d.getProduct().getName())
                        .productImage(d.getProduct().getImage())
                        .quantity(d.getQuantity())
                        .unitPrice(d.getUnitPrice())
                        .lineTotal(d.getUnitPrice().multiply(BigDecimal.valueOf(d.getQuantity())))
                        .build()
                ).collect(Collectors.toList());

        return OrderResponse.builder()
                .id(o.getId())
                .status(o.getStatus())
                .subtotal(o.getSubtotal())
                .shipping(o.getShipping())
                .total(o.getTotal())
                .createdAt(o.getCreatedAt())
                .items(items)
                .build();
    }
}
