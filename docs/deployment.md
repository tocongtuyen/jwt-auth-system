# Triển khai

## Tổng quan

Hướng dẫn triển khai hệ thống với Docker và Kubernetes.

## Docker Deployment

### Prerequisites
- Docker 20+
- Docker Compose 2+

### Build & Run
```bash
# Build JAR
mvn clean package -DskipTests

# Run với docker-compose
docker-compose up --build
```

### Services
- **App**: Spring Boot app on port 8080
- **DB**: MySQL 8.0 on port 3306
- **Redis**: Redis 7 on port 6379

### Volumes
- db_data: Persistent MySQL data
- redis_data: Persistent Redis data

## Kubernetes Deployment

### Prerequisites
- Kubernetes cluster (minikube/local hoặc cloud)
- kubectl

### Files
- k8s/deployment.yaml: App deployment
- k8s/service.yaml: Services
- k8s/configmap.yaml: Config
- k8s/secret.yaml: Secrets

### Deploy
```bash
kubectl apply -f k8s/
```

### Scaling
```bash
kubectl scale deployment jwt-auth-system --replicas=3
```

## Environment Variables

### App Config
- SPRING_PROFILES_ACTIVE: docker/prod
- SPRING_DATASOURCE_URL: jdbc:mysql://db:3306/db
- SPRING_DATASOURCE_USERNAME: root
- SPRING_DATASOURCE_PASSWORD: password
- SPRING_DATA_REDIS_HOST: redis
- JWT_SECRET: secure-key
- LOG_LEVEL: INFO

### Database Config
- MYSQL_ROOT_PASSWORD: password
- MYSQL_DATABASE: jwt_auth_db

## Monitoring & Logging

### Application Metrics
- Spring Boot Actuator: /actuator/health, /actuator/metrics
- Prometheus scraping.

### Centralized Logging
- ELK Stack: Logstash collect logs, Elasticsearch store, Kibana visualize.
- Correlate với MDC requestId.

## Backup & Recovery

### Database Backup
```bash
docker exec mysql mysqldump -u root -p jwt_auth_db > backup.sql
```

### Recovery
```bash
docker exec -i mysql mysql -u root -p jwt_auth_db < backup.sql
```

## CI/CD Pipeline

### GitHub Actions Example
```yaml
name: CI/CD
on: push
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
    - uses: actions/checkout@v2
    - name: Build with Maven
      run: mvn clean package
    - name: Build Docker image
      run: docker build -t myapp .
    - name: Push to registry
      run: docker push myregistry/myapp
```

## Performance Tuning

### JVM Settings
- Heap: -Xmx2g -Xms512m
- GC: G1GC

### Database Tuning
- Connection pool: HikariCP, max 20 connections
- Indexes: On frequently queried columns

### Redis Tuning
- Max memory: 512mb
- Eviction policy: allkeys-lru

## Security in Production

### Network Security
- Internal services: No external exposure
- Load balancer: SSL termination

### Secret Management
- Kubernetes secrets hoặc HashiCorp Vault

### Updates
- Regular security patches
- Zero-downtime deployments