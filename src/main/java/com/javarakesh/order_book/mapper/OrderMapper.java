package com.javarakesh.order_book.mapper;

import com.javarakesh.order_book.dto.OrderResponse;
import com.javarakesh.order_book.dto.PlaceOrderRequest;
import com.javarakesh.order_book.entity.Order;
import com.javarakesh.order_book.entity.Trader;
import com.javarakesh.order_book.service.TraderService;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(componentModel = "spring")
public abstract class OrderMapper {

    @Autowired
    private TraderService traderService;

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "trader", source = "traderId", qualifiedByName = "mapTrader")
    @Mapping(target = "status", constant = "PENDING")
    public abstract Order toEntity(PlaceOrderRequest request);

    @Mapping(target = "message", constant = "Order placed successfully")
    public abstract OrderResponse toResponse(Order order);

    @Named("mapTrader")
    protected Trader mapTrader(Long traderId) {

        if (traderId == null) {
            return null;
        }
        return traderService.getTraderById(traderId);
    }
}