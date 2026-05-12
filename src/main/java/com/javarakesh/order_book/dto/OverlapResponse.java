package com.javarakesh.order_book.dto;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
public class OverlapResponse implements Serializable {
    private List<BasketOverlap> overlaps;
    private String dominantBasket;
    private String riskFlag;
}
