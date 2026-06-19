# E-Commerce Spring Boot Application

This is a simple e-commerce application with:

- Customer information storage
- Product catalog
- Order placement
- Payment mode tracking
- HTML, CSS, and JavaScript frontend served by Spring Boot

## Requirements

- Java 17 or newer
- Maven

## Run

```powershell
cd outputs/ecommerce-springboot
mvn spring-boot:run
```

Then open:

```text
http://localhost:8080
```

## API Endpoints

- `GET /api/products`
- `GET /api/customers`
- `POST /api/customers`
- `GET /api/orders`
- `POST /api/orders`

The current version uses in-memory storage, so data resets when the server restarts.
