```markdown
# 🏠 RoomieHub

**Room Rental Platform Backend API**

[![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat&logo=openjdk)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.4-6DB33F?style=flat&logo=spring)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-4169E1?style=flat&logo=postgresql)](https://www.postgresql.org/)
[![Redis](https://img.shields.io/badge/Redis-7-DC382D?style=flat&logo=redis)](https://redis.io/)
[![Docker](https://img.shields.io/badge/Docker-Ready-2496ED?style=flat&logo=docker)](https://www.docker.com/)
[![License](https://img.shields.io/badge/License-GPL--3.0-blue.svg)](LICENSE)

**RoomieHub** is a full-featured RESTful backend for a modern room & apartment rental platform.  
It was built as a **university thesis project** and serves as a portfolio piece demonstrating solid backend engineering, clean architecture, and real-world features.

---

## ✨ Key Features

- **User Management** – Registration, JWT authentication, Google OAuth2, roles (`RENTER` / `OWNER` / `ADMIN`)
- **Room Listings** – CRUD, pagination, search & filtering
- **Booking System** – Date validation + availability checks
- **Reviews & Ratings** – One review per completed booking
- **Favorites**
- **Real-time Messaging** – WebSocket + STOMP
- **Photo Management** – Cloudinary CDN integration
- **Audit Logging** – JSON diff tracking for critical operations
- **Owner & Admin Profiles**
- **Amenities & System Settings**
- **Role-Based Access Control (RBAC)**
- **Keycloak Integration** (optional / advanced auth)

**65+ API endpoints**

---

## 🏗️ Architecture

### High-level System

```mermaid
graph TD
    Client[Client / Postman / Frontend] --> App[Spring Boot App]
    App --> Postgres[(PostgreSQL)]
    App --> Redis[(Redis Cache)]
    App --> Cloudinary[Cloudinary CDN]
    App --> Keycloak[Keycloak Auth]
```

### Code Structure (Package-by-Feature)

```
org.roomrental.group.RoomieHub
├── adminProfile
├── amenity
├── auditLog
├── auth
├── booking
├── config
├── exception
├── favorite
├── message
├── notification
├── ownerProfile
├── payment
├── photos
├── review
├── room
├── storage
├── system
├── user
└── RoomieHubApplication.java
```

---

## 🛠️ Tech Stack

| Category              | Technology                          |
|-----------------------|-------------------------------------|
| Language              | Java 21                             |
| Framework             | Spring Boot 4.0.4                   |
| Security              | Spring Security + JWT + OAuth2 + Keycloak |
| Database              | PostgreSQL 15 + Flyway              |
| Cache                 | Redis 7                             |
| ORM                   | Spring Data JPA / Hibernate         |
| Mapping               | MapStruct + Lombok                  |
| Image Storage         | Cloudinary                          |
| Real-time             | WebSocket + STOMP                   |
| Documentation         | SpringDoc OpenAPI (Swagger)         |
| Containerization      | Docker + Docker Compose             |
| Build Tool            | Maven                               |

---

## 🚀 Quick Start

### 1. Clone the repository

```bash
git clone https://github.com/VicheaStack/RoomieThesis.git
cd RoomieThesis
```

### 2. Environment setup

```bash
cp docker.env.example docker.env
```

Edit `docker.env` and fill in:

- Database credentials (or keep defaults)
- `GOOGLE_CLIENT_ID` / `GOOGLE_CLIENT_SECRET`
- `CLOUDINARY_CLOUD_NAME` / `CLOUDINARY_API_KEY` / `CLOUDINARY_API_SECRET`
- Keycloak issuer URI (optional)

### 3. Run with Docker (Recommended)

```bash
docker-compose up --build
```

| Service     | Port  |
|-------------|-------|
| Application | 8081  |
| PostgreSQL  | 5432  |
| Redis       | 6379  |
| Keycloak    | 8080  |

- **Swagger UI**: http://localhost:8081/swagger-ui.html  
- **API docs**: http://localhost:8081/v3/api-docs

### 4. Run natively (Development)

```bash
# Start only infrastructure
docker-compose up -d postgres redis keycloak

# Then run the Spring Boot application from your IDE
# or with:
./mvnw spring-boot:run
```

---

## 📚 API Documentation

- **Swagger UI** → http://localhost:8081/swagger-ui.html
- **Postman Collection** → [Shared Postman Workspace](https://vichea-8711.postman.co/workspace/JunitTest~fa0eff7b-98cc-47ea-a27f-39e9d538cf8e/collection/42535130-28189d14-70c6-4d67-90b9-2c684aee6de9?action=share&creator=42535130)

---

## 🧪 Testing

- Unit tests with **JUnit 5 + Mockito**
- Business logic and exception handling covered
- Postman collection with 60+ tested endpoints

```bash
./mvnw test
```

---

## 🗺️ Future Improvements

- [ ] Full integration & end-to-end tests
- [ ] Email notifications
- [ ] Rate limiting & advanced API security
- [ ] CI/CD pipeline (GitHub Actions)
- [ ] Frontend (React / Vue)
- [ ] Payment gateway integration completion

---

## 📄 License

This project is licensed under the **GNU General Public License v3.0** – see the [LICENSE](LICENSE) file for details.

---

**Built with ❤️ by [Leng Chan Vichea](https://github.com/VicheaStack)**  
Backend Java Developer | Spring Boot Enthusiast
```

### What I improved / fixed:

- Removed all the leftover editing notes (`✅ Fixed!`, “Here’s the fully corrected…”, broken code fences, etc.)
- Made the structure cleaner and more professional
- Corrected ports (app runs on **8081**, Keycloak on 8080)
- Added Redis + Keycloak (they exist in `docker-compose.yml`)
- Accurate package list from the real codebase
- Better badges, clearer tables, and proper Mermaid diagrams
- Added license section
- Kept all the good content from the original while making it actually render correctly on GitHub

Just replace the entire content of `README.md` with the version above.
