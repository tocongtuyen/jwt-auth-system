# Khắc phục Sự cố

## Tổng quan

Hướng dẫn debug và fix common issues trong hệ thống.

## Application Issues

### App Not Starting
**Symptoms:** Spring Boot fails to start.

**Causes:**
- DB connection failed
- Redis connection failed
- Port already in use

**Solutions:**
1. Check logs: `docker logs jwt-auth-system_app_1`
2. Verify DB/Redis running: `docker ps`
3. Check config: application.properties
4. Free port: `lsof -i :8080`

### Authentication Fails
**Symptoms:** 401 Unauthorized.

**Causes:**
- Invalid JWT secret
- Expired token
- User disabled

**Solutions:**
1. Check JWT secret match
2. Verify token expiry
3. Check user status in DB

### Permission Denied
**Symptoms:** 403 Forbidden.

**Causes:**
- Missing permissions
- Cache stale
- Role not assigned

**Solutions:**
1. Check user roles/permissions in DB
2. Invalidate cache: Redis CLI `DEL user_permissions:*`
3. Verify @PreAuthorize annotation

## Database Issues

### Connection Pool Exhausted
**Symptoms:** Slow responses, timeouts.

**Causes:**
- High concurrent requests
- Slow queries
- Pool size too small

**Solutions:**
1. Increase pool size in application.properties
2. Optimize queries: Add indexes
3. Monitor: `SHOW PROCESSLIST`

### Slow Queries
**Symptoms:** API responses slow.

**Causes:**
- Missing indexes
- Large result sets
- N+1 queries

**Solutions:**
1. EXPLAIN query: `EXPLAIN SELECT ...`
2. Add indexes: `CREATE INDEX idx_created_at ON orders (created_at DESC)`
3. Use pagination, fetch joins

## Redis Issues

### Cache Misses High
**Symptoms:** DB load high.

**Causes:**
- Redis down
- TTL too short
- Cache key wrong

**Solutions:**
1. Check Redis: `redis-cli ping`
2. Increase TTL
3. Verify key format

### Memory Full
**Symptoms:** Redis OOM.

**Causes:**
- Large cache entries
- No eviction

**Solutions:**
1. Set maxmemory in redis.conf
2. Eviction policy: allkeys-lru
3. Monitor memory usage

## Async Processing Issues

### Thread Pool Full
**Symptoms:** Tasks rejected, emails not sent.

**Causes:**
- High load
- Queue capacity small
- Slow task execution

**Solutions:**
1. Increase pool size/queue
2. Monitor thread pool metrics
3. Optimize task code

### Audit Logs Missing
**Symptoms:** No audit entries.

**Causes:**
- Async failure
- DB insert error
- Sensitive data filtered

**Solutions:**
1. Check async logs for errors
2. Verify DB connection
3. Adjust filter patterns

## Logging Issues

### Logs Not Correlated
**Symptoms:** Hard to trace request.

**Causes:**
- MDC not set
- Async context lost

**Solutions:**
1. Ensure MDCFilter runs first
2. Use TaskDecorator for async MDC propagation

### Sensitive Data in Logs
**Symptoms:** Passwords in logs.

**Causes:**
- Filter not working
- Custom log statements

**Solutions:**
1. Check filter patterns
2. Use structured logging, avoid raw data

## Performance Issues

### High CPU
**Symptoms:** App slow.

**Causes:**
- Infinite loops
- Heavy computations
- GC pressure

**Solutions:**
1. Profile with VisualVM
2. Optimize code
3. Increase resources

### High Memory
**Symptoms:** OOM errors.

**Causes:**
- Leaks
- Large objects
- Cache too big

**Solutions:**
1. Heap dump analysis
2. Tune JVM: -Xmx
3. Reduce cache size

## Monitoring

### Tools
- **Spring Boot Actuator**: /actuator/health
- **Prometheus + Grafana**: Metrics dashboard
- **ELK Stack**: Log aggregation

### Key Metrics
- Request count/rate
- Error rates
- DB connection pool usage
- Redis hit/miss ratio
- Thread pool active/queue

### Alerts
- Error rate > 5%
- DB connections > 80%
- Response time > 2s

## Common Commands

### Docker
```bash
# View logs
docker-compose logs app

# Restart service
docker-compose restart app

# Exec into container
docker exec -it jwt-auth-system_app_1 bash
```

### Database
```bash
# Connect to MySQL
docker exec -it mysql mysql -u root -p jwt_auth_db

# Show slow queries
SHOW PROCESSLIST;
```

### Redis
```bash
# Connect to Redis
docker exec -it redis redis-cli

# Check memory
INFO memory
```

## Escalation

Nếu không fix được:
1. Check GitHub issues
2. Contact dev team
3. Rollback to previous version