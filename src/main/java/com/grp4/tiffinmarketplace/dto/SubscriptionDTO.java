package com.grp4.tiffinmarketplace.dto;

import com.grp4.tiffinmarketplace.entity.Subscription;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Set;

public class SubscriptionDTO {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateRequest {
        @NotNull(message = "Customer id is required")
        private Long customerId;

        @NotNull(message = "Menu item id is required")
        private Long menuItemId;

        @NotEmpty(message = "Select at least one day of the week")
        private Set<DayOfWeek> activeDays;

        private Subscription.MealType mealType;

        @NotNull(message = "Start date is required")
        @FutureOrPresent(message = "Start date cannot be in the past")
        private LocalDate startDate;

        @NotNull(message = "End date is required")
        private LocalDate endDate;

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
    public static class Response {
        private Long id;
        private Long customerId;
        private String customerName;
        private Long cookId;
        private String cookName;
        private Long menuItemId;
        private String menuItemName;
        private Set<DayOfWeek> activeDays;
        private Subscription.MealType mealType;
        private LocalDate startDate;
        private LocalDate endDate;
        private String deliveryAddress;
        private Subscription.Status status;
    }
}
