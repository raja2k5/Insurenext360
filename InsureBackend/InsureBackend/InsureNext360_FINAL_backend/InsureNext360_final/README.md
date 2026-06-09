# InsureNext360 - Microservices Backend

A complete Spring Boot microservices backend for an Insurance Administration Platform.

---

## Architecture Overview

```
                        ┌─────────────────────────┐
                        │     API Gateway          │
                        │     Port: 8080           │
                        │  JWT Validation + Routing│
                        └─────────┬───────────────┘
                                  │
          ┌───────────────────────┼───────────────────────────┐
          │               ┌───────┴───────┐                   │
          ▼               ▼               ▼                   ▼
   ┌─────────────┐ ┌───────────┐ ┌──────────────┐ ┌──────────────────┐
   │ auth-service│ │customer-  │ │policy-service│ │ claims-service   │
   │  Port: 8081 │ │service    │ │  Port: 8083  │ │  Port: 8084      │
   │             │ │Port: 8082 │ │              │ │                  │
   └─────────────┘ └───────────┘ └──────────────┘ └──────────────────┘
          │               │               │                   │
          ▼               ▼               ▼                   ▼
   ┌─────────────┐ ┌───────────┐ ┌──────────────┐ ┌──────────────────┐
   │payment-     │ │notification│ │compliance-   │ │  eureka-server   │
   │service      │ │-service   │ │service       │ │  Port: 8761      │
   │Port: 8085   │ │Port: 8086 │ │Port: 8087    │ │                  │
   └─────────────┘ └───────────┘ └──────────────┘ └──────────────────┘
```

---

## Services and Ports

| Service               | Port | Database                     |
|-----------------------|------|------------------------------|
| eureka-server         | 8761 | —                            |
| api-gateway           | 8080 | —                            |
| auth-service          | 8081 | insurenext360_auth           |
| customer-service      | 8082 | insurenext360_customer       |
| policy-service        | 8083 | insurenext360_policy         |
| claims-service        | 8084 | insurenext360_claims         |
| payment-service       | 8085 | insurenext360_payment        |
| notification-service  | 8086 | insurenext360_notification   |
| compliance-service    | 8087 | insurenext360_compliance     |

---

## Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8.0 (password: `Root`)
- Spring Tool Suite (STS) 4.x
- Internet connection (to download Maven dependencies)

---

## MySQL Setup

MySQL databases are auto-created on first run. Just ensure MySQL is running:

```sql
-- Optional: verify databases after startup
SHOW DATABASES LIKE 'insurenext360%';
```

---

## Default Admin Credentials

> **Admin cannot self-register.** A default admin is seeded on first startup.

| Username | Password  | Role  |
|----------|-----------|-------|
| admin    | Admin@123 | ADMIN |

---

## How to Run in STS

### Option 1: Run Each Service Individually

1. Open STS → File → Import → Maven → Existing Maven Projects
2. Browse to the root folder and import all 8 projects
3. **Start in this order:**
   1. `eureka-server` → Run As → Spring Boot App
   2. `api-gateway`
   3. `auth-service`
   4. `customer-service`
   5. `policy-service`
   6. `claims-service`
   7. `payment-service`
   8. `notification-service`
   9. `compliance-service`

### Option 2: Maven Command Line

```bash
cd eureka-server   && mvn spring-boot:run &
cd api-gateway     && mvn spring-boot:run &
cd auth-service    && mvn spring-boot:run &
# ... etc
```

---

## Email (Notification Service) Configuration

Edit `notification-service/src/main/resources/application.yml`:

```yaml
spring:
  mail:
    username: your-gmail@gmail.com
    password: your-16-char-app-password   # Gmail App Password
```

> **Gmail Setup:** Go to Google Account → Security → 2-Step Verification → App Passwords → Generate one for "Mail"

---

## API Reference

### Auth Service (`/api/auth`)

| Method | Endpoint                        | Access         | Description                          |
|--------|---------------------------------|----------------|--------------------------------------|
| POST   | `/api/auth/login`               | Public         | Login (all roles)                    |
| POST   | `/api/auth/register`            | Public         | Policyholder self-registration only  |
| POST   | `/api/auth/admin/appoint`       | ADMIN only     | Appoint agent/adjuster/underwriter   |
| GET    | `/api/auth/admin/users`         | ADMIN only     | List all users                       |
| GET    | `/api/auth/admin/users/role/{role}` | ADMIN     | Users by role                        |
| PUT    | `/api/auth/admin/users/{id}/toggle-status` | ADMIN | Enable/disable user           |
| PUT    | `/api/auth/change-password`     | Authenticated  | Change own password                  |
| GET    | `/api/auth/audit-logs`          | ADMIN/COMPLIANCE | Audit trail                        |

#### Login Request
```json
POST /api/auth/login
{
  "username": "admin",
  "password": "Admin@123"
}
```

#### Register Policyholder
```json
POST /api/auth/register
{
  "username": "john_doe",
  "password": "Pass@123",
  "email": "john@example.com",
  "fullName": "John Doe",
  "phone": "9876543210"
}
```

#### Admin Appoint Agent (requires Bearer token)
```json
POST /api/auth/admin/appoint
Authorization: Bearer <admin_token>
{
  "username": "agent_ravi",
  "password": "Agent@123",
  "email": "ravi@insurenext360.com",
  "fullName": "Ravi Kumar",
  "phone": "9876500001",
  "role": "AGENT"
}
```
Allowed roles to appoint: `AGENT`, `CLAIMS_ADJUSTER`, `UNDERWRITER`, `COMPLIANCE_OFFICER`

---

### Customer Service (`/api/customers`)

| Method | Endpoint                          | Description                     |
|--------|-----------------------------------|---------------------------------|
| POST   | `/api/customers`                  | Create customer profile         |
| GET    | `/api/customers/{id}`             | Get by ID                       |
| GET    | `/api/customers/user/{userId}`    | Get by User ID                  |
| PUT    | `/api/customers/{id}`             | Update profile                  |
| POST   | `/api/customers/{id}/kyc/upload`  | Upload KYC document (multipart) |
| PUT    | `/api/customers/{id}/kyc/status`  | Update KYC status               |

#### Upload KYC (multipart/form-data)
```
POST /api/customers/1/kyc/upload
Content-Type: multipart/form-data
  documentType: AADHAR
  documentNumber: 1234-5678-9012
  file: <binary file>
```

---

### Policy Service (`/api/policies`)

| Method | Endpoint                          | Description                      |
|--------|-----------------------------------|----------------------------------|
| GET    | `/api/policies/types`             | **Dropdown: all policy types**   |
| POST   | `/api/policies`                   | Create policy                    |
| GET    | `/api/policies/{id}`              | Get policy by ID                 |
| GET    | `/api/policies/customer/{id}`     | Policies by customer             |
| PUT    | `/api/policies/{id}`              | Update policy                    |
| PUT    | `/api/policies/{id}/renew`        | Renew policy                     |
| PUT    | `/api/policies/{id}/cancel`       | Cancel policy                    |

#### Policy Types Dropdown Response
```json
GET /api/policies/types
[
  { "value": "HEALTH_INSURANCE", "label": "Health Insurance" },
  { "value": "LIFE_INSURANCE",   "label": "Life Insurance" },
  { "value": "VEHICLE_INSURANCE","label": "Vehicle Insurance" },
  ...
]
```

---

### Claims Service (`/api/claims`)

| Method | Endpoint                            | Description               |
|--------|-------------------------------------|---------------------------|
| POST   | `/api/claims`                       | Submit claim              |
| POST   | `/api/claims/{id}/document`         | Upload claim document     |
| GET    | `/api/claims/{id}`                  | Get claim by ID           |
| GET    | `/api/claims/customer/{customerId}` | Claims by customer        |
| PUT    | `/api/claims/{id}`                  | Update claim (adjuster)   |
| POST   | `/api/claims/settlements`           | Create settlement         |
| GET    | `/api/claims/settlements/claim/{id}`| Get settlement            |

---

### Payment Service (`/api/payments`)

| Method | Endpoint                             | Description         |
|--------|--------------------------------------|---------------------|
| POST   | `/api/payments/invoices`             | Create invoice      |
| GET    | `/api/payments/invoices/customer/{id}` | Customer invoices |
| POST   | `/api/payments`                      | Make payment        |
| GET    | `/api/payments/customer/{id}`        | Payment history     |
| PUT    | `/api/payments/{id}/refund`          | Refund payment      |

---

### Notification Service (`/api/notifications`)

| Method | Endpoint                        | Description            |
|--------|---------------------------------|------------------------|
| POST   | `/api/notifications/send`       | Send email notification |
| GET    | `/api/notifications/user/{id}`  | User notifications     |
| POST   | `/api/notifications/{id}/retry` | Retry failed email     |

#### Send Email Notification
```json
POST /api/notifications/send
{
  "userId": 1,
  "recipientEmail": "john@example.com",
  "recipientName": "John Doe",
  "subject": "Your claim has been approved",
  "message": "Your claim CLM-12345 for ₹50,000 has been approved.",
  "category": "CLAIM_APPROVED",
  "channel": "EMAIL"
}
```

---

### Compliance Service (`/api/compliance`)

| Method | Endpoint                          | Description            |
|--------|-----------------------------------|------------------------|
| POST   | `/api/compliance/reports`         | Generate report        |
| GET    | `/api/compliance/reports`         | All reports            |
| GET    | `/api/compliance/reports/{id}`    | Report by ID           |
| GET    | `/api/compliance/reports/type/{type}` | Reports by type    |
| PUT    | `/api/compliance/reports/{id}/status` | Update status      |

---

## JWT Token Usage

All protected endpoints require:
```
Authorization: Bearer <token>
```

Token is returned in login/register response.

---

## Roles Summary

| Role                | Permissions                                      |
|---------------------|--------------------------------------------------|
| ADMIN               | Full access; appoints staff; no self-register    |
| AGENT               | Manage customers, policies, claims assist        |
| POLICYHOLDER        | View own policy, submit claims, view payments    |
| CLAIMS_ADJUSTER     | Review and adjudicate claims, create settlements |
| UNDERWRITER         | Approve policies, assess risk                    |
| COMPLIANCE_OFFICER  | View audit logs, generate compliance reports     |

---

## Project Structure

```
InsureNext360/
├── eureka-server/
├── api-gateway/
├── auth-service/
├── customer-service/
├── policy-service/
├── claims-service/
├── payment-service/
├── notification-service/
└── compliance-service/
```

Each service follows:
```
src/main/java/com/insurenext360/{service}/
├── {Service}Application.java
├── config/
│   └── SecurityConfig.java
├── security/
│   └── JwtAuthenticationFilter.java
├── entity/
├── repository/
├── dto/
├── service/
├── controller/
└── exception/
    └── GlobalExceptionHandler.java
```
