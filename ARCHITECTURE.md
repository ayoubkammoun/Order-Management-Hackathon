# Architecture Documentation

## Overview

This application demonstrates a modern event-driven architecture combining:
- **Clean Hexagonal Architecture (Ports & Adapters)** (Backend)
- **Reactive Programming** (Frontend)
- **Event-Driven Communication** (Kafka)
- **Document Database** (MongoDB)

The backend follows a strict implementation of Hexagonal Architecture with clear separation between:
- **Domain Layer**: Pure business logic with no framework dependencies
- **Application Layer**: Orchestration and application entry point
- **Infrastructure Layer**: All external concerns (REST, persistence, messaging)

## Architecture Diagram - Clean Hexagonal Architecture

```
┌─────────────────────────────────────────────────────────────────────────┐
│                         FRONTEND (Angular)                               │
│  ┌────────────────────────────────────────────────────────────────┐    │
│  │  Components                                                    │    │
│  │  ├── CreateOrderComponent                                      │    │
│  │  └── OrderListComponent                                        │    │
│  └────────────────────────────────────────────────────────────────┘    │
│                           │                                              │
│                           ▼                                              │
│  ┌────────────────────────────────────────────────────────────────┐    │
│  │  Services (RxJS State Management)                              │    │
│  │  ├── OrderService (BehaviorSubject)                            │    │
│  │  └── ProductService (BehaviorSubject)                          │    │
│  └────────────────────────────────────────────────────────────────┘    │
│                           │                                              │
│                           ▼                                              │
│  ┌────────────────────────────────────────────────────────────────┐    │
│  │  Configuration                                                  │    │
│  │  ├── config/var.ts (API endpoints)                             │    │
│  │  └── environments/ (base URL)                                  │    │
│  └────────────────────────────────────────────────────────────────┘    │
└──────────────────────────┬──────────────────────────────────────────────┘
                           │ HTTP/REST
                           ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                     BACKEND - HEXAGONAL ARCHITECTURE                     │
│                                                                          │
│  ┌─────────────────── INFRASTRUCTURE LAYER ─────────────────────────┐  │
│  │                                                                   │  │
│  │  ┌─── INPUT ADAPTERS (Primary/Driving) ────────────────────┐    │  │
│  │  │                                                           │    │  │
│  │  │  REST Controller          Kafka Consumer                 │    │  │
│  │  │  ┌────────────────┐      ┌─────────────────┐            │    │  │
│  │  │  │OrderController │      │KafkaEventConsumer│            │    │  │
│  │  │  │- HTTP handling │      │- Event listening │            │    │  │
│  │  │  │- DTO mapping   │      │- Message handling│            │    │  │
│  │  │  │- Validation    │      └─────────────────┘            │    │  │
│  │  │  └────────┬───────┘                                      │    │  │
│  │  └───────────┼──────────────────────────────────────────────┘    │  │
│  └──────────────┼───────────────────────────────────────────────────┘  │
│                 │                                                        │
│                 ▼                                                        │
│  ┌─────────────────────── DOMAIN LAYER ───────────────────────────┐    │
│  │                     (Pure Business Logic)                       │    │
│  │                                                                 │    │
│  │  ┌─── INPUT PORTS (Use Cases) ──────────────────┐             │    │
│  │  │  • CreateOrderUseCase                         │             │    │
│  │  │  • GetOrderUseCase                            │             │    │
│  │  │  • UpdateOrderStatusUseCase                   │             │    │
│  │  └────────────────────┬──────────────────────────┘             │    │
│  │                       │                                         │    │
│  │                       ▼                                         │    │
│  │  ┌─── DOMAIN SERVICE (Implements Use Cases) ────┐             │    │
│  │  │                                                │             │    │
│  │  │         OrderService                          │             │    │
│  │  │  ┌──────────────────────────────────────┐    │             │    │
│  │  │  │ • Orchestrates business logic        │    │             │    │
│  │  │  │ • Validates domain rules             │    │             │    │
│  │  │  │ • Coordinates between ports          │    │             │    │
│  │  │  └──────────────────────────────────────┘    │             │    │
│  │  │                │                              │             │    │
│  │  └────────────────┼───────────────────────────────             │    │
│  │                   │                                             │    │
│  │                   ▼                                             │    │
│  │  ┌─── DOMAIN MODEL ───────────────────────────┐               │    │
│  │  │  • Order (Aggregate Root)                  │               │    │
│  │  │    - Status transition logic               │               │    │
│  │  │    - Total calculation                     │               │    │
│  │  │  • OrderItem (Value Object)                │               │    │
│  │  │  • Product (Entity)                        │               │    │
│  │  │  • OrderStatus (Enum)                      │               │    │
│  │  └────────────────────────────────────────────┘               │    │
│  │                   │                                             │    │
│  │                   ▼                                             │    │
│  │  ┌─── OUTPUT PORTS (Interfaces) ─────────────┐                │    │
│  │  │  • OrderRepository                         │                │    │
│  │  │  • ProductRepository                       │                │    │
│  │  │  • EventPublisher                          │                │    │
│  │  └────────────────┬───────────────────────────┘                │    │
│  └─────────────────────┼────────────────────────────────────────────    │
│                        │                                                │
│                        ▼                                                │
│  ┌──────────────── INFRASTRUCTURE LAYER ────────────────────────────┐  │
│  │                                                                   │  │
│  │  ┌─── OUTPUT ADAPTERS (Secondary/Driven) ────────────────┐      │  │
│  │  │                                                         │      │  │
│  │  │  Persistence Adapter      Messaging Adapter            │      │  │
│  │  │  ┌──────────────────┐    ┌──────────────────────┐     │      │  │
│  │  │  │OrderRepository   │    │ KafkaEventPublisher  │     │      │  │
│  │  │  │Adapter           │    │                      │     │      │  │
│  │  │  │- Entity mapping  │    │ - Event serialization│     │      │  │
│  │  │  │- MongoDB ops     │    │ - Kafka publishing   │     │      │  │
│  │  │  └────────┬─────────┘    └────────┬─────────────┘     │      │  │
│  │  └───────────┼──────────────────────┼───────────────────────      │  │
│  └──────────────┼──────────────────────┼───────────────────────────┘  │
└─────────────────┼──────────────────────┼──────────────────────────────┘
                  │                      │
                  ▼                      ▼
         ┌────────────────┐    ┌────────────────────┐
         │    MongoDB     │    │      Kafka         │
         │   (Database)   │    │   (Event Bus)      │
         │  order_mgmt DB │    │  order-events      │
         └────────────────┘    └────────┬───────────┘
                                        │
                                        │ Events consumed
                                        │ by KafkaEventConsumer
                                        └──────────────────►
```

### Key Architecture Principles

**1. Dependency Rule**: Dependencies point inward
   - Infrastructure → Domain (✓)
   - Domain → Infrastructure (✗)

**2. Port & Adapter Pattern**:
   - **Ports (Interfaces)**: Defined by domain
   - **Adapters (Implementations)**: Implemented by infrastructure

**3. Separation of Concerns**:
   - **Domain**: What the business does (business rules)
   - **Infrastructure**: How it's done (technical details)

**4. Technology Agnostic Domain**:
   - No Spring annotations in domain models
   - No MongoDB/JPA annotations in domain
   - No Jackson annotations in domain

## Clean Hexagonal Architecture Implementation

### Layer Structure

```
src/main/java/com/order/management/
├── domain/                          # DOMAIN LAYER (Core Business Logic)
│   ├── model/                       # Entities & Value Objects
│   │   ├── Order.java              # Aggregate Root
│   │   ├── OrderItem.java          # Value Object
│   │   ├── OrderStatus.java        # Enum
│   │   └── Product.java            # Entity
│   ├── service/                     # Domain Services
│   │   └── OrderService.java       # Business logic orchestration
│   ├── exception/                   # Domain Exceptions
│   │   ├── OrderNotFoundException.java
│   │   └── InvalidOrderException.java
│   └── port/                        # Port Interfaces
│       ├── in/                      # Input Ports (Use Cases)
│       │   ├── CreateOrderUseCase.java
│       │   ├── GetOrderUseCase.java
│       │   └── UpdateOrderStatusUseCase.java
│       └── out/                     # Output Ports (Secondary Ports)
│           ├── OrderRepository.java
│           ├── ProductRepository.java
│           └── EventPublisher.java
│
├── application/                     # APPLICATION LAYER
│   └── OrderManagementApplication.java  # Main entry point
│
└── infrastructure/                  # INFRASTRUCTURE LAYER (Adapters)
    ├── adapter/
    │   ├── in/                      # Input/Primary/Driving Adapters
    │   │   ├── rest/               # REST API
    │   │   │   ├── OrderController.java
    │   │   │   ├── ProductController.java
    │   │   │   ├── OrderDtoMapper.java
    │   │   │   ├── GlobalExceptionHandler.java
    │   │   │   └── dto/            # Request/Response DTOs
    │   │   │       ├── CreateOrderRequest.java
    │   │   │       ├── UpdateOrderStatusRequest.java
    │   │   │       ├── OrderResponse.java
    │   │   │       └── OrderItemResponse.java
    │   │   └── kafka/              # Kafka Consumer (Event Listener)
    │   │       ├── KafkaConsumer.java
    │   │       └── KafkaEventConsumer.java
    │   │
    │   └── out/                     # Output/Secondary/Driven Adapters
    │       ├── persistence/        # Database Adapter
    │       │   ├── MongoOrderRepository.java       # Spring Data Repository
    │       │   ├── MongoProductRepository.java
    │       │   ├── OrderRepositoryAdapter.java     # Port Implementation
    │       │   ├── ProductRepositoryAdapter.java
    │       │   ├── OrderEntity.java               # MongoDB Entity
    │       │   ├── OrderItemEntity.java
    │       │   ├── OrderMapper.java               # Entity ↔ Domain Mapper
    │       │   ├── entity/
    │       │   │   └── ProductEntity.java
    │       │   └── mapper/
    │       │       └── ProductMapper.java
    │       │
    │       └── messaging/          # Kafka Producer Adapter
    │           ├── KafkaEventPublisher.java       # Port Implementation
    │           └── event/
    │               ├── OrderEvent.java
    │               └── OrderItemEvent.java
    │
    └── config/                      # Configuration
        ├── KafkaConfig.java
        └── DataInitializer.java
```

### 1. Domain Layer - The Heart of the Application

**Pure Business Logic with Zero Framework Dependencies**

The domain layer contains:
- **Entities & Value Objects**: Core business concepts
- **Domain Services**: Complex business logic that doesn't fit in entities
- **Use Case Interfaces (Input Ports)**: Define what the application can do
- **Repository Interfaces (Output Ports)**: Define what the domain needs from infrastructure

```java
// domain/model/Order.java - Aggregate Root
public class Order {
    private String id;
    private String customerId;
    private List<OrderItem> items;
    private OrderStatus status;
    private BigDecimal totalAmount;

    // Business logic encapsulated in domain
    public void updateStatus(OrderStatus newStatus) {
        if (!isValidStatusTransition(this.status, newStatus)) {
            throw new InvalidOrderException("Invalid status transition");
        }
        this.status = newStatus;
    }

    public BigDecimal calculateTotal() {
        return items.stream()
            .map(OrderItem::getSubtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
```

**Key Principles:**
- No Spring annotations
- No Jackson annotations
- No JPA/MongoDB annotations
- Pure Java POJOs with business logic

### 2. Ports - Defining Contracts

**Input Ports (Use Cases)** - What the application does:

```java
// domain/port/in/CreateOrderUseCase.java
public interface CreateOrderUseCase {
    Order createOrder(Order order);
}

// domain/port/in/GetOrderUseCase.java
public interface GetOrderUseCase {
    Order getOrderById(String orderId);
    List<Order> getAllOrders();
    List<Order> getOrdersByCustomerId(String customerId);
}

// domain/port/in/UpdateOrderStatusUseCase.java
public interface UpdateOrderStatusUseCase {
    Order updateOrderStatus(String orderId, OrderStatus newStatus);
}
```

**Output Ports (Secondary Ports)** - What the domain needs:

```java
// domain/port/out/OrderRepository.java
public interface OrderRepository {
    Order save(Order order);
    Optional<Order> findById(String id);
    List<Order> findAll();
    List<Order> findByCustomerId(String customerId);
}

// domain/port/out/EventPublisher.java
public interface EventPublisher {
    void publishOrderCreated(Order order);
    void publishOrderUpdated(Order order);
}
```

### 3. Domain Service - Implementing Use Cases

```java
// domain/service/OrderService.java
@Service  // Only Spring annotation needed for dependency injection
public class OrderService implements
    CreateOrderUseCase,
    GetOrderUseCase,
    UpdateOrderStatusUseCase {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final EventPublisher eventPublisher;

    // Constructor injection
    public OrderService(OrderRepository orderRepository,
                       ProductRepository productRepository,
                       EventPublisher eventPublisher) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public Order createOrder(Order order) {
        // Business logic
        validateOrder(order);
        Order savedOrder = orderRepository.save(order);
        eventPublisher.publishOrderCreated(savedOrder);
        return savedOrder;
    }

    @Override
    public Order updateOrderStatus(String orderId, OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new OrderNotFoundException(orderId));

        order.updateStatus(newStatus);  // Domain logic
        Order updatedOrder = orderRepository.save(order);
        eventPublisher.publishOrderUpdated(updatedOrder);
        return updatedOrder;
    }
}
```

### 4. Infrastructure - Adapters Implement Ports

**Input Adapters (Primary/Driving):**

```java
// infrastructure/adapter/in/rest/OrderController.java
@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {
    private final CreateOrderUseCase createOrderUseCase;
    private final GetOrderUseCase getOrderUseCase;
    private final UpdateOrderStatusUseCase updateOrderStatusUseCase;
    private final OrderDtoMapper mapper;

    // Depends on use case interfaces, not implementations
    public OrderController(CreateOrderUseCase createOrderUseCase,
                          GetOrderUseCase getOrderUseCase,
                          UpdateOrderStatusUseCase updateOrderStatusUseCase,
                          OrderDtoMapper mapper) {
        this.createOrderUseCase = createOrderUseCase;
        this.getOrderUseCase = getOrderUseCase;
        this.updateOrderStatusUseCase = updateOrderStatusUseCase;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAllOrders() {
        List<Order> orders = getOrderUseCase.executeGetAll();
        List<OrderResponse> response = orders.stream()
            .sorted((o1, o2) -> o2.getCreatedAt().compareTo(o1.getCreatedAt())) // Sort by date DESC
            .map(mapper::toResponse)
            .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest request) {
        Order order = mapper.toDomain(request);
        Order createdOrder = createOrderUseCase.createOrder(order);
        return ResponseEntity.ok(mapper.toResponse(createdOrder));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable String id,
            @Valid @RequestBody UpdateOrderStatusRequest request) {
        Order updatedOrder = updateOrderStatusUseCase.execute(id, request.getStatus());
        return ResponseEntity.ok(mapper.toResponse(updatedOrder));
    }
}
```

**Key Implementation Details:**
- ✅ Depends on **use case interfaces**, not concrete implementations (Dependency Inversion)
- ✅ Returns orders **sorted by createdAt descending** (newest first)
- ✅ Uses **MapStruct** for DTO ↔ Domain mapping
- ✅ **@Valid** annotation triggers validation
- ✅ **@CrossOrigin** allows Angular frontend access

**Output Adapters (Secondary/Driven):**

```java
// infrastructure/adapter/out/persistence/OrderRepositoryAdapter.java
@Component
public class OrderRepositoryAdapter implements OrderRepository {
    private final MongoOrderRepository mongoRepository;
    private final OrderMapper mapper;

    public OrderRepositoryAdapter(MongoOrderRepository mongoRepository,
                                 OrderMapper mapper) {
        this.mongoRepository = mongoRepository;
        this.mapper = mapper;
    }

    @Override
    public Order save(Order order) {
        OrderEntity entity = mapper.toEntity(order);
        OrderEntity saved = mongoRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Order> findById(String id) {
        return mongoRepository.findById(id)
            .map(mapper::toDomain);
    }
}

// infrastructure/adapter/out/messaging/KafkaEventPublisher.java
@Component
public class KafkaEventPublisher implements EventPublisher {
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Override
    public void publishOrderCreated(Order order) {
        OrderEvent event = new OrderEvent(order, "ORDER_CREATED");
        kafkaTemplate.send("order-events", order.getId(), toJson(event));
    }
}
```

### Benefits of This Architecture

1. **Domain Independence**: Business logic has zero framework dependencies
2. **Testability**: Domain can be tested in complete isolation
3. **Flexibility**: Easy to swap implementations (MongoDB → PostgreSQL, Kafka → RabbitMQ)
4. **Maintainability**: Clear boundaries and responsibilities
5. **Adaptability**: New adapters can be added without touching domain
6. **Technology Agnostic**: Domain survives framework migrations

---

## Data Initialization

The application includes **DataInitializer** component that seeds the database with sample data on startup.

```java
// infrastructure/config/DataInitializer.java
@Component
@ConditionalOnProperty(name = "app.data.init.enabled", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements CommandLineRunner {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    @Override
    public void run(String... args) {
        // Initialize products first
        initializeProducts();  // Creates 10 sample products

        // Check if orders already exist (idempotent)
        if (!orderRepository.findAll().isEmpty()) {
            log.info("Database already contains orders. Skipping initialization.");
            return;
        }

        // Create 5 sample orders with different statuses
        createSampleOrders();
    }

    private Order createOrder(String name, String email, OrderStatus status, List<OrderItem> items) {
        Order order = Order.builder()
            .id(UUID.randomUUID().toString())  // ✅ UUID generation (consistent with API)
            .customerName(name)
            .customerEmail(email)
            .items(items)
            .status(status)
            .createdAt(now.minusDays(getRandomDays(status)))
            .updatedAt(now.minusHours(getRandomHours(status)))
            .build();

        order.calculateTotalAmount();
        return order;
    }
}
```

**What It Creates:**

**Products (10):**
- Laptop ($1,299.99)
- Wireless Mouse ($29.99)
- Mechanical Keyboard ($159.99)
- Monitor 27 inch ($349.99)
- USB-C Cable ($15.99)
- Webcam HD ($79.99)
- Headset Gaming ($89.99)
- Desk Lamp LED ($34.99)
- Office Chair ($299.99)
- Tablet 10 inch ($349.99)

**Orders (5):**
1. **John Doe** - PENDING (Laptop, Mouse, Cable)
2. **Jane Smith** - CONFIRMED (Keyboard, Monitor)
3. **Mike Johnson** - PROCESSING (Headset, Webcam, Cable)
4. **Sarah Williams** - SHIPPED (Lamp, Mouse)
5. **David Brown** - DELIVERED (Chair, Lamp)

**Key Features:**
- ✅ **Idempotent**: Only runs if database is empty
- ✅ **UUID Generation**: Uses UUID like the API (consistent behavior)
- ✅ **Realistic Dates**: Orders have staggered creation/update dates based on status
- ✅ **Configurable**: Can be disabled with `app.data.init.enabled=false`
- ✅ **Complete Data**: All orders have valid products and calculated totals

**Why UUID Instead of ObjectId?**

The API uses `UUID.randomUUID().toString()` when creating orders:
```java
Order order = Order.builder()
    .id(UUID.randomUUID().toString())  // e.g., "550e8400-e29b-41d4-a716-446655440000"
    // ...
```

DataInitializer now uses the same approach for consistency:
- Frontend always sees UUID format
- No confusion between ObjectId (_id) and UUID (id)
- Consistent ID format across all orders

---

## Event-Driven Architecture

### Event Flow

```
1. User creates order (Frontend)
   └─> POST /api/orders

2. Backend processes
   ├─> Validate
   ├─> Save to MongoDB
   └─> Publish event to Kafka

3. Kafka distributes event
   └─> Topic: order-events
       └─> Partition: based on order ID

4. Consumer processes event
   └─> Log event
   └─> Simulate notification

5. Future consumers could:
   └─> Send email
   └─> Update analytics
   └─> Notify warehouse
   └─> Update inventory
```

### Event Structure

```json
{
  "eventId": "550e8400-e29b-41d4-a716-446655440000",
  "eventType": "ORDER_CREATED",
  "orderId": "123e4567-e89b-12d3-a456-426614174000",
  "customerName": "John Doe",
  "customerEmail": "john@example.com",
  "items": [
    {
      "productId": "p1",
      "productName": "Product 1",
      "quantity": 2,
      "price": 10.0
    }
  ],
  "status": "PENDING",
  "totalAmount": 20.0,
  "timestamp": "2024-01-15T10:30:00Z"
}
```

### Benefits of Event-Driven Design

1. **Decoupling**: Services don't know about each other
2. **Scalability**: Add consumers without changing producers
3. **Reliability**: Events stored in Kafka (replay capability)
4. **Audit Trail**: Complete event history
5. **Asynchronous**: Non-blocking operations

## Data Flow

### Create Order Flow - Step by Step

```
┌──────────┐
│ Frontend │  1. HTTP POST /api/orders
│ Angular  │     + CreateOrderRequest (JSON)
└────┬─────┘
     │
     ▼
┌─────────────────────── INFRASTRUCTURE (Input Adapter) ────────┐
│  OrderController                                              │
│  ├─ Receives HTTP request                                    │
│  ├─ Validates DTO (@Valid)                                   │
│  ├─ Maps CreateOrderRequest → Order (domain)                 │
│  └─ Calls: createOrderUseCase.createOrder(order)             │
└────┬──────────────────────────────────────────────────────────┘
     │
     ▼
┌─────────────────────── DOMAIN LAYER ─────────────────────────┐
│  OrderService (implements CreateOrderUseCase)                │
│                                                               │
│  public Order createOrder(Order order) {                     │
│    // 2. Domain validation                                   │
│    validateOrder(order);                                     │
│    order.calculateTotal();                                   │
│                                                               │
│    // 3. Persist via output port                             │
│    Order savedOrder = orderRepository.save(order);           │
│                                                               │
│    // 4. Publish event via output port                       │
│    eventPublisher.publishOrderCreated(savedOrder);           │
│                                                               │
│    return savedOrder;                                        │
│  }                                                            │
└────┬──────────────────────────────┬───────────────────────────┘
     │                              │
     │ (Calls output port)          │ (Calls output port)
     ▼                              ▼
┌─── INFRASTRUCTURE (Output Adapters) ─────────────────────────┐
│                                                               │
│  OrderRepositoryAdapter          KafkaEventPublisher         │
│  ├─ Maps Order → OrderEntity     ├─ Maps Order → OrderEvent │
│  ├─ Calls MongoDB repository     ├─ Serializes to JSON      │
│  └─ Maps OrderEntity → Order     └─ Sends to Kafka          │
└────┬──────────────────────────────┬───────────────────────────┘
     │                              │
     ▼                              ▼
┌──────────────┐            ┌────────────────┐
│   MongoDB    │            │     Kafka      │
│   Database   │            │  order-events  │
│              │            │     topic      │
└──────────────┘            └────────┬───────┘
                                     │
                                     │ Event consumed by
                                     ▼
                            ┌─────────────────────┐
                            │ KafkaEventConsumer  │
                            │ (Input Adapter)     │
                            │ - Logs event        │
                            │ - Could trigger     │
                            │   notifications     │
                            └─────────────────────┘
```

### Update Order Status Flow - Step by Step

```
┌──────────┐
│ Frontend │  1. PATCH /orders/{id}/status
│ Angular  │     + UpdateOrderStatusRequest {newStatus}
└────┬─────┘
     │
     ▼
┌─────────────────────── INFRASTRUCTURE (Input Adapter) ────────┐
│  OrderController                                              │
│  ├─ Receives PATCH request                                   │
│  ├─ Validates orderId and newStatus                          │
│  └─ Calls: updateOrderStatusUseCase.updateOrderStatus(...)   │
└────┬──────────────────────────────────────────────────────────┘
     │
     ▼
┌─────────────────────── DOMAIN LAYER ─────────────────────────┐
│  OrderService (implements UpdateOrderStatusUseCase)          │
│                                                               │
│  public Order updateOrderStatus(String id, OrderStatus new) {│
│    // 2. Fetch order via output port                         │
│    Order order = orderRepository.findById(id)                │
│                   .orElseThrow(() -> new NotFoundException); │
│                                                               │
│    // 3. Apply domain business logic                         │
│    order.updateStatus(newStatus);  // ← Domain validation!   │
│    //     - Validates state machine                          │
│    //     - Throws InvalidOrderException if invalid          │
│                                                               │
│    // 4. Persist updated order                               │
│    Order updatedOrder = orderRepository.save(order);         │
│                                                               │
│    // 5. Publish domain event                                │
│    eventPublisher.publishOrderUpdated(updatedOrder);         │
│                                                               │
│    return updatedOrder;                                      │
│  }                                                            │
│                                                               │
│  Order.updateStatus() contains business rules:               │
│  • PENDING → CONFIRMED ✓                                     │
│  • PENDING → SHIPPED ✗ (throws exception)                    │
│  • DELIVERED → * ✗ (terminal state)                          │
└────┬──────────────────────────────┬───────────────────────────┘
     │                              │
     ▼                              ▼
┌─── INFRASTRUCTURE (Output Adapters) ─────────────────────────┐
│                                                               │
│  OrderRepositoryAdapter          KafkaEventPublisher         │
│  - Fetches/saves to MongoDB      - Publishes ORDER_UPDATED  │
└────┬──────────────────────────────┬───────────────────────────┘
     │                              │
     ▼                              ▼
┌──────────────┐            ┌────────────────┐
│   MongoDB    │            │     Kafka      │
└──────────────┘            └────────────────┘
```

**Key Points:**
- **Business rules** are enforced in the domain layer (`Order.updateStatus()`)
- **Adapters** only handle technical concerns (HTTP, database, messaging)
- **Use case** orchestrates the flow but delegates business logic to domain

## Technology Choices & Rationale

### Backend

#### Spring Boot
- **Why**: Industry standard, excellent ecosystem, auto-configuration
- **Alternatives**: Quarkus, Micronaut
- **Trade-off**: Startup time vs. feature richness

#### MongoDB
- **Why**: Flexible schema, embedded documents, fast writes
- **Alternatives**: PostgreSQL with JSONB
- **Trade-off**: ACID transactions vs. flexibility

#### Kafka
- **Why**: High throughput, durability, replay capability
- **Alternatives**: RabbitMQ, AWS SNS/SQS
- **Trade-off**: Complexity vs. scalability

### Frontend

#### Angular
- **Why**: Enterprise-ready, opinionated, TypeScript-first
- **Alternatives**: React, Vue
- **Trade-off**: Bundle size vs. batteries included

#### RxJS
- **Why**: Powerful reactive programming, Angular integration
- **Alternatives**: Redux, NgRx, Akita
- **Trade-off**: Learning curve vs. flexibility

#### Standalone Components
- **Why**: Modern Angular, smaller bundles, lazy loading
- **Alternatives**: NgModules
- **Trade-off**: None (best practice)

---

## Frontend Architecture Details

### Service Separation

The frontend follows **Single Responsibility Principle** with separated services:

```typescript
// services/order.service.ts - Manages order state and operations
@Injectable({ providedIn: 'root' })
export class OrderService {
  private readonly API_URL = ORDERS_ENDPOINT;
  private ordersSubject = new BehaviorSubject<Order[]>([]);
  public orders$ = this.ordersSubject.asObservable();

  createOrder(request: CreateOrderRequest): Observable<Order> {
    return this.http.post<Order>(this.API_URL, request).pipe(
      tap(order => {
        const currentOrders = this.ordersSubject.value;
        this.ordersSubject.next([order, ...currentOrders]); // New order first
      })
    );
  }

  loadOrders(): Observable<Order[]> {
    return this.http.get<Order[]>(this.API_URL).pipe(
      tap(orders => this.ordersSubject.next(orders))
    );
  }
}

// services/product.service.ts - Manages product state and operations
@Injectable({ providedIn: 'root' })
export class ProductService {
  private readonly API_URL = PRODUCTS_ENDPOINT;
  private productsSubject = new BehaviorSubject<Product[]>([]);
  public products$ = this.productsSubject.asObservable();

  loadProducts(): Observable<Product[]> {
    return this.http.get<Product[]>(this.API_URL).pipe(
      tap(products => this.productsSubject.next(products))
    );
  }
}
```

**Benefits:**
- Clear separation of concerns
- Easier to test
- Better code organization
- Independent state management for orders and products

### Centralized Configuration

```typescript
// config/var.ts - Centralized API endpoints
import { environment } from '../environments/environment';

export const BASE_URL = environment.url;
export const API_URL = BASE_URL + '/api';
export const ORDERS_ENDPOINT = API_URL + '/orders';
export const PRODUCTS_ENDPOINT = API_URL + '/products';

// environments/environment.ts - Production
export const environment = {
  production: true,
  url: 'http://localhost:8080'
};

// environments/environment.development.ts - Development
export const environment = {
  production: false,
  url: 'http://localhost:8080'
};
```

**Benefits:**
- Single source of truth for API URLs
- Easy to change endpoints
- Environment-specific configuration
- Type-safe configuration

### Frontend Structure

```
frontend/src/
├── app/
│   ├── components/
│   │   ├── create-order/
│   │   │   ├── create-order.component.ts
│   │   │   ├── create-order.component.html
│   │   │   └── create-order.component.css
│   │   └── order-list/
│   │       ├── order-list.component.ts
│   │       ├── order-list.component.html
│   │       └── order-list.component.css
│   └── app.component.ts
│
├── services/
│   ├── order.service.ts          # Order state management
│   └── product.service.ts        # Product state management
│
├── config/
│   └── var.ts                    # API endpoints configuration
│
├── environments/
│   ├── environment.ts            # Production config
│   └── environment.development.ts # Development config
│
└── models/
    ├── order.model.ts            # Order interfaces
    └── product.model.ts          # Product interface
```

### State Management Pattern

**RxJS BehaviorSubject** for reactive state management:

```typescript
// Pattern used in both OrderService and ProductService
private dataSubject = new BehaviorSubject<T[]>([]);
public data$ = this.dataSubject.asObservable();

// Components subscribe to observables
export class SomeComponent {
  orders$ = this.orderService.orders$;
  products$ = this.productService.products$;
}
```

**Benefits:**
- Automatic UI updates
- Single source of truth
- Easy to share state between components
- Reactive programming benefits

### Component Architecture

```typescript
// create-order.component.ts
export class CreateOrderComponent implements OnInit {
  orderForm: FormGroup;
  products$ = this.productService.products$;  // Subscribe to products

  constructor(
    private orderService: OrderService,
    private productService: ProductService
  ) {}

  ngOnInit(): void {
    this.productService.loadProducts().subscribe();  // Load products on init
  }

  onSubmit(): void {
    if (this.orderForm.valid) {
      this.orderService.createOrder(this.orderForm.value)
        .subscribe(() => {
          // Order automatically added to state
          // UI updates automatically via orders$ observable
        });
    }
  }
}
```

---

## Testing Strategy with Hexagonal Architecture

### Why Hexagonal Architecture Makes Testing Easier

**Traditional Architecture Problem:**
```java
// ❌ Tightly coupled - hard to test
public class OrderService {
    @Autowired
    private MongoOrderRepository mongoRepo;  // Direct dependency on MongoDB
    @Autowired
    private KafkaTemplate kafkaTemplate;     // Direct dependency on Kafka

    public Order createOrder(Order order) {
        // Business logic mixed with infrastructure
        // Need MongoDB and Kafka to test!
    }
}
```

**Hexagonal Architecture Solution:**
```java
// ✅ Loosely coupled - easy to test
public class OrderService {
    private final OrderRepository orderRepository;  // Interface!
    private final EventPublisher eventPublisher;    // Interface!

    public Order createOrder(Order order) {
        // Pure business logic
        // Can test with mocks - no infrastructure needed!
    }
}
```


### 1. Domain Layer Tests (Pure Unit Tests)

**No Spring Context Needed!**

```java
// Test domain logic in complete isolation
class OrderTest {

    @Test
    void shouldCalculateTotalCorrectly() {
        // Arrange
        OrderItem item1 = new OrderItem("Product A", 2, new BigDecimal("10.00"));
        OrderItem item2 = new OrderItem("Product B", 1, new BigDecimal("15.00"));
        Order order = new Order("customer-1", List.of(item1, item2));

        // Act
        BigDecimal total = order.calculateTotal();

        // Assert
        assertEquals(new BigDecimal("35.00"), total);
    }

    @Test
    void shouldAllowValidStatusTransition() {
        // Arrange
        Order order = new Order();
        order.setStatus(OrderStatus.PENDING);

        // Act & Assert
        assertDoesNotThrow(() -> order.updateStatus(OrderStatus.CONFIRMED));
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
    }

    @Test
    void shouldRejectInvalidStatusTransition() {
        // Arrange
        Order order = new Order();
        order.setStatus(OrderStatus.PENDING);

        // Act & Assert
        assertThrows(InvalidOrderException.class,
                    () -> order.updateStatus(OrderStatus.SHIPPED));
    }
}
```

**Benefits:**
- ⚡ Fast: No Spring context, no database, no Kafka
- 🎯 Focused: Tests pure business logic
- 🔧 Simple: No mocking frameworks needed

### 2. Use Case Tests (With Mocked Ports)

```java
// Test use cases with mocked dependencies
class OrderServiceTest {

    private OrderRepository orderRepository;
    private ProductRepository productRepository;
    private EventPublisher eventPublisher;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        // Mock the ports (interfaces)
        orderRepository = mock(OrderRepository.class);
        productRepository = mock(ProductRepository.class);
        eventPublisher = mock(EventPublisher.class);

        // Create service with mocks - NO SPRING NEEDED!
        orderService = new OrderService(
            orderRepository,
            productRepository,
            eventPublisher
        );
    }

    @Test
    void shouldCreateOrderAndPublishEvent() {
        // Arrange
        Order order = createTestOrder();
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        // Act
        Order result = orderService.createOrder(order);

        // Assert
        verify(orderRepository).save(order);  // Repository was called
        verify(eventPublisher).publishOrderCreated(order);  // Event was published
        assertNotNull(result);
    }

    @Test
    void shouldUpdateOrderStatusAndPublishEvent() {
        // Arrange
        Order existingOrder = createTestOrder();
        existingOrder.setStatus(OrderStatus.PENDING);
        when(orderRepository.findById("order-1")).thenReturn(Optional.of(existingOrder));
        when(orderRepository.save(any())).thenReturn(existingOrder);

        // Act
        Order result = orderService.updateOrderStatus("order-1", OrderStatus.CONFIRMED);

        // Assert
        assertEquals(OrderStatus.CONFIRMED, result.getStatus());
        verify(eventPublisher).publishOrderUpdated(any(Order.class));
    }

    @Test
    void shouldThrowExceptionWhenOrderNotFound() {
        // Arrange
        when(orderRepository.findById("invalid-id")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(OrderNotFoundException.class,
                    () -> orderService.updateOrderStatus("invalid-id", OrderStatus.CONFIRMED));
    }
}
```

**Benefits:**
- 🎯 Tests business workflows
- 🚀 Fast: No database or Kafka needed
- ✅ Verifies port interactions
- 🔍 Easy to mock dependencies (they're just interfaces!)

### 3. Adapter Integration Tests (With Real Infrastructure)

**Testing Persistence Adapter:**

```java
@SpringBootTest
@Testcontainers  // Uses Docker containers for MongoDB
class OrderRepositoryAdapterIntegrationTest {

    @Container
    static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:7.0");

    @Autowired
    private OrderRepository orderRepository;  // Our port interface

    @Test
    void shouldSaveAndRetrieveOrder() {
        // Arrange
        Order order = createTestOrder();

        // Act
        Order saved = orderRepository.save(order);
        Optional<Order> retrieved = orderRepository.findById(saved.getId());

        // Assert
        assertTrue(retrieved.isPresent());
        assertEquals(saved.getCustomerId(), retrieved.get().getCustomerId());
    }
}
```

### 4. REST Controller Tests (With Spring MockMvc)

**Using @WebMvcTest for Lightweight Testing:**

```java
@WebMvcTest(OrderController.class)  // ✅ Only loads web layer (fast!)
class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean  // Mock the use cases
    private CreateOrderUseCase createOrderUseCase;

    @MockBean
    private GetOrderUseCase getOrderUseCase;

    @MockBean
    private UpdateOrderStatusUseCase updateOrderStatusUseCase;

    @MockBean
    private OrderDtoMapper mapper;

    @Test
    void shouldCreateOrder() throws Exception {
        // Arrange
        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerName("John Doe");
        request.setCustomerEmail("john@example.com");

        Order mockOrder = Order.builder()
            .id("order-123")
            .customerName("John Doe")
            .status(OrderStatus.PENDING)
            .totalAmount(1299.99)
            .build();

        when(mapper.toDomain(any())).thenReturn(mockOrder);
        when(createOrderUseCase.execute(any())).thenReturn(mockOrder);
        when(mapper.toResponse(any())).thenReturn(createMockResponse(mockOrder));

        // Act & Assert
        mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value("order-123"))
            .andExpect(jsonPath("$.customerName").value("John Doe"))
            .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void shouldGetAllOrders() throws Exception {
        // Arrange - orders with different creation times
        LocalDateTime now = LocalDateTime.now();
        Order order1 = Order.builder()
            .id("order-1")
            .createdAt(now.minusHours(2))  // Older
            .build();
        Order order2 = Order.builder()
            .id("order-2")
            .createdAt(now.minusHours(1))  // Newer
            .build();

        when(getOrderUseCase.executeGetAll()).thenReturn(Arrays.asList(order1, order2));
        when(mapper.toResponse(any())).thenAnswer(invocation -> createMockResponse(invocation.getArgument(0)));

        // Act & Assert - Expect sorted by date descending
        mockMvc.perform(get("/api/orders"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$[0].id").value("order-2"))  // Newer order first
            .andExpect(jsonPath("$[1].id").value("order-1")); // Older order second
    }

    @Test
    void shouldUpdateOrderStatus() throws Exception {
        // Arrange
        Order updatedOrder = Order.builder()
            .id("order-123")
            .status(OrderStatus.CONFIRMED)
            .build();

        when(updateOrderStatusUseCase.execute(eq("order-123"), eq(OrderStatus.CONFIRMED)))
            .thenReturn(updatedOrder);
        when(mapper.toResponse(any())).thenReturn(createMockResponse(updatedOrder));

        // Act & Assert
        mockMvc.perform(patch("/api/orders/{id}/status", "order-123")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"CONFIRMED\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }
}
```

**Why @WebMvcTest Instead of @SpringBootTest?**

✅ **Faster**: Only loads web layer, not full ApplicationContext
✅ **Isolated**: Tests only the controller, not the entire application
✅ **No External Dependencies**: No MongoDB, Kafka needed
✅ **Focused**: Tests HTTP endpoints, request/response mapping

**Key Test Scenarios:**
1. ✅ **shouldCreateOrder** - Tests POST endpoint with validation
2. ✅ **shouldGetAllOrders** - Tests GET endpoint with date sorting
3. ✅ **shouldGetOrderById** - Tests GET by ID endpoint
4. ✅ **shouldUpdateOrderStatus** - Tests PATCH endpoint
5. ✅ **shouldGetOrdersByCustomerEmail** - Tests customer filter endpoint
