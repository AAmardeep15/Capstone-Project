# Financial Crime Detection System

A production-grade full-stack application for real-time financial fraud detection.

## Tech Stack
- **Backend**: Java 17, Spring Boot 3.2, Spring Security (JWT), Spring Data JPA, MySQL
- **Frontend**: React 18, Vite, Recharts, Axios, React Router v6
- **Database**: MySQL 8

---

## Project Structure
```
financial-crime-detection/
├── backend/                     ← Spring Boot application
│   └── src/main/java/com/fincrime/detection/
│       ├── controller/          ← REST controllers
│       ├── service/             ← Service interfaces
│       ├── serviceImpl/         ← Business logic (incl. Fraud Engine)
│       ├── repository/          ← Spring Data JPA repos
│       ├── entity/              ← JPA entities (User, Transaction, FraudFlag)
│       ├── dto/request|response ← Data Transfer Objects
│       ├── config/              ← Security, OpenAPI, DataSeeder
│       ├── security/            ← JWT filter & provider
│       ├── enums/               ← Role, TransactionStatus, FraudRuleType
│       └── exception/           ← Global exception handler
└── frontend/                    ← React + Vite application
    └── src/
        ├── pages/               ← LoginPage, Dashboard, Transactions, FraudAlerts, Admin, Profile
        ├── components/common/   ← Sidebar, Topbar, AppLayout
        ├── context/             ← AuthContext (JWT storage + role detection)
        ├── services/            ← Axios API layer (authAPI, usersAPI, transactionsAPI, fraudAPI)
        └── utils/               ← helpers.js (formatCurrency, formatDate, badges)
```

---

## Fraud Detection Rules

| Rule | Trigger | Risk Level |
|------|---------|------------|
| HIGH_AMOUNT | Amount > ₹1,00,000 | SUSPICIOUS |
| RAPID_TRANSACTIONS | 5+ txns in 1 minute | HIGH_RISK |
| UNUSUAL_LOCATION | Distance > 500 km from home | SUSPICIOUS |
| BLACKLISTED_ACCOUNT | Sender/Receiver on blacklist | HIGH_RISK |
| Multiple rules triggered | 2+ rules at once | HIGH_RISK |

---

## Setup Instructions

### Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8.0+
- Node.js 18+
- npm 9+

### Step 1 — MySQL Database
```sql
CREATE DATABASE financial_crime_db;
CREATE USER 'root'@'localhost' IDENTIFIED BY 'root';
GRANT ALL PRIVILEGES ON financial_crime_db.* TO 'root'@'localhost';
FLUSH PRIVILEGES;
```
> Or update `application.yml` with your own credentials.

### Step 2 — Backend
```bash
cd financial-crime-detection/backend
mvn clean install -DskipTests
mvn spring-boot:run
```
- API runs at: `http://localhost:8080/api`
- Swagger UI:  `http://localhost:8080/api/swagger-ui.html`

### Step 3 — Frontend
```bash
cd financial-crime-detection/frontend
npm install
npm run dev
```
- App runs at: `http://localhost:5173`

---

## Default Login Credentials (Auto-Seeded)

| Role  | Email                  | Password     |
|-------|------------------------|--------------|
| Admin | admin@fincrime.com     | Admin@1234   |
| User  | arjun@demo.com         | User@1234    |

---

## REST API Endpoints

### Auth
| Method | Endpoint         | Description          |
|--------|-----------------|----------------------|
| POST   | /api/auth/register | Register new user  |
| POST   | /api/auth/login    | Login & get JWT    |

### Transactions
| Method | Endpoint                        | Description                    |
|--------|---------------------------------|--------------------------------|
| POST   | /api/transactions               | Create transaction (runs fraud engine) |
| GET    | /api/transactions               | All transactions (Admin)       |
| GET    | /api/transactions/my            | My transactions                |
| GET    | /api/transactions/suspicious    | Flagged transactions (Admin)   |
| GET    | /api/transactions/status/{s}    | Filter by status (Admin)       |

### Fraud
| Method | Endpoint                       | Description                   |
|--------|--------------------------------|-------------------------------|
| GET    | /api/fraud/flags               | All fraud flags (Admin)       |
| PATCH  | /api/fraud/flags/{id}/review   | Mark flag reviewed (Admin)    |
| POST   | /api/fraud/blacklist           | Add to blacklist (Admin)      |
| GET    | /api/fraud/dashboard           | Analytics stats (Admin)       |

---

## Running Tests
```bash
cd financial-crime-detection/backend
mvn test
```
Tests cover all 4 fraud detection rules with Mockito.

---

## Future Enhancements
- ML-based anomaly detection (Isolation Forest / Autoencoders)
- Email/SMS fraud alert notifications
- Redis caching for high-frequency rule checks
- Kafka event streaming for real-time processing
"# Capstone-Project" 
