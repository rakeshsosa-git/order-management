package com.javarakesh.order_book.service;

import com.javarakesh.order_book.dto.OrderResponse;
import com.javarakesh.order_book.dto.PlaceOrderRequest;
import com.javarakesh.order_book.entity.Order;
import com.javarakesh.order_book.entity.Portfolio;
import com.javarakesh.order_book.enums.OrderStatus;
import com.javarakesh.order_book.enums.OrderType;
import com.javarakesh.order_book.exception.CustomException;
import com.javarakesh.order_book.exception.ResourceNotFoundException;
import com.javarakesh.order_book.mapper.OrderMapper;
import com.javarakesh.order_book.repository.OrderRepository;
import com.javarakesh.order_book.repository.PortfolioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private PortfolioRepository portfolioRepository;

    @Autowired
    private TraderService traderService;

    @Autowired
    private OrderMapper orderMapper;

    public OrderResponse placeOrder(PlaceOrderRequest request) {
        // Check pending order request exhaust limit
        long pending =
                orderRepository.countByTraderIdAndStatus(
                        request.traderId(),
                        OrderStatus.PENDING);

        if (pending >= 3)
            throw new CustomException(
                    "Max 3 pending orders allowed");

        // Verify holding for SELL Order
        if (request.orderType() == OrderType.SELL) {
            Optional<Portfolio> optionalPortfolio =
                    portfolioRepository.findByTraderIdAndStock(
                            request.traderId(),
                            request.stock()
                    );
            if(optionalPortfolio.isEmpty()){
                throw new ResourceNotFoundException(
                        "Trader doesn't hold enough shares");
            }
        }

        Order order = orderMapper.toEntity(request);
        order = orderRepository.save(order);
        OrderResponse orderResponse = orderMapper.toResponse(order);
        orderResponse.setMessage("Order placed successfully");
        return orderResponse;
    }

    public OrderResponse fillOrder(Long id){

        Order order = orderRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("Order not found with id: "+id));

        if(order.getStatus()!=OrderStatus.PENDING)
            throw new CustomException("Only pending orders can be filled");

        // Update portfolio
        updatePortfolio(order);

        order.setStatus(OrderStatus.FILLED);
        order = orderRepository.save(order);
        OrderResponse orderResponse = orderMapper.toResponse(order);
        orderResponse.setMessage("Order filled successfully");
        return orderResponse;
    }

    public OrderResponse cancelOrder(Long id){

        Order order = orderRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("Order not found with id: "+id));

        if(order.getStatus()!=OrderStatus.PENDING)
            throw new CustomException("Only pending orders can be cancelled");

        order.setStatus(OrderStatus.CANCELLED);
        order = orderRepository.save(order);
        OrderResponse orderResponse = orderMapper.toResponse(order);
        orderResponse.setMessage("Order cancelled successfully");
        return orderResponse;
    }

    private void updatePortfolio(Order order) {

        Optional<Portfolio> optionalPortfolio =
                portfolioRepository.findByTraderIdAndStock(
                        order.getTrader().getId(),
                        order.getStock()
                );

        Portfolio portfolio = optionalPortfolio.orElse(null);

        // BUY Order
        if (order.getOrderType() == OrderType.BUY) {

            if (portfolio == null) {
                portfolio = createPortfolio(order);
            } else {
                portfolio.setQuantity(
                        portfolio.getQuantity()
                                + order.getQuantity()
                );
            }

            portfolioRepository.save(portfolio);
        }

        // SELL Order
        else if (order.getOrderType() == OrderType.SELL) {

            if (portfolio == null ||
                    portfolio.getQuantity() < order.getQuantity()) {

                throw new CustomException(
                        "Insufficient holdings for SELL order"
                );
            }

            portfolio.setQuantity(
                    portfolio.getQuantity()
                            - order.getQuantity()
            );

            // If quantity becomes zero, delete row
            if (portfolio.getQuantity() == 0) {
                portfolioRepository.delete(portfolio);
            } else {
                portfolioRepository.save(portfolio);
            }
        }
    }

    private Portfolio createPortfolio(Order order) {
        Portfolio portfolio = new Portfolio();
        portfolio.setTrader(order.getTrader());
        portfolio.setStock(order.getStock());
        portfolio.setSector(order.getSector());
        portfolio.setQuantity(order.getQuantity());
        return portfolio;
    }
}
