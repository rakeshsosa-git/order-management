package com.javarakesh.order_book.repository;

import com.javarakesh.order_book.entity.Order;
import com.javarakesh.order_book.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order,Long> {
    long countByTraderIdAndStatus(Long traderId, OrderStatus status);
}
