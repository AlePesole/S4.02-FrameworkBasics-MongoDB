# 🍓 Fruit Order API

REST API for managing fruit orders from customers, built with Spring Boot and MongoDB.

## Technologies

- Java 21
- Spring Boot 3.3
- Spring Data MongoDB
- Bean Validation
- Maven

## Project Structure

```
src/main/java/cat/itacademy/s04/t02/n03/fruit/
├── controllers/    # REST endpoints
├── dto/            # Request and response objects
├── exception/      # Custom exceptions and global error handler
├── model/          # MongoDB documents
├── repository/     # Data access layer
└── services/       # Business logic
```

## Data Model

Each order is stored as a single MongoDB document containing an embedded list of items — no separate collections.

```json
{
  "id": "64f3a1b2c3d4e5f6a7b8c9d0",
  "clientName": "John",
  "deliveryDate": "2026-06-10",
  "items": [
    { "fruitName": "Apple", "quantityInKilos": 10 },
    { "fruitName": "Banana", "quantityInKilos": 5 }
  ]
}
```

## Endpoints

| Method | URL | Description | Success |
|--------|-----|-------------|---------|
| POST | `/orders` | Create a new order | 201 |
| GET | `/orders` | Get all orders | 200 |
| GET | `/orders/{id}` | Get an order by id | 200 |
| PUT | `/orders/{id}` | Update an order | 200 |
| DELETE | `/orders/{id}` | Delete an order | 204 |

## Validation Rules

- Client name must not be blank
- Delivery date must be at least tomorrow
- Order must contain at least one item
- Each item must have a name and a positive quantity

## How to Run

### Requirements
- [Docker Desktop](https://www.docker.com/products/docker-desktop/) installed and running
- Java 21
- Maven

### 1. Start MongoDB

```bash
docker compose up -d mongodb
```

MongoDB will be available on `localhost:27017`.

### 2. Start the application

```bash
./mvnw spring-boot:run
```

The API will be available at `http://localhost:8080`.

### 3. Stop MongoDB

```bash
docker compose down
```

## Running the Tests

```bash
./mvnw test
```

Tests use an embedded MongoDB (Flapdoodle) that starts and stops automatically — no Docker needed.

The project includes two levels of testing:

- **`OrderServiceTest`** — business logic with Mockito
- **`OrderControllerIntegrationTest`** — full end-to-end with `@SpringBootTest`
