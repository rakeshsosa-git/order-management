package com.javarakesh.order_book.service;

import com.javarakesh.order_book.dto.BasketOverlap;
import com.javarakesh.order_book.dto.OverlapResponse;
import com.javarakesh.order_book.dto.PortfolioResponse;
import com.javarakesh.order_book.entity.Portfolio;
import com.javarakesh.order_book.exception.ResourceNotFoundException;
import com.javarakesh.order_book.repository.PortfolioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class PortfolioService {

    @Autowired
    private PortfolioRepository portfolioRepository;

    @Cacheable(value = "portfolio", key = "#traderId")
    public PortfolioResponse getPortfolio(Long traderId) {

        List<Portfolio> holdings =
                portfolioRepository.findByTraderId(traderId);

        if (holdings.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No portfolio found for trader: " + traderId
            );
        }

        // Stock wise positions
        Map<String, Integer> positions =
                holdings.stream()
                        .collect(Collectors.toMap(
                                Portfolio::getStock,
                                Portfolio::getQuantity,
                                Integer::sum
                        ));

        // Sector wise total quantity
        Map<String, Integer> sectorBreakdown =
                holdings.stream()
                        .collect(Collectors.groupingBy(
                                Portfolio::getSector,
                                Collectors.summingInt(
                                        Portfolio::getQuantity
                                )
                        ));

        return PortfolioResponse.builder()
                .traderId(traderId)
                .positions(positions)
                .sectorBreakdown(sectorBreakdown)
                .build();
    }

    @Cacheable(value = "overlap", key = "#traderId")
    public OverlapResponse getOverlapAnalysis(
            Long traderId) {

        List<Portfolio> holdings =
                portfolioRepository.findByTraderId(traderId);

        if (holdings.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No portfolio found for trader: "
                            + traderId
            );
        }

        // Trader portfolio stocks
        Set<String> portfolioStocks =
                holdings.stream()
                        .map(Portfolio::getStock)
                        .collect(Collectors.toSet());

        // Benchmark baskets
        Map<String, Set<String>> baskets =
                getBaskets();

        List<BasketOverlap> overlapList =
                new ArrayList<>();

        String dominantBasket = null;
        double maxOverlap = 0.0;

        for (Map.Entry<String, Set<String>> entry
                : baskets.entrySet()) {

            String basketName = entry.getKey();

            Set<String> basketStocks =
                    entry.getValue();

            long common =
                    portfolioStocks.stream()
                            .filter(basketStocks::contains)
                            .count();

            double overlap =
                    (2.0 * common /
                            (portfolioStocks.size()
                                    + basketStocks.size()))
                            * 100;

            String formatted =
                    String.format(
                            "%.2f%%",
                            overlap
                    );

            overlapList.add(
                    new BasketOverlap(
                            basketName,
                            formatted
                    )
            );

            if (overlap > maxOverlap) {
                maxOverlap = overlap;
                dominantBasket = basketName;
            }
        }

        String riskFlag;

        if (maxOverlap >= 60) {
            riskFlag = "HIGH";
        } else if (maxOverlap >= 40) {
            riskFlag = "MEDIUM";
        } else {
            riskFlag = "LOW";
        }

        return OverlapResponse.builder()
                .overlaps(overlapList)
                .dominantBasket(dominantBasket)
                .riskFlag(riskFlag)
                .build();
    }

    private Map<String, Set<String>> getBaskets() {

        Map<String, Set<String>> map =
                new LinkedHashMap<>();

        map.put(
                "TECH_HEAVY",
                Set.of(
                        "AAPL",
                        "MSFT",
                        "GOOGL",
                        "TSLA",
                        "NVDA"
                )
        );

        map.put(
                "FINANCE_HEAVY",
                Set.of(
                        "JPM",
                        "GS",
                        "BAC",
                        "MS",
                        "WFC"
                )
        );

        map.put(
                "BALANCED",
                Set.of(
                        "AAPL",
                        "JPM",
                        "XOM",
                        "JNJ",
                        "TSLA"
                )
        );

        return map;
    }
}
