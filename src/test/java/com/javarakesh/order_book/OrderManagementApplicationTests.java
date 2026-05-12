package com.javarakesh.order_book;

import com.javarakesh.order_book.dto.OverlapResponse;
import com.javarakesh.order_book.dto.PlaceOrderRequest;
import com.javarakesh.order_book.dto.PortfolioResponse;
import com.javarakesh.order_book.entity.Portfolio;
import com.javarakesh.order_book.entity.Trader;
import com.javarakesh.order_book.enums.OrderStatus;
import com.javarakesh.order_book.enums.OrderType;
import com.javarakesh.order_book.exception.CustomException;
import com.javarakesh.order_book.repository.OrderRepository;
import com.javarakesh.order_book.repository.PortfolioRepository;
import com.javarakesh.order_book.service.OrderService;
import com.javarakesh.order_book.service.PortfolioService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 *
 * Full Integration Test using MockMvc
 *
 */
@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(MockitoExtension.class)
class OrderManagementApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Mock
	private PortfolioRepository portfolioRepository;

	@InjectMocks
	private PortfolioService portfolioService;

	@Mock
	private OrderRepository orderRepository;

	@InjectMocks
	private OrderService orderService;

	// ======================================================
	// 1. PLACE ORDER TEST
	// ======================================================

	@Test
	@DisplayName("Should place BUY order successfully")
	void shouldPlaceBuyOrder() throws Exception {

		PlaceOrderRequest request = new PlaceOrderRequest(1L,"AAPL","TECH",100,OrderType.BUY);

		mockMvc.perform(post("/api/v1/orders")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status",
						is(OrderStatus.PENDING.name())));
	}

	// ======================================================
	// 2. FILL ORDER TEST
	// ======================================================

	@Test
	@DisplayName("Should fill order successfully")
	void shouldFillOrder() throws Exception {

		// Create Order
		PlaceOrderRequest request = new PlaceOrderRequest(1L,"TSLA","TECH",50,OrderType.BUY);

		String response =
				mockMvc.perform(post("/api/v1/orders")
								.contentType(MediaType.APPLICATION_JSON)
								.content(objectMapper.writeValueAsString(request)))
						.andReturn()
						.getResponse()
						.getContentAsString();

		Long orderId =
				objectMapper.readTree(response)
						.get("id")
						.asLong();

		// Fill Order
		mockMvc.perform(
						put("/api/v1/orders/fill/" + orderId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status",
						is(OrderStatus.FILLED.name())));
	}

	// ======================================================
	// 3. CANCEL ORDER TEST
	// ======================================================

	@Test
	@DisplayName("Should cancel order successfully")
	void shouldCancelOrder() throws Exception {

		PlaceOrderRequest request =
				new PlaceOrderRequest(1L,"MSFT","TECH",10,OrderType.BUY);

		String response =
				mockMvc.perform(post("/api/v1/orders")
								.contentType(MediaType.APPLICATION_JSON)
								.content(objectMapper.writeValueAsString(request)))
						.andReturn()
						.getResponse()
						.getContentAsString();

		Long orderId =
				objectMapper.readTree(response)
						.get("id")
						.asLong();

		mockMvc.perform(
						put("/api/v1/orders/cancel/" + orderId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status",
						is(OrderStatus.CANCELLED.name())));
	}

	// ======================================================
	// 4. ORDER NOT FOUND TEST
	// ======================================================

	@Test
	@DisplayName("Should return order not found")
	void shouldReturnOrderNotFound() throws Exception {

		mockMvc.perform(
						put("/api/v1/orders/fill/111"))
				.andExpect(status().isNotFound());
	}

	// ======================================================
	// 5. ORDER REQUEST EXHAUST
	// ======================================================

	@Test
	@DisplayName("Pending order request exhaust")
	void shouldThrowWhenPendingMoreThan3() throws Exception {
		PlaceOrderRequest orderRequest = new PlaceOrderRequest(1L,"AAPL","TECH",100,OrderType.BUY);

		when(orderRepository.countByTraderIdAndStatus(
				1L, OrderStatus.PENDING))
				.thenReturn(3L);


		assertThrows(
				CustomException.class,
				() -> orderService.placeOrder(orderRequest)
		);

	}

	// ======================================================
	// 6. GET PORTFOLIO TEST
	// ======================================================

	@Test
	@DisplayName("Should get portfolio successfully")
	void shouldGetPortfolio() throws Exception {

		List<Portfolio> list = List.of(
				build(1L,"AAPL","TECH",100),
				build(1L,"TSLA","TECH",100)
		);

		when(portfolioRepository.findByTraderId(1L))
				.thenReturn(list);

		PortfolioResponse response =
				portfolioService.getPortfolio(1L);

		assertEquals(1L, response.getTraderId());
		assertEquals(100,
				response.getPositions().get("AAPL"));
		assertEquals(200,
				response.getSectorBreakdown().get("TECH"));
	}

	private Portfolio build(
			Long traderId,
			String stock,
			String sector,
			int qty) {

		Portfolio p = new Portfolio();
		p.setTrader(new Trader(traderId,"Rakesh","rakesh@email.com","9033120133"));
		p.setStock(stock);
		p.setSector(sector);
		p.setQuantity(qty);
		return p;
	}

	// ======================================================
	// 7. OVERLAP TEST
	// ======================================================

	@Test
	@DisplayName("Should get overlap analysis")
	void shouldGetOverlapAnalysis() throws Exception {

		List<Portfolio> list = List.of(
				build(1L,"AAPL","TECH",100),
				build(1L,"TSLA","TECH",100)
		);

		when(portfolioRepository.findByTraderId(1L))
				.thenReturn(list);

		OverlapResponse overlapResponse = portfolioService.getOverlapAnalysis(1L);
		assertEquals(overlapResponse.getDominantBasket(), "TECH_HEAVY");
		assertEquals(overlapResponse.getRiskFlag(), "MEDIUM");

	}

}
