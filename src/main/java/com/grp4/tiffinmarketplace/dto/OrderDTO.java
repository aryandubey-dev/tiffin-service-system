package com.grp4.tiffinmarketplace.dto;

import com.grp4.tiffinmarketplace.entity.Order;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class OrderDTO {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PlaceRequest {
        @NotNull(message = "Customer id is required")
        private Long customerId;

        @NotNull(message = "Menu item id is required")
        private Long menuItemId;

        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be at least 1")
        private Integer quantity;

        // If omitted, falls back to the customer's default address
        private String deliveryAddress;
        private Double deliveryLatitude;
        private Double deliveryLongitude;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class StatusUpdateRequest {
        @NotNull(message = "Status is required")
        private Order.Status status;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RatingRequest {
        @NotNull
        @Min(1)
        @Max(5)
        private Integer rating;

        private String review;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {
        private Long id;
        private Long customerId;
        private String customerName;
        private Long cookId;
        private String cookName;
        private Long menuItemId;
        private String menuItemName;
        private Integer quantity;
        private BigDecimal totalPrice;
        private String deliveryAddress;
        private Order.Status status;
        private LocalDate orderDate;
        private Integer rating;
        private String review;
        private LocalDateTime createdAt;
    }
}
