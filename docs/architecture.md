# Kiến trúc Hệ thống

## Tổng quan Kiến trúc

Hệ thống sử dụng kiến trúc **monolithic** với Spring Boot, chia thành các layers rõ ràng để dễ maintain và scale.

### Layers
1. **Controller Layer**: Xử lý HTTP requests, validation input.
2. **Service Layer**: Business logic, transaction management.
3. **Repository Layer**: Data access với JPA.
4. **Security Layer**: Authentication, authorization, JWT handling.
5. **Aspect Layer**: Cross-cutting concerns (audit logging).

### Components
- **JWT Authentication**: Stateless access tokens, stateful refresh tokens.
- **Permission System**: Role-based + user-specific, cached in Redis.
- **Audit Logging**: Async logging với MDC correlation.
- **Async Processing**: Custom thread pools cho email/audit.

## Luồng Request

### Authentication Flow
1. Client gửi POST /auth/login với username/password/deviceId.
2. AuthService validate credentials, tạo access + refresh tokens.
3. Refresh token stored in DB, access token returned.
4. Client dùng access token cho APIs protected.

### Permission Check Flow
1. Request đến controller với @PreAuthorize.
2. CustomPermissionEvaluator lấy userId, load permissions từ Redis/DB.
3. Check permission, allow/deny access.

### Audit Logging Flow
1. MDCFilter set requestId/userId.
2. AuditAspect intercept methods, log async.
3. Logs stored in DB với correlation.

## Database Schema

### Users Table
- id (PK)
- username (unique)
- password (hashed)
- email
- roles (JSON)
- enabled
- createdAt

### Refresh Tokens Table
- id (PK)
- userId (FK)
- token (unique)
- deviceId
- expiryDate
- createdAt

### Roles Table
- id (PK)
- name (unique)
- description
- permissions (JSON)

### User Permissions Table
- id (PK)
- userId (FK)
- permission
- grantedAt

### Audit Logs Table
- id (PK)
- username
- action
- targetResource
- timestamp
- result
- ipAddress
- details

## Scalability Considerations

### Vertical Scaling
- Increase CPU/memory cho single instance.

### Horizontal Scaling
- Stateless design (JWT) cho load balancing.
- Redis cluster cho cache.
- DB read replicas.

### Async Processing
- Thread pools cho non-blocking tasks.
- Bounded queues để tránh OOM.

## Security Architecture

### Authentication
- JWT với HS256, secret key secure.
- Refresh tokens revocable.

### Authorization
- Role-based + fine-grained permissions.
- Cache để performance.

### Audit
- All actions logged với correlation.
- Sensitive data filtered.

## Trade-offs

### Monolithic vs Microservices
- **Monolithic**: Đơn giản deploy, nhưng hard scale.
- **Microservices**: Flexible, nhưng complex (service discovery, distributed tx).

### Cache vs DB
- **Cache**: Fast, nhưng eventual consistency.
- **DB**: Consistent, nhưng slow.

### Async vs Sync
- **Async**: Non-blocking, nhưng harder debug.
- **Sync**: Simple, nhưng blocks main flow.