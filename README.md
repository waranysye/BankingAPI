# 🏦 Banking REST API

A secure and complete **Banking REST API** built with **Spring Boot 3.5**, **JWT Authentication**, **MySQL**, and **Swagger UI**.

## ✨ Features

- ✅ User Registration & Login with **JWT Authentication**
- ✅ Bank Account Management (SAVINGS / CHECKING)
- ✅ Deposit, Withdrawal & Transfer between accounts
- ✅ Paginated Transaction History
- ✅ Full input validation & global exception handling
- ✅ Interactive API documentation via **Swagger UI**

## 🛠️ Tech Stack

| Technology | Version |
|------------|---------|
| Java | 21 |
| Spring Boot | 3.5.14 |
| Spring Security | 6.x |
| JWT (JJWT) | 0.12.6 |
| MySQL | 8.x |
| Lombok | Latest |
| Springdoc OpenAPI | 2.8.8 |

## 📁 Project Structure

```
src/main/java/com/banking/
├── config/          # OpenAPI / Swagger config
├── controller/      # REST Controllers (Auth, Account, Transaction)
├── dto/
│   ├── request/     # Request DTOs
│   └── response/    # Response DTOs
├── entity/          # JPA Entities (User, Account, Transaction)
├── enums/           # Enums (AccountType, AccountStatus, TransactionType)
├── exception/       # Custom exceptions & Global exception handler
├── repository/      # Spring Data JPA Repositories
├── security/        # JWT Util, Filter, Security Config
└── service/         # Business logic (Auth, Account, Transaction)
```

## 🚀 Getting Started

### Prerequisites
- Java 21+
- Maven
- MySQL 8+

### Configuration

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/banking_db?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=your_password

app.jwt.secret=YourSecretKeyHere
app.jwt.expiration=86400000
```

### Run the Application

```bash
./mvnw spring-boot:run
```

The database `banking_db` will be created automatically.

### Access Swagger UI

```
http://localhost:8080/swagger-ui.html
```

## 📋 API Endpoints

### 🔓 Authentication (Public)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | Login and get JWT token |

### 🔒 Accounts (Requires JWT)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/accounts` | Create a new bank account |
| GET | `/api/accounts` | Get all my accounts |
| GET | `/api/accounts/{accountNumber}` | Get account detail |

### 🔒 Transactions (Requires JWT)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/transactions/{accountNumber}/deposit` | Deposit money |
| POST | `/api/transactions/{accountNumber}/withdraw` | Withdraw money |
| POST | `/api/transactions/{accountNumber}/transfer` | Transfer to another account |
| GET | `/api/transactions/{accountNumber}/history` | Get transaction history |

## 🧪 How to Test

1. **Register** a new user via `POST /api/auth/register`
2. **Login** via `POST /api/auth/login` — copy the `token` from the response
3. Click **🔓 Authorize** in Swagger UI and paste the token
4. **Create** a bank account via `POST /api/accounts`
5. **Deposit** funds, **withdraw**, or **transfer** between accounts
6. Check **transaction history**

## 📄 License

This project is open source and available under the [MIT License](LICENSE).
