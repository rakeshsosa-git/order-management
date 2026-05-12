package com.javarakesh.order_book.controller;

import com.javarakesh.order_book.dto.OrderResponse;
import com.javarakesh.order_book.dto.PlaceOrderRequest;
import com.javarakesh.order_book.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(@Valid @RequestBody PlaceOrderRequest request) {
        return new ResponseEntity<>(orderService.placeOrder(request), HttpStatus.CREATED);
    }

    @PutMapping("/fill/{id}")
    public ResponseEntity<OrderResponse> fill(@PathVariable Long id){
        return new ResponseEntity<>(orderService.fillOrder(id),HttpStatus.OK);
    }

    @PutMapping("/cancel/{id}")
    public ResponseEntity<OrderResponse> cancel(@PathVariable Long id){
        return new ResponseEntity<>(orderService.cancelOrder(id),HttpStatus.OK);
    }
}
