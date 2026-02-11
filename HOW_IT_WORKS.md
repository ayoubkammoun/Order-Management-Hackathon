# 🔧 How It Works

Technical overview of the Order Management System architecture and implementation.

---

## System Overview

Event-driven fullstack application using **Hexagonal Architecture** (Ports & Adapters pattern).

**Key Technologies:**
- Backend: Java 17 + Spring Boot 3.2 + MongoDB + Kafka
- Frontend: Angular 17 + RxJS + Bootstrap 5

---

## Architecture Pattern

### Hexagonal Architecture

```
Frontend (Angular)
       ↓ HTTP REST
REST Controller (Adapter)
       ↓
  Domain Layer (Core)
  - Order, Product entities
  - Business logic
  - Repository interfaces (Ports)
       ↓
Infrastructure Adapters
  - MongoDB (Persistence)
  - Kafka (Events)
  - Configuration
```

**Benefits:**
- Business logic independent of frameworks
- Easy to test and swap implementations
- Clear separation of concerns

---

## Backend Structure

```
backend/src/main/java/com/order/management/
├── domain/                     # Core business logic
│   ├── model/                 # Order, Product, OrderItem
│   └── port/                  # Repository interfaces
│
└── infrastructure/            # External adapters
    ├── adapter/
    │   ├── rest/             # OrderController, ProductController
    │   ├── persistence/      # MongoDB implementation
    │   └── messaging/        # Kafka producer
    └── config/               # Configuration
```

---

## Frontend Structure

```
frontend/src/
├── app/
│   ├── components/
│   │   ├── create-order/     # Order creation form
│   │   └── order-list/       # Display orders
│   └── app.component.ts      # Root component
│
├── services/
│   ├── order.service.ts      # Order API calls + state management
│   └── product.service.ts    # Product API calls + state management
│
├── config/
│   └── var.ts                # Centralized API endpoints configuration
│
├── environments/
│   ├── environment.ts        # Production environment
│   └── environment.development.ts  # Development environment
│
└── models/
    ├── order.model.ts        # Order interfaces
    └── product.model.ts      # Product interface
```

---

## Data Flow

### Creating an Order

```
User fills form → Frontend component → OrderService
                                          ↓ HTTP POST
                                    REST Controller
                                          ↓
                                    Domain validation
                                          ↓
                          ┌───────────────┴───────────────┐
                          ↓                               ↓
                    Save to MongoDB              Publish to Kafka
                          ↓                               ↓
                    Return order                   order-events topic
                          ↓
                   Update frontend state
```

---

## Key Components

### Backend - Domain Model
```java
@Data
@Builder
public class Order {
    private String id;
    private String customerName;
    private String customerEmail;
    private List<OrderItem> items;
    private Double totalAmount;
    private OrderStatus status;
    private LocalDateTime createdAt;

    public void validate() { /* validation logic */ }
    public void calculateTotalAmount() { /* calculation */ }
}
```

### Backend - REST Controller
```java
@RestController
@RequestMapping("/api/orders")
public class OrderController {
    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAllOrders() {
        List<Order> orders = getOrderUseCase.executeGetAll();
        List<OrderResponse> response = orders.stream()
            .sorted((o1, o2) -> o2.getCreatedAt().compareTo(o1.getCreatedAt())) // Newest first
            .map(mapper::toResponse)
            .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody CreateOrderRequest request) {
        Order order = buildOrder(request);
        order.validate();
        Order saved = orderRepository.save(order);
        kafkaProducer.sendOrderCreatedEvent(saved);
        return ResponseEntity.ok(saved);
    }
}
```

### Frontend - Services (State Management)

**Configuration (var.ts)**
```typescript
import { environment } from '../environments/environment';

export const BASE_URL = environment.url;
export const API_URL = BASE_URL + '/api';
export const ORDERS_ENDPOINT = API_URL + '/orders';
export const PRODUCTS_ENDPOINT = API_URL + '/products';
```

**OrderService**
```typescript
@Injectable({ providedIn: 'root' })
export class OrderService {
    private readonly API_URL = ORDERS_ENDPOINT;
    private ordersSubject = new BehaviorSubject<Order[]>([]);
    public orders$ = this.ordersSubject.asObservable();

    createOrder(request: CreateOrderRequest): Observable<Order> {
        return this.http.post<Order>(this.API_URL, request).pipe(
            tap(order => {
                const current = this.ordersSubject.value;
                this.ordersSubject.next([order, ...current]); // New order first
            })
        );
    }
}
```

**ProductService**
```typescript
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

### Frontend - Component
```typescript
export class CreateOrderComponent implements OnInit {
    orderForm: FormGroup;
    products$ = this.productService.products$;

    constructor(
        private orderService: OrderService,
        private productService: ProductService
    ) {}

    ngOnInit(): void {
        this.productService.loadProducts().subscribe();
    }

    onSubmit(): void {
        if (this.orderForm.valid) {
            this.orderService.createOrder(this.orderForm.value)
                .subscribe();
        }
    }
}
```

---

## Database Design

### MongoDB Collections

**orders:**
```javascript
{
    _id: ObjectId(),
    customerName: "John Doe",
    customerEmail: "john@example.com",
    items: [
        { productId: "...", productName: "Laptop", quantity: 1, price: 1299.99 }
    ],
    totalAmount: 1299.99,
    status: "PENDING",
    createdAt: ISODate(),
    updatedAt: ISODate()
}
```

**products:**
```javascript
{
    _id: ObjectId(),
    name: "Laptop",
    quantity: 50,
    price: 1299.99
}
```

---

## Event-Driven with Kafka

### Topic
- **Name:** `order-events`
- **Partitions:** 3
- **Events:** ORDER_CREATED, ORDER_UPDATED

### Event Example
```json
{
    "eventType": "ORDER_CREATED",
    "order": {
        "id": "675e4c3a...",
        "customerName": "John Doe",
        "totalAmount": 1299.99,
        "status": "PENDING"
    }
}
```

**Benefits:**
- Audit trail of all changes
- Decoupled services
- Easy to add consumers (email, analytics, etc.)

---

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/orders` | Get all orders (sorted by date desc) |
| GET | `/api/orders/{id}` | Get order by ID |
| GET | `/api/orders/customer/{email}` | Get orders by customer email |
| POST | `/api/orders` | Create order |
| PATCH | `/api/orders/{id}/status` | Update status |
| GET | `/api/products` | Get all products |
| GET | `/api/products/{id}` | Get product by ID |

---

## Order Status Lifecycle

```
PENDING → CONFIRMED → PROCESSING → SHIPPED → DELIVERED
   ↓          ↓            ↓
CANCELLED  CANCELLED  CANCELLED
```

**Allowed Transitions:**
- PENDING → CONFIRMED or CANCELLED
- CONFIRMED → PROCESSING or CANCELLED
- PROCESSING → SHIPPED or CANCELLED
- SHIPPED → DELIVERED
- DELIVERED, CANCELLED → (terminal states)

---

## State Management (Frontend)

Uses **RxJS BehaviorSubject** for reactive state:

```typescript
// Service maintains state
private ordersSubject = new BehaviorSubject<Order[]>([]);
public orders$ = this.ordersSubject.asObservable();

// Component subscribes
orders$ = this.orderService.orders$;

// Automatic UI updates when state changes
```

**Benefits:**
- Single source of truth
- Automatic UI updates
- Easy to share state between components

---

## Data Initialization

On startup, `DataInitializer` creates sample data:
- **10 Products** (Laptop, Mouse, Keyboard, etc.)
- **5 Sample Orders** with different statuses (PENDING, CONFIRMED, PROCESSING, SHIPPED, DELIVERED)
- Orders use UUID generation (consistent with API behavior)
- Only if database is empty (idempotent)

---

## Security

### CORS Configuration
Allows Angular frontend (localhost:4200) to call backend API.

### Validation
- Domain layer validates business rules
- Angular forms validate user input
- MongoDB validates data structure

---

## Performance

- **MapStruct**: Fast compile-time mapping (no reflection)
- **Lombok**: Reduces boilerplate code
- **MongoDB Indexes**: Fast queries by status, email, date
- **Kafka Partitioning**: Parallel event processing
- **RxJS**: Efficient reactive state management
- **Bootstrap CSS**: Minimal custom styling

---

## Component Communication

### Create Order Flow
1. User fills form → Angular validates
2. Submit → OrderService.createOrder()
3. HTTP POST → Backend REST Controller
4. Validate → Calculate total → Save to MongoDB
5. Publish event to Kafka
6. Return order → Update frontend state (new order added at top)
7. UI automatically refreshes with new order first

### Update Status Flow
1. User clicks status button
2. PATCH request to backend
3. Validate transition → Update MongoDB
4. Publish event to Kafka
5. Return updated order → Update state
6. UI refreshes automatically

---

## Why This Architecture?

### Hexagonal (Ports & Adapters)
- **Testability**: Test business logic without database/frameworks
- **Flexibility**: Swap MongoDB for PostgreSQL easily
- **Maintainability**: Clear boundaries and responsibilities

### Event-Driven (Kafka)
- **Scalability**: Add consumers without changing producers
- **Audit**: Complete history of all changes
- **Decoupling**: Services don't directly depend on each other

### Reactive (RxJS)
- **Real-time**: UI updates automatically
- **Efficient**: Only updates what changed
- **Declarative**: Easy to understand data flow

---

For Docker commands and operations, see [DOCKER_GUIDE.md](DOCKER_GUIDE.md)
