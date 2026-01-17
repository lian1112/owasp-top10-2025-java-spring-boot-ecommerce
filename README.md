# OWASP Top 10 2025 E-Commerce Demo

A production-ready Spring Boot e-commerce application demonstrating **all OWASP Top 10 2025** security vulnerabilities and their secure implementations.

## 🛡️ Features

- **Spring Boot 3.2** backend with REST API
- **Thymeleaf + TailwindCSS** admin panel (server-side rendered)
- **React + Vite** customer-facing client
- **All 10 OWASP 2025 vulnerabilities** demonstrated with vulnerable AND secure endpoints
- **JWT authentication** for API, session-based for admin
- **OpenAPI/Swagger** documentation
- **H2 in-memory database** for easy demo

## 🚀 Quick Start

### Prerequisites
- Java 21+
- Node.js 18+
- Maven 3.8+

### Run Backend
```bash
cd backend
./mvnw spring-boot:run
```

### Run Frontend
```bash
cd frontend
npm install
npm run dev
```

### Access Points
| URL | Description |
|-----|-------------|
| http://localhost:8080/admin | Admin Panel (Thymeleaf) |
| http://localhost:5173 | React Client |
| http://localhost:8080/swagger-ui.html | API Documentation |
| http://localhost:8080/h2-console | Database Console |

### Demo Credentials
| Role | Email | Password |
|------|-------|----------|
| Admin | admin@owasp.demo | Admin123! |
| Customer | john@example.com | Customer123! |
| Customer | jane@example.com | Customer123! |

## 📋 OWASP Top 10 2025 Coverage

| # | Vulnerability | Vulnerable Endpoint | Secure Implementation |
|---|--------------|---------------------|----------------------|
| A01 | Broken Access Control | `/api/owasp/vulnerable/orders/{id}` | Owner verification in OrderService |
| A02 | Security Misconfiguration | `/api/owasp/vulnerable/config` | Minimal exposure in SecurityConfig |
| A03 | Supply Chain Failures | Dependency management | Version pinning in pom.xml |
| A04 | Cryptographic Failures | `/api/owasp/vulnerable/users/{id}` | BCrypt + DTO filtering |
| A05 | Injection | `/api/owasp/vulnerable/products/search` | Parameterized queries |
| A06 | Insecure Design | No rate limiting | Account lockout after 5 fails |
| A07 | Authentication Failures | Weak passwords allowed | Strong password policy |
| A08 | Integrity Failures | - | Signed JWT, CSRF protection |
| A09 | Logging Failures | - | AuditLogService + Security logs |
| A10 | Exception Handling | `/api/owasp/vulnerable/error-demo` | GlobalExceptionHandler |

## 📁 Project Structure

```
owasp-ecommerce/
├── backend/                    # Spring Boot application
│   ├── src/main/java/com/owasp/ecommerce/
│   │   ├── config/            # Security, CORS configuration
│   │   ├── controller/api/    # REST API endpoints
│   │   ├── controller/admin/  # Thymeleaf admin controllers
│   │   ├── model/             # JPA entities
│   │   ├── service/           # Business logic
│   │   └── owasp/             # Vulnerable & secure demos
│   └── src/main/resources/
│       └── templates/         # Thymeleaf templates
├── frontend/                   # React + Vite application
│   └── src/
│       ├── components/        # Reusable components
│       ├── pages/             # Route pages
│       ├── context/           # Auth, Cart context
│       └── services/          # API client
└── docs/                       # Documentation
```

## 🔐 Security Features Demonstrated

- **BCrypt password hashing** (cost factor 12)
- **JWT authentication** with proper signing
- **CSRF protection** for session-based auth
- **Security headers** (CSP, X-Frame-Options, etc.)
- **Account lockout** after failed attempts
- **Comprehensive audit logging**
- **Input validation** with Bean Validation
- **Parameterized queries** preventing SQL injection

## 📖 API Documentation

The API is documented with OpenAPI 3.0. Access:
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/api-docs

## ⚠️ Disclaimer

The vulnerable endpoints are for **educational purposes only**. They are:
- Protected by `owasp.demo.vulnerable-endpoints-enabled=true` config
- Should be **disabled in production**
- Used to demonstrate real-world vulnerabilities

## 📄 License

MIT License - Educational use only.
