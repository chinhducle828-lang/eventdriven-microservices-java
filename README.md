# Event-Driven Microservices Architecture

A robust event-driven microservices system built with Spring Boot 3.2, Apache Kafka, Docker, and microservices architecture patterns.

## Architecture Overview

```
┌─────────────┐     ┌──────────────────────────────────────────────────┐
│   Client    │─────▶          API Gateway (Port 8080)                 │
└─────────────┘     │     Spring Cloud Gateway + Rate Limiting         │
                    └────────────┬──────────────────┬──────────────────┘
                                 │                  │
              ┌──────────────────┼──────────────────┼──────────────────┐
              ▼                  ▼                  ▼                  ▼
      ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  ┌──────────────────┐
      │ Order Service│  │Inventory Svc │  │Payment Svc   │  │ Notification Svc │
      │   (8081)     │  │   (8082)     │  │   (8083)     │  │     (8084)       │
      └──────┬───────┘  └──────┬───────┘  └──────┬───────┘  └────────┬─────────┘
             │                 │                 │                   │
             └─────────────────┼─────────────────┼───────────────────┘
                               │                 │
                     ┌─────────▼─────────────────▼──────────┐
                     │         Apache Kafka (9092)           │
                     │     Event Bus / Message Broker        │
                     └───────────────────────────────────────┘
```

## Project Structure

```
event-driven-microservices-java/
├── api-gateway/                           # Spring Cloud Gateway (Routing, Rate Limiting, Security)
│   └── src/main/java/com/microservices/gateway/
├── discovery-service/                     # Eureka Server (Service Discovery)
│   └── src/main/java/com/microservices/discovery/
├── order-service/                         # Order Management Microservice
│   ├── config/                            # Kafka Producer/Consumer Config
│   ├── controller/                        # Order REST Endpoints
│   ├── dto/                               # Order Requests/Responses
│   ├── event/                             # OrderCreatedEvent, OrderCancelledEvent
│   ├── model/                             # Entity (MySQL)
│   ├── repository/                        # JPA Repository
│   └── service/                           # Order Logic & Event Publishing
├── inventory-service/                     # Inventory Management Microservice
│   ├── event/                             # InventoryReservedEvent
│   ├── listener/                          # Kafka Listeners for Order Events
│   └── service/                           # Inventory check & reservation
├── payment-service/                       # Payment Processing Microservice
│   ├── event/                             # PaymentProcessedEvent, PaymentFailedEvent
│   └── listener/                          # Listen to Kafka events
├── notification-service/                  # Notification Microservice
│   └── listener/                          # Listen to events for Email/SMS
├── common-events/                         # Shared Event DTOs & Schemas
├── docker-compose.yml                     # Kafka, Zookeeper, RabbitMQ, MySQL, Redis
└── README.md
```

## Tech Stack

| Component              | Technology                          |
|------------------------|-------------------------------------|
| **Framework**          | Spring Boot 3.2, Spring Cloud 2023  |
| **Java Version**       | Java 17                             |
| **Service Discovery**  | Netflix Eureka                      |
| **API Gateway**        | Spring Cloud Gateway                |
| **Event Broker**       | Apache Kafka                        |
| **Message Queue**      | RabbitMQ (alternative)              |
| **Database**           | MySQL 8.0 (per service)             |
| **Caching**            | Redis (Rate Limiting)              |
| **Build Tool**         | Maven                               |
| **Containerization**   | Docker, Docker Compose              |
| **ORM**                | JPA / Hibernate                     |

## Services & Ports

| Service               | Port  | Description                              |
|-----------------------|-------|------------------------------------------|
| Discovery Service     | 8761  | Eureka Service Registry                  |
| API Gateway           | 8080  | Spring Cloud Gateway (entry point)       |
| Order Service         | 8081  | Order CRUD + Event Publishing            |
| Inventory Service     | 8082  | Inventory check & reservation            |
| Payment Service       | 8083  | Payment processing                       |
| Notification Service  | 8084  | Email/SMS notifications                  |
| Kafka                 | 9092  | Event streaming platform                 |
| RabbitMQ              | 5672  | Message queue (alternative)              |
| Redis                 | 6379  | Rate limiting cache                      |

## Event Flow (Saga Pattern)

```
Order Service ──▶ OrderCreatedEvent ──▶ Inventory Service
                                              │
                                              ▼
                                    InventoryReservedEvent
                                              │
                                              ▼
                                    Payment Service
                                              │
                                    ┌─────────┴──────────┐
                                    ▼                     ▼
                           PaymentProcessed      PaymentFailed
                                    │                     │
                                    ▼                     ▼
                          Notification Service    Notification Service
                           (Order Confirmed)       (Payment Failed)
```

### Kafka Topics

| Topic                        | Producer             | Consumers                           |
|------------------------------|----------------------|-------------------------------------|
| `order-created-events`       | Order Service        | Inventory Service, Notification Svc |
| `order-cancelled-events`     | Order Service        | Inventory Service, Notification Svc |
| `inventory-reserved-events`  | Inventory Service    | Payment Service                     |
| `payment-processed-events`   | Payment Service      | Notification Service                |
| `payment-failed-events`      | Payment Service      | Notification Service                |

## Prerequisites

- **Java 17+** (JDK)
- **Maven 3.8+**
- **Docker Desktop** (for running infrastructure)
- **IDE** (IntelliJ IDEA, VS Code, or Eclipse)

## Getting Started

### 1. Start Infrastructure with Docker

```bash
docker-compose up -d
```

This starts:
- Zookeeper & Kafka (port 9092)
- RabbitMQ (port 5672, management: 15672)
- Redis (port 6379)
- MySQL databases (ports 3307, 3308, 3309)

### 2. Build the Project

```bash
mvn clean install -DskipTests
```

### 3. Start Services (in order)

Start the services in this order:

```bash
# 1. Discovery Service
cd discovery-service && mvn spring-boot:run

# 2. API Gateway
cd api-gateway && mvn spring-boot:run

# 3. Order Service
cd order-service && mvn spring-boot:run

# 4. Inventory Service
cd inventory-service && mvn spring-boot:run

# 5. Payment Service
cd payment-service && mvn spring-boot:run

# 6. Notification Service
cd notification-service && mvn spring-boot:run
```

### 4. Test the System

#### Create an Order
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "CUST001",
    "customerEmail": "customer@example.com",
    "items": [
      {
        "productId": "PROD001",
        "productName": "Laptop",
        "quantity": 1,
        "price": 999.99
      }
    ]
  }'
```

#### Get All Orders
```bash
curl http://localhost:8080/api/orders
```

#### Get Order by ID
```bash
curl http://localhost:8080/api/orders/{orderId}
```

#### Cancel an Order
```bash
curl -X POST "http://localhost:8080/api/orders/{orderId}/cancel?reason=Out+of+stock"
```

#### Check Eureka Dashboard
- Open: http://localhost:8761

## Database Configuration

Each microservice uses its own MySQL database:

| Service           | Database        | Port  |
|-------------------|-----------------|-------|
| Order Service     | `order_db`      | 3307  |
| Inventory Service | `inventory_db`  | 3308  |
| Payment Service   | `payment_db`    | 3309  |

**Credentials:** `root / root`

## Key Features

- ✅ **Event-Driven Architecture** - Asynchronous communication via Kafka
- ✅ **Service Discovery** - Dynamic service registration with Eureka
- ✅ **API Gateway** - Centralized routing, rate limiting, and retry
- ✅ **Saga Pattern** - Distributed transaction coordination
- ✅ **CQRS Ready** - Separate read/write models (extensible)
- ✅ **Per-Service Database** - Database-per-service pattern
- ✅ **Dockerized** - All infrastructure in containers
- ✅ **Optimistic Locking** - Inventory concurrency control with JPA Version

## Monitoring

- **Eureka Dashboard:** http://localhost:8761
- **RabbitMQ Management:** http://localhost:15672 (guest/guest)
- **Service Health:** http://localhost:{port}/actuator/health

## License

MIT