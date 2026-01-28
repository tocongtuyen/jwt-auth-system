# Bảo mật

## Tổng quan

Hệ thống implement multiple security layers để protect against common attacks.

## Authentication

### JWT Tokens
- **Access Token**: Short-lived (15 min), stateless, chứa roles.
- **Refresh Token**: Long-lived (7 days), stored in DB, revocable.
- **Signing**: HS256 với 256-bit secret key.
- **Expiration**: Automatic expiry, no manual revocation for access tokens.

### Password Security
- **Hashing**: BCrypt với salt.
- **Policies**: Min 8 chars, uppercase/lowercase/numbers/symbols.
- **Brute Force Protection**: Account lock after 5 failed attempts.

### Session Management
- **One Token per Device**: Prevent multiple sessions.
- **Logout**: Revoke refresh token.
- **Forced Logout**: Admin revoke all tokens.

## Authorization

### Permission Model
- **Roles**: Group permissions (e.g., ADMIN).
- **Fine-grained Permissions**: Specific actions (e.g., READ_USER).
- **Caching**: Redis cache permissions, TTL 1 hour.
- **Invalidation**: Write-through, delete cache on change.

### Access Control
- **@PreAuthorize**: Declarative checks.
- **Manual Checks**: Programmatic validation.
- **Principle of Least Privilege**: Users only get needed permissions.

## Audit & Monitoring

### Audit Logging
- **What**: User, action, target, timestamp, result, IP.
- **How**: Async logging với MDC correlation.
- **Storage**: DB table, với sensitive data filtering.

### Monitoring
- **Metrics**: Request count, error rates, DB connections.
- **Alerts**: High error rates, security events.
- **Logging Levels**: DEBUG dev, INFO prod.

## Common Threats & Mitigations

### 1. Token Theft
- **Mitigation**: Short access expiry, revoke refresh, monitor IPs.

### 2. Brute Force
- **Mitigation**: Rate limiting, account lock, CAPTCHA.

### 3. SQL Injection
- **Mitigation**: JPA parameterized queries.

### 4. XSS/CSRF
- **Mitigation**: Input validation, CORS config.

### 5. Sensitive Data Leak
- **Mitigation**: Log filtering, encryption at rest.

## Best Practices

### Development
- **Code Reviews**: Security-focused reviews.
- **Dependency Scanning**: Check vulnerabilities.
- **Unit Tests**: Security test cases.

### Deployment
- **HTTPS Only**: Encrypt in transit.
- **Secure Config**: Environment variables cho secrets.
- **Firewall**: Restrict ports.

### Operations
- **Log Analysis**: Detect anomalies.
- **Incident Response**: Plan for breaches.
- **Regular Audits**: Penetration testing.

## Compliance

### GDPR
- **Data Minimization**: Only collect needed data.
- **Right to Delete**: User data removal.
- **Audit Trails**: Track data access.

### OWASP Top 10
- Implement defenses cho top vulnerabilities.

## Tools & Libraries

- **Spring Security**: Framework cho auth/authz.
- **JJWT**: JWT handling.
- **BCrypt**: Password hashing.
- **Logback**: Logging với filters.