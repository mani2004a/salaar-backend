package com.salaar.store.dto;

import lombok.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderDtos {

    @Data
    public static class PlaceOrderRequest {
        @NotEmpty(message = "Cart cannot be empty")
        private List<CartItem> items;

        @Data
        public static class CartItem {
            @NotNull  private Long productId;
            @Min(1)   private Integer quantity;
        }
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class OrderResponse {
        private Long id;
        private String status;
        private BigDecimal subtotal;
        private BigDecimal shipping;
        private BigDecimal total;
        private LocalDateTime createdAt;
        private List<OrderDetailResponse> items;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class OrderDetailResponse {
        private Long productId;
        private String productName;
        private String productImage;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal lineTotal;
    }
}
