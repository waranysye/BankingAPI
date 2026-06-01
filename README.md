# 🏦 Banking REST API

BankingAPI is a polished portfolio-ready **Spring Boot** REST service that simulates a secure banking backend with JWT authentication, account management, and transaction tracking.

## ✨ What Makes This Project Portfolio-Ready

- Secure JWT-based authentication and role-less security design
- Clean request/response DTO separation for API clarity
- Account ownership checks and transaction authorization
- Centralized exception handling with structured API error responses
- Swagger/OpenAPI documentation for easy demo and handoff
- Unit tests for core service behavior

## 🛠️ Tech Stack

| Technology | Version |
|------------|---------|
| Java | 21 |
| Spring Boot | 3.5.14 |
| Spring Security | 6.x |
| JWT (JJWT) | 0.12.6 |
| Spring Data JPA | 3.5.x |
| MySQL | 8.x |
| Lombok | 1.18+ |
| Springdoc OpenAPI | 2.8.8 |

## 📁 Project Structure

```
src/main/java/com/banking/
├── config/          # OpenAPI / Swagger configuration
├── controller/      # REST controllers for auth, accounts, transactions
├── dto/             # Request and response payload models
├── entity/          # JPA entity models
├── enums/           # Domain enums
├── exception/       # Custom exception types and global handler
├── repository/      # Spring Data JPA repository interfaces
├── security/        # JWT support and security configuration
└── service/         # Business logic implementations
```

## 🚀 Run Locally

### Prerequisites
- Java 21+
- Maven
- MySQL 8+

### Configure Database and JWT

Update `src/main/resources/application.properties` with your database credentials and a secure JWT secret.

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/banking_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_password

app.jwt.secret=ReplaceWithALongSecureSecretKey
app.jwt.expiration=86400000
```

### Start the App

```bash
./mvnw spring-boot:run
```

### Open API Documentation

Visit:

```
http://localhost:8080/swagger-ui.html
```

## 📋 API Summary

### Authentication

- `POST /api/auth/register` — create a new user
- `POST /api/auth/login` — authenticate and receive JWT
- `GET /api/auth/me` — retrieve current user profile

### Account Management

- `POST /api/accounts` — create a new savings or checking account
- `GET /api/accounts` — list authenticated user accounts
- `GET /api/accounts/{accountNumber}` — get details for a specific account
- `GET /api/accounts/{accountNumber}/summary` — get account summary including recent transactions

### Transactions

- `POST /api/transactions/{accountNumber}/deposit` — deposit funds
- `POST /api/transactions/{accountNumber}/withdraw` — withdraw funds
- `POST /api/transactions/{accountNumber}/transfer` — transfer funds to another account
- `GET /api/transactions/{accountNumber}/history` — paginated transaction history

## 🧪 Testing

Run unit tests with:

```bash
./mvnw test
```

## 💡 Improvements Included

- Robust JWT validation and secure token parsing
- Account activation validation before transfers
- Cleaner account number generation with collision-safe randomization
- Application properties tuned for production-friendly JPA behavior
- Unit tests for account services and JWT behavior

## 📄 License

Distributed under the [MIT License](LICENSE).
