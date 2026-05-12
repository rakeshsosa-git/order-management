package com.javarakesh.order_book.dto;

import com.javarakesh.order_book.enums.OrderStatus;
import lombok.Builder;
import lombok.Data;

@Data
public class OrderResponse {
    private Long id;
    private String message;
    private OrderStatus status;
}
