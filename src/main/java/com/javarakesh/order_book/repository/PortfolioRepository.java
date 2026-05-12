package com.javarakesh.order_book.repository;

import com.javarakesh.order_book.entity.Portfolio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PortfolioRepository extends JpaRepository<Portfolio,Long> {
    Optional<Portfolio> findByTraderIdAndStock(Long traderId, String stock);
    List<Portfolio> findByTraderId(Long traderId);
}
