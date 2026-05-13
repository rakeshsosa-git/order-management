# Order Booking & Portfolio API

Spring Boot backend application for stock trading desk.

## Tech Stack

* Java 17
* Spring Boot 3.x
* Spring Data JPA
* H2 Database
* Redis Cache
* Maven
* JUnit 5
* Mockito
* MapStruct
* Record
---

## Features

1. Place Order
2. Fill Order
3. Cancel Order
4. Get Portfolio
5. Overlap Analysis
6. Validation & Exception Handling
7. Unit / Integration Tests

---

## How to Run

### Prerequisites

* Java 17
* Maven 3.9+

### Steps

```bash
git clone <repo-url>
cd order-management
mvn clean
mvn install
mvn spring-boot:run
```

Application runs on:

```text
http://localhost:8080
```

---

## API Endpoints

### Order APIs

* POST `/api/v1/orders`
* PUT `/api/v1/orders/fill/{id}`
* PUT `/api/v1/orders/cancel/{id}`

### Portfolio APIs

* GET `/api/v1/portfolio/{traderId}`
* GET `/api/v1/portfolio/{traderId}/overlap`

---
## Redis Cache Usage

Redis cache is configured to reduce database calls and improve response time.

Used on:

* GET `/api/v1/portfolio/{traderId}`
* GET `/api/v1/portfolio/{traderId}/overlap`

Example:

```java
@Cacheable(value = "portfolio", key = "#traderId")
public PortfolioResponse getPortfolio(String traderId);

@Cacheable(value = "overlap", key = "#traderId")
public OverlapResponse getOverlapAnalysis(String traderId);
```

- Cache data will be stored in Redis Cloud, and the cache expiry is set to 3 minutes by configuring its value in the property file
- Redis is storing data cloud server so if portfolio related API gives timeout exception then kindly use Java 26
---

## Design Decisions

### Layered Architecture

Used Controller → Service → Repository pattern for maintainability.

### DTO + MapStruct

Used request/response DTOs and MapStruct for clean object mapping.

### Validation

Used Bean Validation annotations.(PlaceOrderRequest.java)

### Exception Handling

Used global exception handler for clean API responses.

---

## Trade-offs

### In-Memory Database

Used H2 for simplicity and quick setup. Can switch to MySQL easily.

### Authentication Not Added

Skipped security/JWT to focus on core business logic.

### Static Benchmark Baskets

- Overlap baskets are hardcoded in service for simplicity. In production these can be DB/config driven.
- Added two predefined entries in the Trader table, and the Order and Portfolio tables are empty.
---

## Testing

Run tests:

```bash
mvn test
```

Includes:

* Unit Tests
* Integration Tests
* Business Rule Tests

---

## Future Improvements

* JWT Security
* Swagger UI
* Kafka events
* CI/CD Pipeline

---
