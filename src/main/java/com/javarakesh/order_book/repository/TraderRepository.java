package com.javarakesh.order_book.repository;

import com.javarakesh.order_book.entity.Trader;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TraderRepository extends JpaRepository<Trader,Long> {
}
