# API Documentation

## Tổng quan

APIs sử dụng RESTful design, JSON request/response, JWT authentication.

## Authentication APIs

### POST /auth/login
Đăng nhập user.

**Request Body:**
```json
{
  "username": "string",
  "password": "string",
  "deviceId": "string"
}
```

**Response:**
```json
{
  "accessToken": "string",
  "refreshToken": "string",
  "tokenType": "Bearer"
}
```

**Errors:**
- 401: Invalid credentials
- 400: Bad request

### POST /auth/refresh
Refresh access token.

**Request Body:**
```json
{
  "refreshToken": "string",
  "deviceId": "string"
}
```

**Response:** Same as login.

**Errors:**
- 401: Invalid/expired token

### POST /auth/logout
Đăng xuất.

**Request Body:**
```json
{
  "refreshToken": "string",
  "deviceId": "string"
}
```

**Response:** 200 OK

### POST /auth/force-logout/{userId}
Admin force logout user.

**Headers:** Authorization: Bearer <token>

**Response:** 200 OK

## Order APIs

### POST /api/orders
Tạo order.

**Headers:** Authorization: Bearer <token>

**Request Body:**
```json
{
  "userId": 1,
  "productId": "prod123",
  "quantity": 2,
  "totalAmount": 100.0
}
```

**Response:**
```json
{
  "id": 1,
  "userId": 1,
  "totalAmount": 100.0,
  "status": "CONFIRMED",
  "createdAt": "2023-01-01T00:00:00"
}
```

### GET /api/orders
Lấy danh sách orders (cursor pagination).

**Headers:** Authorization: Bearer <token>

**Query Params:**
- cursor: LocalDateTime (optional)
- size: int (default 20)
- userId: Long (optional)

**Response:**
```json
{
  "orders": [
    {
      "id": 1,
      "userId": 1,
      "totalAmount": 100.0,
      "status": "CONFIRMED",
      "createdAt": "2023-01-01T00:00:00"
    }
  ],
  "nextCursor": "2023-01-01T00:00:00",
  "hasNext": true
}
```

### POST /api/orders/{orderId}/cancel
Hủy order.

**Headers:** Authorization: Bearer <token>

**Response:** 200 OK

## Permission APIs

### POST /api/permissions/grant-role
Grant role cho user.

**Headers:** Authorization: Bearer <token>

**Request Body:**
```json
{
  "userId": 1,
  "roleName": "ADMIN"
}
```

**Response:** 200 OK

### POST /api/permissions/revoke-role
Revoke role từ user.

**Headers:** Authorization: Bearer <token>

**Request Body:**
```json
{
  "userId": 1,
  "roleName": "ADMIN"
}
```

**Response:** 200 OK

## Error Responses

Tất cả errors trả về JSON:
```json
{
  "timestamp": "2023-01-01T00:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/auth/login"
}
```

## Rate Limiting

- Global: 100 req/min per IP
- Auth: 10 req/min per user

## Versioning

APIs versioned qua URL: /v1/auth/login

## Testing với Postman

1. Import collection từ `docs/postman_collection.json`
2. Set environment variables: base_url (http://localhost:8080), access_token, refresh_token, device_id
3. Run login để get tokens, set cho requests khác.
4. Test từng API theo thứ tự: Auth → Orders → Permissions → Examples