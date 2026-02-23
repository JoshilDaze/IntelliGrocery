# 🛒 IntelliGrocery

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen)
![Maven](https://img.shields.io/badge/Build-Maven-blue)
![JWT](https://img.shields.io/badge/Auth-JWT-yellow)
![Architecture](https://img.shields.io/badge/Architecture-Layered-blueviolet)
![License](https://img.shields.io/badge/License-Educational-lightgrey)

A full-stack grocery management system built using **Spring Boot + JPA + JWT**, serving a static frontend with vanilla JavaScript.

Designed to demonstrate:

* Clean layered backend architecture
* Stateless authentication
* Role-based access control
* Transactional order processing
* Real-world REST API design

---

# 🚀 Features

* 🔐 JWT-based Authentication (Stateless)
* 👥 Role-Based Access (ADMIN / USER)
* 📦 Product Management
* 🛒 Client-side Cart + Transactional Checkout
* 📊 Order Management
* ⚡ Rate Limiting
* 🧾 Global Exception Handling
* 🧠 DTO + Mapper Pattern
* 🌱 Database Seeder

---

# 🏗 System Architecture

## High-Level Architecture

```mermaid
flowchart TD

    A[Browser] -->|Request HTML| B[Spring Boot - Static Resource Handler]

    A -->|API Request| C[Filter Chain]

    C --> C1[Logging Filter]
    C1 --> C2[Rate Limit Filter]
    C2 --> C3[JWT Authentication Filter]

    C3 --> D[Controller Layer]

    D --> E[Service Layer]
    E --> F[Repository Layer]
    F --> G[(Database)]

    D --> H[Global Exception Handler]
```

---

## Backend Layered Architecture

```mermaid
flowchart LR
    Controller --> Service
    Service --> Repository
    Repository --> Entity
    Entity --> Database
```

---

## Security Flow (JWT Filter Chain)

```mermaid
sequenceDiagram
    participant Client
    participant Filter
    participant Controller
    participant Service

    Client->>Filter: HTTP Request + Token
    Filter->>Filter: Validate Token
    Filter->>Controller: Forward if Valid
    Controller->>Service: Execute Business Logic
    Service-->>Controller: Response
    Controller-->>Client: JSON Response
```

---

# 📂 Project Structure

```
src/main/java/com/grocery/
│
├── config/         → Security, Filters, CORS
├── controller/     → REST Endpoints
├── service/        → Business Logic
├── repository/     → JPA Repositories
├── entity/         → Database Models
├── dto/            → API Contracts
├── mapper/         → Entity ↔ DTO Conversion
├── exception/      → Global Error Handling
├── util/           → Shared Utilities
└── seeder/         → Initial Data Loader

src/main/resources/
└── static/
    ├── *.html
    ├── js/
    └── admin/
```

---

# 🔄 Core Workflows

---

## 1️⃣ Authentication Workflow

```mermaid
sequenceDiagram
    participant User
    participant Frontend
    participant Backend
    participant DB

    User->>Frontend: Submit Credentials
    Frontend->>Backend: POST /auth/login
    Backend->>DB: Validate User
    Backend-->>Frontend: Signed Token
    Frontend->>Frontend: Store Token (local storage)
```

After login:

* Token is attached to protected requests.
* Backend validates token via filter.
* SecurityContext is populated.

Sensitive keys and secrets are not stored in the repository.

---

## 2️⃣ Product Listing Workflow

```mermaid
flowchart TD
    A[products.html] --> B[products.js]
    B --> C[api.js]
    C --> D[GET /products]
    D --> E[ProductService]
    E --> F[ProductRepository]
    F --> G[(Database)]
```

---

## 3️⃣ Order Placement Workflow

```mermaid
flowchart TD
    A[Cart - Client Side] --> B[POST /orders]
    B --> C[OrderController]
    C --> D[OrderService @Transactional]
    D --> E[Validate Stock]
    D --> F[Deduct Stock]
    D --> G[Save Order + Items]
    G --> H[(Database)]
```

If any step fails → transaction rolls back.

---

## 4️⃣ Admin Management Workflow

```mermaid
flowchart TD
    A[Admin Login] --> B[Role Verified]
    B --> C[Admin Pages]
    C --> D[Admin APIs]
    D --> E[Service Layer]
    E --> F[(Database)]
```

Backend always verifies role before allowing admin actions.

---

# 🔐 Security Design

* Stateless Authentication
* Token validation on every protected request
* Role-based endpoint protection
* Rate limiting filter applied globally
* No hardcoded secrets in repository
* Global exception handling prevents stack traces leaking

---

# 🧠 Key Design Decisions

| Decision                | Reason                                          |
| ----------------------- | ----------------------------------------------- |
| DTO Layer               | Prevent entity exposure                         |
| Mapper Pattern          | Separation of concerns                          |
| @Transactional          | Maintain order-stock integrity                  |
| Stateless Auth          | Scalable, no session storage                    |
| Monolithic Architecture | Simpler deployment & focus on backend structure |

---

# ⚙️ Running Locally

### 1️⃣ Clone

```bash
git clone <your-repo-url>
cd IntelliGrocery
```

### 2️⃣ Configure Database

Update `application.properties`.

Do NOT commit:

* Database passwords
* Secret keys
* Environment-specific values

Use environment variables for production.

---

### 3️⃣ Run

```bash
mvn spring-boot:run
```

App runs at:

```
http://localhost:8080
```

---

# ⚠️ Assumptions

* Script load order matters (no frontend bundler).
* Cart is client-side only.
* Role enum values must remain consistent.
* API response format must remain stable.

---

# 🎯 What This Project Demonstrates

* Production-style Spring Boot structure
* RESTful API design
* JWT authentication flow
* Clean separation of concerns
* Transaction management
* Full-stack integration

---
