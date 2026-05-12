package com.javarakesh.order_book.dto;

import jakarta.validation.constraints.*;
import com.javarakesh.order_book.enums.OrderType;

public record PlaceOrderRequest(
        @NotNull(message = "Trader ID is required")
        @Positive(message = "Trader ID must be positive")
        Long traderId,

        @NotBlank(message = "Stock is required")
        @Size(min = 1, max = 5, message = "Stock symbol must be between 1 and 5 characters")
        @Pattern(
                regexp = "^[A-Z]+$",
                message = "Stock symbol must contain only uppercase letters"
        )
        String stock,

        @NotBlank(message = "Sector is required")
        @Size(max = 20, message = "Sector name must not exceed 20 characters")
        String sector,

        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be at least 1")
        @Max(value = 100000, message = "Quantity exceeds allowed limit")
        Integer quantity,

        @NotNull(message = "Order type is required")
        OrderType orderType
) {}
