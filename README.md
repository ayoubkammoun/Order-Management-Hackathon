# 📦 Order Management System

A modern, event-driven fullstack application demonstrating **Hexagonal Architecture**, **Event-Driven Design**, and best practices in software development.

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-green.svg)](https://spring.io/projects/spring-boot)
[![Angular](https://img.shields.io/badge/Angular-17-red.svg)](https://angular.io/)
[![MongoDB](https://img.shields.io/badge/MongoDB-7.0-green.svg)](https://www.mongodb.com/)
[![Kafka](https://img.shields.io/badge/Kafka-4.1-black.svg)](https://kafka.apache.org/)

---

## 📚 Documentation

- **[🐳 Docker Guide](DOCKER_GUIDE.md)** - Complete guide for running, monitoring, and managing the application
- **[🔧 How It Works](HOW_IT_WORKS.md)** - Technical explanation of architecture, data flow, and components
- **[🏗️ Architecture](ARCHITECTURE.md)** - Detailed architecture documentation and design patterns

## ⚡ Quick Start

```bash
# 1. Start Docker services
docker compose up -d

# 2. Start backend (in new terminal)
cd backend
mvn spring-boot:run

# 3. Start frontend (in new terminal)
cd frontend
npm install
ng serve

# 4. Open browser
open http://localhost:4200
```

For detailed instructions, see **[Docker Guide](DOCKER_GUIDE.md)**.

---

## 🏗️ Architecture Overview

### Backend - Clean Hexagonal Architecture (Ports & Adapters)

```
src/main/java/com/order/management/
│
├── domain/                          # 🎯 DOMAIN LAYER (Pure Business Logic)
│   ├── model/                       # Entities & Value Objects
│   │   ├── Order.java              # Aggregate Root with business rules
│   │   ├── OrderItem.java          # Value Object
│   │   ├── OrderStatus.java        # Enum
│   │   └── Product.java            # Entity
│   ├── service/                     # Domain Services (Use Case Implementations)
│   │   └── OrderService.java       # Implements all use cases
│   ├── exception/                   # Domain Exceptions
│   │   ├── OrderNotFoundException.java
│   │   └── InvalidOrderException.java
│   └── port/                        # 🔌 Port Interfaces
│       ├── in/                      # Input Ports (Use Cases)
│       │   ├── CreateOrderUseCase.java
│       │   ├── GetOrderUseCase.java
│       │   └── UpdateOrderStatusUseCase.java
│       └── out/                     # Output Ports (Secondary Ports)
│           ├── OrderRepository.java
│           ├── ProductRepository.java
│           └── EventPublisher.java
│
├── application/                     # 🚀 APPLICATION LAYER
│   └── OrderManagementApplication.java  # Main Spring Boot application
│
└── infrastructure/                  # 🔧 INFRASTRUCTURE LAYER (Adapters)
    ├── adapter/
    │   ├── in/                      # 📥 Input Adapters (Primary/Driving)
    │   │   ├── rest/               # REST API
    │   │   │   ├── OrderController.java
    │   │   │   ├── ProductController.java
    │   │   │   ├── OrderDtoMapper.java
    │   │   │   ├── GlobalExceptionHandler.java
    │   │   │   └── dto/            # Request/Response DTOs
    │   │   └── kafka/              # Kafka Consumer
    │   │       └── KafkaEventConsumer.java
    │   │
    │   └── out/                     # 📤 Output Adapters (Secondary/Driven)
    │       ├── persistence/        # Database Adapter
    │       │   ├── MongoOrderRepository.java
    │       │   ├── OrderRepositoryAdapter.java  # Implements OrderRepository port
    │       │   ├── OrderEntity.java
    │       │   ├── OrderMapper.java
    │       │   └── ...
    │       └── messaging/          # Event Adapter
    │           └── KafkaEventPublisher.java  # Implements EventPublisher port
    │
    └── config/                      # Configuration
        ├── KafkaConfig.java
        └── DataInitializer.java
```

**Key Principles:**
- **🎯 Domain First**: Business logic has ZERO framework dependencies
- **🔌 Ports & Adapters**: Domain defines interfaces (ports), infrastructure implements them (adapters)
- **⬅️ Dependency Inversion**: All dependencies point inward to the domain
- **✅ Testability**: Domain can be tested in complete isolation
- **🔄 Flexibility**: Easy to swap implementations (MongoDB → PostgreSQL, Kafka → RabbitMQ)
- **🏛️ Clean Architecture**: Clear separation between business logic and technical concerns

**Dependency Flow:**
```
Infrastructure (Adapters) ──→ Domain (Ports & Models)
      ❌ NOT ←──
```

The domain layer never depends on infrastructure!

### How Hexagonal Architecture Works in This Project

**Example: Creating an Order**

1. **REST Controller (Input Adapter)** receives HTTP request
   ```java
   @PostMapping
   public ResponseEntity<OrderResponse> createOrder(@RequestBody CreateOrderRequest request) {
       Order order = mapper.toDomain(request);  // DTO → Domain
       Order created = createOrderUseCase.createOrder(order);  // Calls use case
       return ResponseEntity.ok(mapper.toResponse(created));  // Domain → DTO
   }
   ```

2. **Domain Service (Use Case Implementation)** orchestrates business logic
   ```java
   public Order createOrder(Order order) {
       validateOrder(order);  // Business validation
       Order saved = orderRepository.save(order);  // Calls output port
       eventPublisher.publishOrderCreated(saved);  // Calls output port
       return saved;
   }
   ```

3. **Output Adapters** handle infrastructure concerns
   - **OrderRepositoryAdapter**: Saves to MongoDB
   - **KafkaEventPublisher**: Publishes event to Kafka

**Key Insight**: The domain service knows nothing about HTTP, MongoDB, or Kafka. It only knows about interfaces (ports). This makes the business logic:
- ✅ Testable without databases or message brokers
- ✅ Portable across frameworks
- ✅ Easy to understand and maintain

### Frontend - Angular with RxJS

- **Modular Structure**: Standalone components with clear separation of concerns
- **Reactive Programming**: RxJS for state management and async operations
- **Type Safety**: TypeScript with strict mode
- **Smart/Dumb Components**: Clear separation between container and presentational components

## 🚀 Technology Stack

### Backend
- **Java 17** with Spring Boot 3.2.1
- **MongoDB** for persistence
- **Apache Kafka** for event-driven architecture
- **MapStruct** for object mapping
- **JUnit 5** & Mockito for testing
- **Lombok** for boilerplate reduction

### Frontend
- **Angular 17** with standalone components
- **RxJS 7.8** for reactive programming
- **TypeScript 5.2** with strict mode
- **Reactive Forms** for form management
- **HttpClient** for API communication

## 📋 Prerequisites

- **Docker** and **Docker Compose**
- **Java 17** or higher
- **Maven 3.6+**
- **Node.js 18+** and npm

---

## 🎯 TL;DR - Complete Startup Commands

```bash
# 1️⃣ Start Docker (MongoDB + Kafka + Zookeeper)
docker-compose up -d
sleep 15  # Wait for containers to be healthy

# 2️⃣ Start Backend
cd backend
mvn spring-boot:run &  # Runs in background

# 3️⃣ Start Frontend
cd ../frontend
npm start

# 4️⃣ Open Browser
# http://localhost:4200

# 5️⃣ Check everything is working
curl http://localhost:8080/api/orders
docker exec kafka kafka-topics --bootstrap-server kafka:29092 --list
```

## 🚀 Quick Start - Complete Step-by-Step Guide

> **⚠️ IMPORTANT: Follow these steps IN ORDER**
>
> The correct startup sequence is:
> 1. **Docker containers first** (MongoDB + Kafka + Zookeeper)
> 2. **Backend second** (waits for Docker to be ready)
> 3. **Frontend last** (waits for backend API)

---

### Step 1: Start Docker Infrastructure (MUST BE FIRST)

Start MongoDB, Zookeeper, and Kafka:

```bash
# From project root
docker-compose up -d
```

**This automatically:**
- ✅ Starts MongoDB on port 27017
- ✅ Starts Zookeeper on port 2181
- ✅ Starts Kafka on port 9092
- ✅ Creates `order-events` topic with 3 partitions

**Verify containers are healthy (wait ~10-15 seconds):**
```bash
docker-compose ps

# Expected output: All containers should show "healthy" status
```

**Verify Kafka topic was created:**
```bash
docker exec kafka kafka-topics --bootstrap-server kafka:29092 --list

# Expected output:
# __consumer_offsets
# order-events
```

---

### Step 2: Start the Backend

```bash
cd backend

# Build the project (first time or after changes)
mvn clean install

# Run the application
mvn spring-boot:run

# Backend will start on http://localhost:8080
# ✨ 6 sample orders are automatically created on first run!
```

**You should see in logs:**
- ✅ Connected to MongoDB
- ✅ Connected to Kafka (localhost:9092)
- ✅ Kafka consumer subscribed to `order-events` topic
- ✅ Sample orders created (if `app.data.init.enabled=true`)

**Note**: Sample orders are auto-created for demos. Disable with `app.data.init.enabled=false` in production.

---

### Step 3: Start the Frontend

```bash
cd frontend

# Install dependencies (first time only)
npm install

# Start the development server
npm start

# Frontend will start on http://localhost:4200
```

**Open your browser:** http://localhost:4200

---

## 🔍 Monitoring & Debugging Commands

### Check MongoDB Database

**Option 1: Using mongosh (MongoDB Shell)**
```bash
# Connect to MongoDB
docker exec -it mongodb mongosh

# Switch to database
use order_management

# View all orders
db.orders.find().pretty()

# Count orders
db.orders.countDocuments()

# Find orders by status
db.orders.find({status: "PENDING"}).pretty()

# Find orders by customer email
db.orders.find({customerEmail: "john.doe@example.com"}).pretty()

# Exit
exit
```

**Option 2: Using MongoDB Compass (GUI)**
- Connection string: `mongodb://localhost:27017`
- Database: `order_management`
- Collection: `orders`

**Option 3: Using curl (via API)**
```bash
# Get all orders
curl http://localhost:8080/api/orders | jq

# Get specific order
curl http://localhost:8080/api/orders/{orderId} | jq

# Get orders by customer email
curl http://localhost:8080/api/orders/customer/john.doe@example.com | jq
```

---

### Check Kafka Topics & Messages

**List all topics:**
```bash
docker exec kafka kafka-topics --bootstrap-server kafka:29092 --list
```

**Describe order-events topic:**
```bash
docker exec kafka kafka-topics --bootstrap-server kafka:29092 --describe --topic order-events
```

**Consume messages from beginning:**
```bash
docker exec kafka kafka-console-consumer \
  --bootstrap-server kafka:29092 \
  --topic order-events \
  --from-beginning \
  --property print.timestamp=true \
  --property print.key=true
```

**Consume only new messages (real-time):**
```bash
docker exec kafka kafka-console-consumer \
  --bootstrap-server kafka:29092 \
  --topic order-events \
  --property print.timestamp=true \
  --property print.key=true
```

**Check consumer groups:**
```bash
# List all consumer groups
docker exec kafka kafka-consumer-groups --bootstrap-server kafka:29092 --list

# Describe your application's consumer group
docker exec kafka kafka-consumer-groups \
  --bootstrap-server kafka:29092 \
  --describe \
  --group order-management-group
```

---

### View Container Logs

**Kafka logs:**
```bash
docker logs kafka

# Follow logs in real-time
docker logs -f kafka

# Last 100 lines
docker logs --tail 100 kafka
```

**MongoDB logs:**
```bash
docker logs mongodb

# Follow logs in real-time
docker logs -f mongodb
```

**All containers:**
```bash
docker-compose logs

# Follow all logs
docker-compose logs -f

# Specific service logs
docker-compose logs kafka
docker-compose logs mongodb
```

**Backend application logs:**
```bash
# Logs are shown in the terminal where you ran mvn spring-boot:run
# Look for:
# - Kafka producer messages: "Publishing order event..."
# - Kafka consumer messages: "Received order event..."
# - Order creation: "Creating sample orders..."
```

---

### Restart Everything (Clean State)

```bash
# Stop all containers
docker-compose down

# Remove volumes (clears MongoDB data)
docker-compose down -v

# Start fresh
docker-compose up -d

# Wait for containers to be healthy
sleep 15

# Verify
docker-compose ps
docker exec kafka kafka-topics --bootstrap-server kafka:29092 --list

# Restart backend
cd backend
mvn spring-boot:run
```

## 🎯 Features

### Core Functionality

1. **Create Order**: Submit orders with customer details and multiple items
2. **View Orders**: List all orders with filtering by status
3. **Update Status**: Change order status following business rules
4. **Event Publishing**: Automatic Kafka events on order changes
5. **Event Consumption**: Consumer logs events and simulates notifications

### Business Rules

**Status Transitions:**
- `PENDING` → `CONFIRMED` or `CANCELLED`
- `CONFIRMED` → `PROCESSING` or `CANCELLED`
- `PROCESSING` → `SHIPPED` or `CANCELLED`
- `SHIPPED` → `DELIVERED`
- `DELIVERED` and `CANCELLED` are terminal states

### API Endpoints

```
POST   /api/orders              - Create a new order
GET    /api/orders              - Get all orders
GET    /api/orders/{id}         - Get order by ID
GET    /api/orders/customer/{email} - Get orders by customer email
PATCH  /api/orders/{id}/status  - Update order status
```

## 🧪 Running Tests

### Backend Tests

```bash
cd backend
mvn test

# Run specific test
mvn test -Dtest=OrderTest
mvn test -Dtest=CreateOrderUseCaseTest
```

### Frontend Tests

```bash
cd frontend
npm test
```

## 📊 Kafka Event Details

### Topic Strategy
- **Topic**: `order-events`
- **Partitions**: 3 (for scalability)
- **Partition Key**: Order ID (ensures ordering per order)
- **Event Types**: `ORDER_CREATED`, `ORDER_UPDATED`, `ORDER_CANCELLED`

### Error Handling
- **Producer**: Configured with `acks=all` and `retries=3` for reliability
- **Consumer**: Uses `ErrorHandlingDeserializer` for resilience
- **Idempotence**: Producer idempotence enabled

## 💾 MongoDB Data Model

### Database Design

**Collection**: `orders`

**Indexes**:
- `customerEmail` - For customer order lookup
- `status` - For status filtering
- `createdAt` - For temporal queries

**Design Choices**:
- **Embedding**: Order items are embedded (1-to-few relationship)
- **No Referencing**: Keeps queries simple and performant
- **Denormalization**: Customer info is duplicated for query performance

## 🏛️ Architecture Decisions

### Backend: Why Clean Hexagonal Architecture?

1. **Domain Protection**: Business logic is pure Java with ZERO framework dependencies
   - No Spring annotations in domain models
   - No JPA/MongoDB annotations in domain
   - No Jackson annotations in domain
   - Domain survives any framework migration

2. **Framework Independence**: Can switch from Spring to Quarkus, Micronaut, or Jakarta EE
   - Only infrastructure layer knows about Spring
   - Domain layer is framework-agnostic
   - Application can run without Spring Boot

3. **Adapter Swapping**: Replace implementations without touching domain
   - MongoDB → PostgreSQL: Change only `OrderRepositoryAdapter`
   - Kafka → RabbitMQ: Change only `KafkaEventPublisher`
   - REST → GraphQL: Add new input adapter
   - Domain code remains unchanged

4. **Clear Boundaries**: Explicit separation between "what" and "how"
   - **Domain (What)**: Business rules, validation, calculations
   - **Infrastructure (How)**: HTTP, databases, messaging, serialization
   - Ports define the contracts

5. **Testability**: Each layer can be tested independently
   - Domain: Pure unit tests with mocks
   - Use Cases: Test business flows
   - Adapters: Integration tests
   - No need to start Spring for domain tests

6. **Maintainability**: Changes are localized
   - Business rule change → Domain layer only
   - Database change → Persistence adapter only
   - API change → REST adapter only
   - No ripple effects across layers

### Frontend: Why RxJS State Management?

1. **Lightweight**: No need for NgRx for this scale
2. **Reactive**: Natural fit with Angular's architecture
3. **Cacheable**: BehaviorSubject provides local state cache
4. **Composable**: Easy to combine multiple streams

### Event-Driven: Why Kafka?

1. **Decoupling**: Services don't need to know about each other
2. **Scalability**: Can add consumers without changing producers
3. **Audit Trail**: Events provide complete history
4. **Reliability**: Persistent message queue with replay capability

## 📁 Project Structure

```
.
├── backend/
│   ├── src/main/java/com/order/management/
│   │   │
│   │   ├── domain/                              # 🎯 DOMAIN LAYER
│   │   │   ├── model/                           # Core Business Entities
│   │   │   │   ├── Order.java                  # Aggregate Root
│   │   │   │   ├── OrderItem.java              # Value Object
│   │   │   │   ├── OrderStatus.java            # Status Enum
│   │   │   │   └── Product.java                # Product Entity
│   │   │   ├── service/                         # Domain Services
│   │   │   │   └── OrderService.java           # Use Case Implementation
│   │   │   ├── exception/                       # Domain Exceptions
│   │   │   │   ├── OrderNotFoundException.java
│   │   │   │   └── InvalidOrderException.java
│   │   │   └── port/                            # 🔌 Port Interfaces
│   │   │       ├── in/                          # Input Ports (Use Cases)
│   │   │       │   ├── CreateOrderUseCase.java
│   │   │       │   ├── GetOrderUseCase.java
│   │   │       │   └── UpdateOrderStatusUseCase.java
│   │   │       └── out/                         # Output Ports
│   │   │           ├── OrderRepository.java
│   │   │           ├── ProductRepository.java
│   │   │           └── EventPublisher.java
│   │   │
│   │   ├── application/                         # 🚀 APPLICATION LAYER
│   │   │   └── OrderManagementApplication.java # Spring Boot Entry Point
│   │   │
│   │   └── infrastructure/                      # 🔧 INFRASTRUCTURE LAYER
│   │       ├── adapter/
│   │       │   ├── in/                          # 📥 Input Adapters
│   │       │   │   ├── rest/                   # REST API
│   │       │   │   │   ├── OrderController.java
│   │       │   │   │   ├── ProductController.java
│   │       │   │   │   ├── OrderDtoMapper.java
│   │       │   │   │   ├── GlobalExceptionHandler.java
│   │       │   │   │   ├── ErrorResponse.java
│   │       │   │   │   └── dto/
│   │       │   │   │       ├── CreateOrderRequest.java
│   │       │   │   │       ├── UpdateOrderStatusRequest.java
│   │       │   │   │       ├── OrderResponse.java
│   │       │   │   │       └── OrderItemResponse.java
│   │       │   │   └── kafka/                  # Kafka Consumer
│   │       │   │       ├── KafkaConsumer.java
│   │       │   │       └── KafkaEventConsumer.java
│   │       │   │
│   │       │   └── out/                         # 📤 Output Adapters
│   │       │       ├── persistence/            # Database Adapter
│   │       │       │   ├── MongoOrderRepository.java
│   │       │       │   ├── MongoProductRepository.java
│   │       │       │   ├── OrderRepositoryAdapter.java
│   │       │       │   ├── ProductRepositoryAdapter.java
│   │       │       │   ├── OrderEntity.java
│   │       │       │   ├── OrderItemEntity.java
│   │       │       │   ├── OrderMapper.java
│   │       │       │   ├── entity/
│   │       │       │   │   └── ProductEntity.java
│   │       │       │   └── mapper/
│   │       │       │       └── ProductMapper.java
│   │       │       └── messaging/              # Kafka Producer Adapter
│   │       │           ├── KafkaEventPublisher.java
│   │       │           └── event/
│   │       │               ├── OrderEvent.java
│   │       │               └── OrderItemEvent.java
│   │       └── config/                          # Configuration
│   │           ├── KafkaConfig.java
│   │           └── DataInitializer.java
│   │
│   ├── src/test/java/                           # Tests
│   │   └── com/order/management/
│   │       ├── domain/                          # Domain Unit Tests
│   │       ├── application/                     # Use Case Tests
│   │       └── infrastructure/                  # Adapter Integration Tests
│   └── pom.xml
│
├── frontend/
│   ├── src/
│   │   ├── app/
│   │   │   ├── components/
│   │   │   │   ├── create-order/               # Order creation form
│   │   │   │   └── order-list/                 # Orders display & management
│   │   │   ├── app.component.ts                # Root component
│   │   │   └── app.config.ts                   # App configuration
│   │   ├── services/
│   │   │   └── order.service.ts                # HTTP & state management
│   │   ├── models/
│   │   │   └── order.model.ts                  # TypeScript interfaces
│   │   ├── main.ts                             # Bootstrap
│   │   ├── index.html
│   │   └── styles.css
│   └── package.json
│
├── docker-compose.yml                           # Docker services
├── ARCHITECTURE.md                              # Detailed architecture docs
├── HOW_IT_WORKS.md                             # Technical explanation
└── README.md                                    # This file
```

## 🔍 Code Quality Highlights

### Backend

✅ **Clean Hexagonal Architecture**: Domain is 100% framework-independent
✅ **SOLID Principles**:
   - Single Responsibility: Each class has one job
   - Open/Closed: Open for extension via ports, closed for modification
   - Liskov Substitution: Adapters are interchangeable
   - Interface Segregation: Focused use case interfaces
   - Dependency Inversion: Dependencies point inward to abstractions
✅ **Ports & Adapters Pattern**: Clear separation between business logic and infrastructure
✅ **Domain-Driven Design (DDD)**:
   - Aggregate Roots (Order)
   - Value Objects (OrderItem)
   - Domain Services (OrderService)
   - Domain Events (via EventPublisher)
✅ **Error Handling**: Global exception handler with proper HTTP status codes
✅ **Validation**: Multi-layer validation
   - Domain-level: Business rule validation in entities
   - DTO-level: Input validation with Jakarta Validation
✅ **Testing**: Comprehensive test strategy
   - Domain unit tests (no Spring needed)
   - Use case tests
   - Adapter integration tests
✅ **Logging**: Structured logging with SLF4J
✅ **Separation of Concerns**: Business logic completely isolated from technical details

### Frontend

✅ **Reactive Patterns**: RxJS for async operations and state
✅ **Type Safety**: Strict TypeScript configuration
✅ **Form Validation**: Reactive forms with validators
✅ **Error Handling**: User-friendly error messages
✅ **Performance**: Change detection optimization with trackBy
✅ **Accessibility**: Semantic HTML and proper labels

## 🚦 Testing the Application - Complete Workflow

### End-to-End Testing Flow

#### 1. **Create an Order via Frontend**

Open http://localhost:4200 and:
- Fill in customer name and email
- Add one or more items (product name, quantity, price)
- Click "Create Order"

#### 2. **Verify in Backend Logs**

You should see:
```
Publishing order event: ORDER_CREATED for order: <order-id>
Received order event: OrderEvent[type=ORDER_CREATED, ...]
```

#### 3. **Verify Order in MongoDB**

```bash
docker exec -it mongodb mongosh

use order_management
db.orders.find().pretty()

# You should see your new order with status: PENDING
```

#### 4. **Verify Event in Kafka**

```bash
docker exec kafka kafka-console-consumer \
  --bootstrap-server kafka:29092 \
  --topic order-events \
  --from-beginning \
  --max-messages 10
```

You should see JSON events like:
```json
{
  "orderId": "...",
  "eventType": "ORDER_CREATED",
  "status": "PENDING",
  "customerName": "...",
  "timestamp": "..."
}
```

#### 5. **View Order in Frontend**

- Order appears in the list on the right side
- Status shows as `PENDING`
- All items are displayed

#### 6. **Update Order Status**

Click the status transition buttons:
- `PENDING` → Click "Confirm" → Status becomes `CONFIRMED`
- `CONFIRMED` → Click "Process" → Status becomes `PROCESSING`
- `PROCESSING` → Click "Ship" → Status becomes `SHIPPED`
- `SHIPPED` → Click "Deliver" → Status becomes `DELIVERED`

After each transition:
1. **Backend logs** show the event publication
2. **MongoDB** reflects the updated status
3. **Kafka** has a new event (`ORDER_UPDATED`)
4. **Consumer logs** show event processing

#### 7. **Verify Complete Event Stream**

```bash
# See all events for all orders
docker exec kafka kafka-console-consumer \
  --bootstrap-server kafka:29092 \
  --topic order-events \
  --from-beginning
```

You should see a complete audit trail:
- `ORDER_CREATED` events
- `ORDER_UPDATED` events for status changes
- `ORDER_CANCELLED` events (if any)

---

### Quick Verification Checklist

After starting everything, verify each component:

```bash
# ✅ 1. Docker containers are healthy
docker-compose ps

# ✅ 2. Kafka topic exists
docker exec kafka kafka-topics --bootstrap-server kafka:29092 --list

# ✅ 3. Backend is running
curl http://localhost:8080/api/orders

# ✅ 4. MongoDB has data
docker exec -it mongodb mongosh --eval "db.getSiblingDB('order_management').orders.countDocuments()"

# ✅ 5. Consumer group is active
docker exec kafka kafka-consumer-groups \
  --bootstrap-server kafka:29092 \
  --describe \
  --group order-management-group

# ✅ 6. Frontend is accessible
curl http://localhost:4200
```

---

### Testing Specific Scenarios

**Test 1: Create Order via API**
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "Jane Smith",
    "customerEmail": "jane@example.com",
    "items": [
      {
        "productName": "Laptop",
        "quantity": 1,
        "price": 999.99
      }
    ]
  }' | jq
```

**Test 2: Get Orders by Customer**
```bash
curl http://localhost:8080/api/orders/customer/jane@example.com | jq
```

**Test 3: Update Order Status**
```bash
curl -X PATCH http://localhost:8080/api/orders/{orderId}/status \
  -H "Content-Type: application/json" \
  -d '{"newStatus": "CONFIRMED"}' | jq
```

**Test 4: Invalid Status Transition (should fail)**
```bash
# Try to go from PENDING directly to SHIPPED (invalid)
curl -X PATCH http://localhost:8080/api/orders/{orderId}/status \
  -H "Content-Type: application/json" \
  -d '{"newStatus": "SHIPPED"}' | jq

# Expected: 400 Bad Request with error message
```

## 🎥 Video Presentation Topics

For your video demonstration, cover:

1. **Architecture Overview** (3-4 minutes)
   - Hexagonal architecture layers
   - Dependency flow
   - Event-driven integration

2. **Code Walkthrough** (4-5 minutes)
   - Domain model and use cases
   - Adapter implementations
   - Angular service with RxJS

3. **Demo** (4-5 minutes)
   - Create order
   - Show real-time list update
   - Update status
   - Show Kafka events in logs

4. **Technical Decisions** (2-3 minutes)
   - Why hexagonal architecture
   - Kafka partitioning strategy
   - MongoDB embedding vs referencing

## 🔧 Troubleshooting

### Docker Containers Won't Start

**Check if ports are already in use:**
```bash
# Check if ports are available
lsof -i :9092   # Kafka
lsof -i :27017  # MongoDB
lsof -i :2181   # Zookeeper

# If ports are in use, stop the conflicting services or change ports in docker-compose.yml
```

**Restart containers:**
```bash
docker-compose down
docker-compose up -d
```

**Check container health:**
```bash
docker-compose ps
docker logs kafka
docker logs mongodb
```

---

### Kafka Topic Not Created

**Verify topic exists:**
```bash
docker exec kafka kafka-topics --bootstrap-server kafka:29092 --list
```

**If topic is missing, create it manually:**
```bash
docker exec kafka kafka-topics \
  --bootstrap-server kafka:29092 \
  --create \
  --if-not-exists \
  --topic order-events \
  --replication-factor 1 \
  --partitions 3
```

**Check kafka-init logs:**
```bash
docker logs kafka-init
```

---

### Backend Won't Connect to Kafka

**Error: "Connection to node -1 (localhost/127.0.0.1:9092) could not be established"**

**Solution 1:** Ensure Docker containers are running
```bash
docker-compose ps
# All containers should show "healthy" status
```

**Solution 2:** Wait for Kafka to be fully ready
```bash
# Kafka takes ~10-15 seconds to start
# Check if Kafka is ready:
docker exec kafka kafka-broker-api-versions --bootstrap-server localhost:9092
```

**Solution 3:** Verify Kafka configuration in application.yml
```yaml
spring:
  kafka:
    bootstrap-servers: localhost:9092  # Correct for backend running on host
```

---

### Backend Won't Connect to MongoDB

**Error: "Exception opening socket" or "Connection refused"**

**Check MongoDB is running:**
```bash
docker ps | grep mongodb
docker logs mongodb
```

**Test MongoDB connection:**
```bash
docker exec -it mongodb mongosh --eval "db.adminCommand('ping')"
```

**Verify connection in application.yml:**
```yaml
spring:
  data:
    mongodb:
      host: localhost
      port: 27017
      database: order_management
```

---

### Backend Won't Start

**Common issues:**

1. **Port 8080 already in use:**
   ```bash
   lsof -i :8080
   # Kill the process or change port in application.yml
   ```

2. **MongoDB not running:**
   ```bash
   docker-compose up -d mongodb
   ```

3. **Kafka not running:**
   ```bash
   docker-compose up -d kafka
   ```

4. **Check Java version:**
   ```bash
   java -version
   # Should be 17 or higher
   ```

5. **Clean and rebuild:**
   ```bash
   cd backend
   mvn clean install
   mvn spring-boot:run
   ```

---

### Frontend Won't Start

**Clear npm cache and reinstall:**
```bash
cd frontend
npm cache clean --force
rm -rf node_modules package-lock.json
npm install
npm start
```

**Check Node version:**
```bash
node -v   # Should be 18+
npm -v    # Should be 9+
```

**Port 4200 already in use:**
```bash
lsof -i :4200
# Kill the process or change port: ng serve --port 4201
```

---

### CORS Errors

Backend has CORS configured for `http://localhost:4200`

**If using a different port:**
```java
// Update in OrderController.java
@CrossOrigin(origins = "http://localhost:YOUR_PORT")
```

---

### No Data Showing in Frontend

1. **Check backend is running:** http://localhost:8080/api/orders
2. **Check MongoDB has data:**
   ```bash
   docker exec -it mongodb mongosh
   use order_management
   db.orders.find().count()
   ```
3. **Check browser console for errors** (F12)
4. **Verify API endpoint in service:**
   ```typescript
   // frontend/src/services/order.service.ts
   private apiUrl = 'http://localhost:8080/api/orders';
   ```

---

### Kafka Events Not Being Consumed

**Check consumer group:**
```bash
docker exec kafka kafka-consumer-groups \
  --bootstrap-server kafka:29092 \
  --describe \
  --group order-management-group
```

**Check backend logs for consumer startup:**
```
Look for: "Consumer subscribed to topic: order-events"
```

**Manually consume to verify events exist:**
```bash
docker exec kafka kafka-console-consumer \
  --bootstrap-server kafka:29092 \
  --topic order-events \
  --from-beginning
```

---

### Complete Reset (Nuclear Option)

If nothing works, completely reset everything:

```bash
# Stop and remove all containers, volumes, and networks
docker-compose down -v

# Remove any orphaned containers
docker system prune -f

# Start fresh
docker-compose up -d

# Wait for health checks
sleep 20

# Verify
docker-compose ps
docker exec kafka kafka-topics --bootstrap-server kafka:29092 --list

# Rebuild and restart backend
cd backend
mvn clean install
mvn spring-boot:run

# Restart frontend
cd frontend
rm -rf node_modules
npm install
npm start
```

## 📚 Further Improvements

For a production system, consider:

- [ ] Add authentication (JWT)
- [ ] Add pagination for large datasets
- [ ] Implement caching (Redis)
- [ ] Add integration tests
- [ ] Add monitoring (Prometheus, Grafana)
- [ ] Add API documentation (Swagger/OpenAPI)
- [ ] Add database migrations (Liquibase)
- [ ] Add event sourcing for complete audit trail
- [ ] Add CQRS for read/write separation
- [ ] Deploy with Kubernetes

---

## 📝 Quick Reference Card

### Essential Commands

| Task | Command |
|------|---------|
| **Start Docker** | `docker-compose up -d` |
| **Stop Docker** | `docker-compose down` |
| **View container status** | `docker-compose ps` |
| **View all logs** | `docker-compose logs -f` |
| **Start Backend** | `cd backend && mvn spring-boot:run` |
| **Start Frontend** | `cd frontend && npm start` |
| **Check orders in MongoDB** | `docker exec -it mongodb mongosh` → `use order_management` → `db.orders.find().pretty()` |
| **Check Kafka topics** | `docker exec kafka kafka-topics --bootstrap-server kafka:29092 --list` |
| **View Kafka messages** | `docker exec kafka kafka-console-consumer --bootstrap-server kafka:29092 --topic order-events --from-beginning` |
| **Check API** | `curl http://localhost:8080/api/orders` |
| **Reset everything** | `docker-compose down -v && docker-compose up -d` |

### Important URLs

| Service | URL |
|---------|-----|
| **Frontend** | http://localhost:4200 |
| **Backend API** | http://localhost:8080/api/orders |
| **MongoDB** | localhost:27017 (database: `order_management`) |
| **Kafka** | localhost:9092 (topic: `order-events`) |

### File Locations

| Component | Path |
|-----------|------|
| **Docker config** | `/docker-compose.yml` |
| **Backend config** | `/backend/src/main/resources/application.yml` |
| **Frontend service** | `/frontend/src/services/order.service.ts` |
| **Domain models** | `/backend/src/main/java/com/order/management/domain/model/` |
| **REST controllers** | `/backend/src/main/java/com/order/management/infrastructure/adapter/rest/` |
| **Kafka adapter** | `/backend/src/main/java/com/order/management/infrastructure/adapter/kafka/` |

---

## 📄 License

This is a technical test project for educational purposes.

## 👤 Author

Created for Hackathon Technique - Développeur Fullstack Confirmé
