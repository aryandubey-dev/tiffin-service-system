package com.grp4.tiffinmarketplace.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public class MenuItemDTO {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateRequest {
        @NotBlank(message = "Item name is required")
        private String name;

        private String description;

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
        private BigDecimal price;

        @NotNull(message = "Quantity available is required")
        @Min(value = 0, message = "Quantity cannot be negative")
        private Integer quantityAvailable;

        // Defaults to today if not supplied
        private LocalDate menuDate;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {
        private Long id;
        private Long cookId;
        private String cookName;
        private String name;
        private String description;
        private BigDecimal price;
        private Integer quantityAvailable;
        private LocalDate menuDate;
        private Boolean active;
    }
}
