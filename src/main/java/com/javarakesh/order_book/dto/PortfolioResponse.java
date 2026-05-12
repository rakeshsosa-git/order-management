package com.javarakesh.order_book.dto;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.Map;

@Data
@Builder
public class PortfolioResponse implements Serializable {

    private Long traderId;

    private Map<String, Integer> positions;

    private Map<String, Integer> sectorBreakdown;
}
