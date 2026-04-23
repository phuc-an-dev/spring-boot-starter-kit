# Authentication Service

A Spring Boot authentication microservice with JWT-based security, email verification, token revocation, and role-based
access control.

## Tech Stack

- **Java 21** / **Spring Boot 3.5.5**
- Spring Security + OAuth2 Resource Server (JWT / HS256)
- Spring Data JPA + Flyway (MySQL in production, H2 in tests)
- Spring Cache + Caffeine (token revocation cache)
- ShedLock (distributed scheduler lock)
- MapStruct, Lombok
- JavaMail (SMTP / Gmail) — sent asynchronously
- SpringDoc OpenAPI (Swagger UI at `/swagger-ui.html`)
- JaCoCo for code coverage

## Prerequisites

| Requirement   | Version                            |
|---------------|------------------------------------|
| Java          | 21+                                |
| Maven Wrapper | included (`./mvnw`)                |
| MySQL         | 8.x on `localhost:3307` (dev only) |

## Quick Start

```bash
# 1. Clone the repo
git clone <repo-url>
cd authentication-service

# 2. Copy env template and fill in your values
cp .env.example .env

# 3. Start MySQL (or use docker-compose)
docker-compose up mysql -d

# 4. Run in development mode
# On macOS/Linux:
source .env && ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Service is available at `http://localhost:8080/authentication`.  
Swagger UI: `http://localhost:8080/authentication/swagger-ui.html`

## Environment Variables

All sensitive configuration is passed through environment variables. **Never commit real values.**
Copy [.env.example](.env.example) to `.env` (git-ignored).

| Variable         | Description                                   |
|------------------|-----------------------------------------------|
| `JWT_SECRET_KEY` | 256-bit hex key for HS256 signing             |
| `MAIL_USERNAME`  | Gmail address for sending verification emails |
| `MAIL_PASSWORD`  | Gmail App Password                            |
| `ADMIN_PASSWORD` | Password for the seeded admin account         |
| `DB_PASSWORD`    | MySQL root password                           |

## API Reference (Summary)

Base path: `/authentication`

| Module     | Base Path             | Description                                        |
|------------|-----------------------|----------------------------------------------------|
| Auth       | `/api/v1/auths`       | Login, Register, Verify Email, Refresh, Logout     |
| Users      | `/api/v1/users`       | Profile management, User filtering (Admin/Manager) |
| Regions    | `/api/v1/regions`     | Region management                                  |
| SubRegions | `/api/v1/sub-regions` | SubRegion management                               |

---

## Development Guide (Entity Playbook)

Quy trình tạo Entity mới tuân thủ Package-by-Feature, Soft Delete, TDD, và Entity Graph.

### 1. Permission & Role

- **Permission.java**: Thêm enum `ENTITY:ACTION` (create, read, update, delete, filter).
- **Role.java**: Gán quyền cho các Role tương ứng.

### 2. Entity & Repository

- Extends `BaseEntity`, sử dụng `@SQLRestriction("is_deleted = false")`.
- Khai báo `@NamedEntityGraph` để tối ưu fetch quan hệ.
- Repository extends `JpaRepository` và `JpaSpecificationExecutor`.

### 3. DTOs & Mapper

- RequestDTO: Bean Validation (`@NotBlank`, `@Size`).
- ResponseDTO: Trả về ID và audit fields.
- QueryRequest: Extends `BaseQueryRequest<Entity>` cho Advanced Search.

### 4. TDD Workflow

- **Service**: Viết Test (Mock Repository) -> Implement Service.
- **Controller**: Viết Test (@WebMvcTest) -> Implement Controller (Bọc trong `SuccessApiResponse`).

### 5. Checklist "Vàng"

- [ ] **Package-by-Feature**: Tất cả file liên quan nằm trong cùng package.
- [ ] **Soft Delete**: Không xóa cứng, chỉ set `isDeleted = true`.
- [ ] **Validation**: Luôn dùng `@Valid` ở Controller.
- [ ] **Advanced Search**: Implement `build()` method trong QueryRequest.
- [ ] **Standard Response**: Luôn dùng `SuccessApiResponse` hoặc `ErrorApiResponse`.

---

## Roadmap (Planned Modules)

Dự kiến triển khai các Entity sau:

- **Products**: Tour, Ticket, Pass, Musical, Sim (Single-table inheritance).
- **Domain**: Booking, Order, Voucher, Review, Inquiry, Event, Categories, City, Country, Currency.
- **System**: IncomeExpense, Package, ShuttleBusTour, News, Popup, PageSection.

---

## Testing & Commands

```bash
./mvnw test                          # Run all tests (H2)
./mvnw test -Dtest=ClassName#method  # Single test
./mvnw verify                        # Coverage → target/site/jacoco/index.html
```
