package com.salaar.store.dto;

import lombok.Data;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

// ── Auth ──────────────────────────────────────────────────────────────────────

public class AuthDtos {

    @Data
    public static class SignupRequest {
        @NotBlank(message = "Name is required")
        private String name;

        @Email(message = "Valid email required")
        @NotBlank
        private String email;

        @NotBlank
        @Size(min = 6, message = "Password must be at least 6 characters")
        private String password;
    }

    @Data
    public static class LoginRequest {
        @Email @NotBlank
        private String email;

        @NotBlank
        private String password;
    }

    @Data
    @lombok.AllArgsConstructor
    public static class AuthResponse {
        private String token;
        private String name;
        private String email;
        private Long userId;
    }
}

// ── Order ─────────────────────────────────────────────────────────────────────

class OrderDtos {

    @Data
    public static class PlaceOrderRequest {
        @NotEmpty(message = "Cart cannot be empty")
        private List<CartItem> items;

        @Data
        public static class CartItem {
            @NotNull private Long productId;
            @Min(1)  private Integer quantity;
        }
    }

    @Data
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    @lombok.Builder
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
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    @lombok.Builder
    public static class OrderDetailResponse {
        private Long productId;
        private String productName;
        private String productImage;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal lineTotal;
    }
}
