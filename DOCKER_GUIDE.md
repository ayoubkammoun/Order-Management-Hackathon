# 🐳 Docker Guide

Quick reference for running and managing the Order Management System with Docker.

---

## Quick Start

```bash
# 1. Start all services
docker compose up -d

# 2. Start backend (new terminal)
cd backend && mvn spring-boot:run

# 3. Start frontend (new terminal)
cd frontend && ng serve

# 4. Access application
http://localhost:4200
```

---

## Services

| Service | Port | Description |
|---------|------|-------------|
| MongoDB | 27017 | Database |
| Kafka | 9092 | Message broker |
| Zookeeper | 2181 | Kafka coordination |
| Backend | 8080 | REST API |
| Frontend | 4200 | Web UI |

---

## Essential Commands

### Docker Services

```bash
# Start all
docker compose up -d

# Stop all
docker compose down

# View logs
docker compose logs -f

# View specific service logs
docker compose logs -f mongodb
docker compose logs -f kafka

# Restart service
docker compose restart mongodb

# Remove all (clean start)
docker compose down -v
```

---

## MongoDB Operations

### Connect to MongoDB
```bash
docker exec -it mongodb mongosh
```

### Inside MongoDB Shell
```javascript
// Switch to database
use order_management

// View all orders
db.orders.find().pretty()

// Count orders
db.orders.countDocuments()

// View all products
db.products.find().pretty()

// Filter by status
db.orders.find({ status: "PENDING" }).pretty()

// Find by customer
db.orders.find({ customerEmail: "john.doe@example.com" }).pretty()

// Exit
exit
```

### Reset Database
```bash
# Drop database
docker exec mongodb mongosh --eval "use order_management; db.dropDatabase()"

# Restart backend to reinitialize sample data
```

---

## Kafka Operations

### View Topics
```bash
# List all topics
docker exec kafka kafka-topics --bootstrap-server localhost:9092 --list

# Describe topic
docker exec kafka kafka-topics --bootstrap-server localhost:9092 --describe --topic order-events
```

### Consume Messages

```bash
# View all messages from beginning
docker exec kafka kafka-console-consumer \
  --bootstrap-server localhost:9092 \
  --topic order-events \
  --from-beginning

# View new messages (real-time)
docker exec kafka kafka-console-consumer \
  --bootstrap-server localhost:9092 \
  --topic order-events
```

---

## Check Application

### API Health
```bash
# Get all orders
curl http://localhost:8080/api/orders

# Get all products
curl http://localhost:8080/api/products

```

### View Logs
```bash
# Backend logs (if running with Maven)
# Check terminal where mvn spring-boot:run is running

# Frontend logs
# Check terminal where ng serve is running

# Docker services
docker compose logs -f mongodb
docker compose logs -f kafka
```

---

## Troubleshooting

### Port Already in Use
```bash
# Find process
lsof -i :8080   # Backend
lsof -i :27017  # MongoDB

# Kill process
kill -9 <PID>
```

### MongoDB Not Responding
```bash
# Check status
docker compose ps mongodb

# Restart
docker compose restart mongodb
```

### Kafka Issues
```bash
# Check logs
docker compose logs kafka
docker compose logs zookeeper

# Restart all
docker compose restart
```

### Backend Cannot Connect
```bash
# Verify services are running
docker compose ps

# Check network
docker network inspect test_default
```

### Reset Everything
```bash
# Stop and remove everything
docker compose down -v

# Start fresh
docker compose up -d

# Restart backend and frontend
```

---

## Complete Workflow

### Development
1. `docker compose up -d` - Start infrastructure
2. `cd backend && mvn spring-boot:run` - Start backend
3. `cd frontend && ng serve` - Start frontend
4. Work on code
5. Check logs: `docker compose logs -f`
6. Stop: `docker compose down` + Ctrl+C (backend/frontend)

### Testing
```bash
# View database
docker exec -it mongodb mongosh
use order_management
db.orders.find().pretty()

# View Kafka events
docker exec kafka kafka-console-consumer \
  --bootstrap-server localhost:9092 \
  --topic order-events \
  --from-beginning

# Test API
curl http://localhost:8080/api/orders
curl http://localhost:8080/api/products
```

---

For detailed architecture and how it works, see [HOW_IT_WORKS.md](HOW_IT_WORKS.md)
