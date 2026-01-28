# Hệ thống Xác thực JWT & Phân quyền

## Tổng quan Dự án

Dự án này triển khai hệ thống xác thực và phân quyền production-grade sử dụng Java 17, Spring Boot 3, Spring Security 6, JPA (MySQL/Postgres/Oracle), và Redis. Được thiết kế cho ứng dụng backend scalable, với focus vào correctness, scalability, và debuggability.

## Tech Stack
- **Java 17**
- **Spring Boot 3**
- **Spring Security 6**
- **JPA + Hibernate** (MySQL/Postgres/Oracle)
- **Redis** (caching permissions)
- **JWT** (JJWT library)
- **Maven** (dependency management)

## Tính năng Chính

### 1. JWT Authentication System
- **Short-lived access token** (15 phút, stateless)
- **Long-lived refresh token** (7 ngày, stored in DB/Redis)
- **Token revocation** (logout, forced logout)
- **One refresh token per device**
- **Stateless access token**, stateful refresh token

### 2. Permission System
- **Roles** (e.g., ADMIN, USER)
- **Fine-grained permissions** (e.g., READ_USER, CREATE_POST)
- **Role-based + user-specific permissions**
- **Cached permissions** (Redis, TTL 1 giờ)
- **Cache invalidation** (write-through strategy)
- **Support @PreAuthorize và manual checks**

## Cài đặt và Chạy

### Yêu cầu
- Java 17
- Maven 3.8+
- MySQL/Postgres/Oracle
- Redis
- Docker (tùy chọn)

### Chạy với Docker (Khuyến nghị)
1. Build project: `mvn clean package -DskipTests`
2. Chạy: `docker-compose up --build`
3. Ứng dụng chạy tại: http://localhost:8080

### Chạy Local
1. Cài đặt MySQL và Redis.
2. Update `application.properties` với config DB/Redis.
3. Run: `mvn spring-boot:run`

## Tài liệu Chi tiết
- [Kiến trúc Hệ thống](docs/architecture.md)
- [API Documentation](docs/api.md)
- [Bảo mật](docs/security.md)
- [Triển khai](docs/deployment.md)
- [Khắc phục Sự cố](docs/troubleshooting.md)

## Best Practices & Trade-offs
- **Security**: HTTPS, secure JWT secret, audit logs.
- **Scalability**: Redis cluster, DB read replicas.
- **Debuggability**: Logging, metrics (cache hit rate, DB queries).
- **Avoid Overengineering**: Start simple, add complexity khi cần.

## Future Enhancements
- Hierarchical roles
- Permission inheritance
- Event-driven cache invalidation (Kafka)
- Multi-tenant support
- API rate limiting