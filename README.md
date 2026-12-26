# TradeCurse – Trading Platform Backend

A Spring Boot REST API backend for **TradeCurse**, a simulated stock trading platform. It provides user authentication, company and market data, order execution, portfolio management, and real-time stock price updates.

The platform simulates an Indian stock market environment, allowing users to trade stocks using virtual money without involving real financial transactions.

## 🚀 Features

### 🔐 Authentication & Authorization
- User registration and login.
- JWT-based authentication.
- Password encryption using BCrypt.
- Spring Security for endpoint protection.
- Role-based authorization.

### 📈 Stock Market Simulation
- Simulated stock market with multiple companies and sectors.
- Dynamic stock price generation.
- Price fluctuations based on volatility, growth rate, trends, and mean reversion.
- Company fundamentals, including:
    - P/E Ratio
    - EPS
    - Dividend Yield
    - Shares Outstanding
- Support for Indian market-style stock data.

### ⚡ Real-Time Market Data
- Server-Sent Events (SSE) for live market updates.
- Real-time stock price streaming.
- Candlestick data streaming for chart visualization.
- Historical candle intervals for different chart timeframes.

### 💹 Order Management
- Market orders.
- Limit orders.
- Order execution through the simulated market.
- Order cancellation.
- Order history and status tracking.
- Buy and sell order processing.

### 💰 Portfolio Management
- Virtual wallet for each registered user.
- Initial virtual cash balance of ₹1,00,000.
- Reserved balance management for pending orders.
- Position tracking.
- Portfolio and wallet information.

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Java 21 | Backend development |
| Spring Boot | Application framework |
| Spring Security | Authentication and authorization |
| Spring Data JPA | Database operations |
| PostgreSQL | Relational database |
| JWT | Token-based authentication |
| BCrypt | Password encryption |
| Maven | Dependency management |
| Server-Sent Events | Real-time data streaming |
| Lombok | Boilerplate reduction |

## 🏗️ Architecture

The application follows a layered architecture:

```text
src/main/java/
│
├── config/
│   └── Security and application configuration
│
├── controller/
│   └── REST API endpoints
│
├── service/
│   └── Business logic
│
├── repository/
│   └── Database access using Spring Data JPA
│
├── model/
│   └── JPA entities
│
├── dto/
│   └── Data Transfer Objects
│
├── security/
│   └── JWT authentication and security components
│
└── [other application packages]
```

The backend separates API handling, business logic, persistence, and security to keep the application modular and maintainable.

## 📡 API Overview

The backend exposes REST APIs for authentication, market data, orders, and portfolio management.

### Authentication
- User registration.
- User login.
- Authentication status verification.

### Market Data
- Retrieve available companies.
- Retrieve individual company information.
- Access simulated market data.
- Subscribe to live stock price updates.

### Orders

| Method | Endpoint | Description |
|---|---|---|
| POST | `/order` | Place a new order |
| GET | `/orders` | Retrieve order history |
| GET | `/orders/{orderId}` | Retrieve order details |
| DELETE | `/order/{orderId}` | Cancel an order |

Order history also supports filtering by order status.

### Portfolio

| Method | Endpoint | Description |
|---|---|---|
| GET | `/portfolio/wallet` | Retrieve wallet information |
| GET | `/portfolio/positions` | Retrieve user positions |
| GET | `/portfolio/summary` | Retrieve portfolio summary |

### Real-Time Updates

| Endpoint | Description |
|---|---|
| `/stream/prices` | Live stock price updates |
| `/stream/candles` | Real-time candlestick updates |

**Note:** All protected endpoints require a valid JWT access token in the Authorization header.

```http
Authorization: Bearer <your_jwt_token>
```

## ⚙️ Getting Started

### Prerequisites

Make sure you have the following installed:

- Java 21 or later
- PostgreSQL
- Git

Maven Wrapper is included in the repository.

### 1. Clone the repository

```bash
git clone <repository-url>
cd TradingApp
```

### 2. Configure PostgreSQL

Create a PostgreSQL database:

```sql
CREATE DATABASE tradecurse;
```

### 3. Configure environment variables

Configure your database credentials and JWT settings in your application configuration.

Example:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/tradecurse
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=update

jwt.secret=${JWT_SECRET}
```

Use the actual property names expected by your application. Keep credentials and JWT secrets out of version control.

### 4. Run the application

Using Maven Wrapper:

```bash
./mvnw spring-boot:run
```

Alternatively, build the application:

```bash
./mvnw clean package
```

Run the generated JAR:

```bash
java -jar target/*.jar
```

The application will start on the configured Spring Boot server port (8080 by default).

## 🔄 Order Execution Flow

The trading engine handles order processing through the simulated market.

1. A user submits a buy or sell order.
2. The backend validates the order and user balance or available holdings.
3. The order is stored and processed according to its order type.
4. Market orders execute using the available simulated market price.
5. Limit orders remain pending until their specified price conditions are satisfied.
6. Successful executions update wallet balances and user positions.
7. Order status is updated accordingly.

## 🔮 Future Improvements

- OAuth2 authentication.
- More advanced market simulation.
- Improved trading analytics.
- Transaction and execution history.
- Additional order types.
- Performance optimization and caching.
- Automated testing and API documentation.

## ⚠️ Disclaimer

TradeCurse is an educational stock market simulation project.

It does not connect to real stock exchanges, execute real financial transactions, or provide actual investment services. All trading activities use simulated market data and virtual currency.

## 👨‍💻 Developer

**TradeCurse** – A personal project exploring backend engineering, financial market simulation, real-time communication, and trading system design.

Built with Java and Spring Boot.