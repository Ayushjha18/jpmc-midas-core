# Midas Core 🏦

> JPMC Advanced Software Engineering – Forage Job Simulation  
> Completed by **Ayush Jha** · March 2026

A Spring Boot microservice simulating a real-time banking transaction-processing backend, built as part of the JPMorgan Chase & Co. Software Engineering Job Simulation on Forage.

---

## 🧰 Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.2.5 |
| Messaging | Apache Kafka |
| Database | H2 (in-memory) via Spring Data JPA |
| Build | Maven |
| Validation | Jakarta Validation |
| Monitoring | Spring Boot Actuator |

---

## 📁 Project Structure

```
midas-core/
├── src/main/java/com/jpmc/midas/
│   ├── MidasApplication.java        # Entry point
│   ├── config/
│   │   └── KafkaConfig.java         # Kafka topics, producer & consumer factories
│   ├── controller/
│   │   └── TransactionController.java  # REST API endpoints
│   ├── dto/
│   │   └── TransactionDto.java      # Request / Response / Event DTOs
│   ├── entity/
│   │   ├── Transaction.java         # JPA entity
│   │   └── TransactionStatus.java   # Lifecycle enum
│   ├── exception/
│   │   ├── GlobalExceptionHandler.java
│   │   ├── ResourceNotFoundException.java
│   │   └── DuplicateTransactionException.java
│   ├── kafka/
│   │   ├── TransactionProducer.java # Publishes events to Kafka
│   │   └── TransactionConsumer.java # Consumes events from Kafka
│   ├── repository/
│   │   └── TransactionRepository.java  # Spring Data JPA repository
│   └── service/
│       └── TransactionService.java  # Business logic
└── src/main/resources/
    └── application.yml              # All configuration
```

---

## 🚀 REST API

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/transactions` | Create a new transaction |
| GET | `/api/v1/transactions` | List all transactions |
| GET | `/api/v1/transactions/{id}` | Get by ID |
| GET | `/api/v1/transactions/ref/{refId}` | Get by reference ID |
| GET | `/api/v1/transactions/sender/{account}` | Filter by sender |
| GET | `/api/v1/transactions/status/{status}` | Filter by status |
| PATCH | `/api/v1/transactions/{id}/status` | Update status |
| DELETE | `/api/v1/transactions/{id}` | Delete transaction |
| GET | `/api/v1/transactions/analytics/total-sent/{account}` | Sum completed amounts |

### Example Request

```json
POST /api/v1/transactions
{
  "senderAccount": "ACC-001",
  "receiverAccount": "ACC-002",
  "amount": 5000.00,
  "currency": "USD",
  "description": "Invoice payment"
}
```

---

## ⚙️ Running Locally

```bash
# 1. Clone the repo
git clone https://github.com/YOUR_USERNAME/jpmc-midas-core.git
cd jpmc-midas-core

# 2. Run (H2 starts automatically, Kafka optional)
./mvnw spring-boot:run

# 3. H2 Console → http://localhost:8080/h2-console
#    JDBC URL: jdbc:h2:mem:midasdb
```

> **Note:** Kafka events are published but the app runs fine without a broker — Kafka connection errors are non-fatal in development.

---

## 📜 Forage Tasks Completed

- ✅ Project Setup (Spring Boot + Maven + Java 17)
- ✅ Kafka Integration (producer, consumer, topics, event-driven architecture)
- ✅ H2 Integration (JPA entities, repositories, CRUD operations)
- ✅ REST API Integration (request/response DTOs, validation)
- ✅ REST API Controller (routing, business logic, error handling)
