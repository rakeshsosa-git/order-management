package com.javarakesh.order_book.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;

@Data
@AllArgsConstructor
public class BasketOverlap implements Serializable {
    private String basket;
    private String overlap;
}
