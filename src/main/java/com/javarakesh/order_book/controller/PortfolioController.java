package com.javarakesh.order_book.controller;

import com.javarakesh.order_book.dto.OverlapResponse;
import com.javarakesh.order_book.dto.PortfolioResponse;
import com.javarakesh.order_book.service.PortfolioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/portfolio")
public class PortfolioController {

    @Autowired
    private PortfolioService portfolioService;

    @GetMapping("/{traderId}")
    public ResponseEntity<PortfolioResponse> getPortfolio(
            @PathVariable Long traderId) {
        return new ResponseEntity<>(portfolioService.getPortfolio(traderId),HttpStatus.OK);
    }

    @GetMapping("/{traderId}/overlap")
    public ResponseEntity<OverlapResponse> getOverlapAnalysis(
            @PathVariable Long traderId) {
        return new ResponseEntity<>(portfolioService.getOverlapAnalysis(traderId),HttpStatus.OK);
    }
}
