# Repair Shop — Work Orders & Inventory

Java 17 • Spring Boot 3 • PostgreSQL • Spring Security • Mail Alerts

## Features
- Work orders with itemized parts and job costing (labor + parts)
- Inventory allocation with **pessimistic locking** for concurrency safety
- Low-stock email alerts (MailHog in dev)
- CSV reporting endpoint stub
- Role-based access (ADMIN, MANAGER, TECH) via Spring Security (in-memory users)

## Getting Started

```bash
# 1) Start Postgres + MailHog
docker compose up -d

# 2) Run the app
./mvnw spring-boot:run
# or with Maven installed:
mvn spring-boot:run
```

### Login
- `admin / admin` (ADMIN)
- `manager / manager` (MANAGER)
- `tech / tech` (TECH)

### Example Requests
```bash
# Create a customer
curl -u admin:admin -X POST localhost:8080/api/customers -H 'Content-Type: application/json' -d '{"name":"Acme Co","email":"ops@acme.io"}'

# Create parts
curl -u admin:admin -X POST localhost:8080/api/parts -H 'Content-Type: application/json' -d '{"sku":"BRK-001","name":"Brake Pad","quantityOnHand":10,"reorderLevel":3,"unitCost":25.00}'

# Create a work order
curl -u manager:manager "localhost:8080/api/work-orders/create?customerId=1"

# Add an item (allocates inventory safely)
curl -u tech:tech -X POST "localhost:8080/api/work-orders/1/items?partId=1&qty=2"

# Complete a work order
curl -u manager:manager -X POST localhost:8080/api/work-orders/1/complete
```

### CSV Export
`GET /api/work-orders/report.csv` — stubbed for brevity. Replace with repository-backed query to stream results.

### Notes
- Concurrency: `PartRepository.findWithLockingById` uses `PESSIMISTIC_WRITE` to prevent races when decrementing stock.
- Alerts: If `quantityOnHand <= reorderLevel`, a low-stock email is sent. In dev, open MailHog UI at http://localhost:8025
- Security rules:
  - `/api/parts/**` and `/api/customers/**`: ADMIN or MANAGER
  - `/api/work-orders/**`: ADMIN, MANAGER, or TECH
```

## Next Steps (nice-to-haves)
- Migrate in-memory users to JDBC/JPA with BCrypt
- Add filtering/paging and real CSV streaming via `ResponseBodyEmitter`
- Add Flyway migrations
- Add supplier purchase orders and receiving
```

