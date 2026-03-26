# Smart Queue & Token Management System

Spring Boot backend for token generation and queue handling with FIFO, VIP priority, wait-time prediction, simulated notifications, and WebSocket-based live updates.

## Package Structure

```text
src/main/java/com/smartqueue
|-- config
|-- controller
|-- dto
|-- exception
|-- model
|-- repository
`-- service
```

## Included Features

- Token creation with queue number assignment
- Queue storage in MySQL
- FIFO queue engine
- VIP and emergency priority support
- Multiple hospital counters
- Wait time prediction
- Simulated SMS/email notifications through logs
- Real-time queue and token updates over WebSockets
- Admin APIs for status updates and queue monitoring

## Main REST APIs

- `POST /api/tokens`
- `GET /api/tokens/{tokenId}`
- `GET /api/tokens/{tokenId}/wait-time`
- `PATCH /api/tokens/{tokenId}/status`
- `DELETE /api/tokens/{tokenId}`
- `GET /api/queues/{queueCode}/status`
- `POST /api/queues/{queueCode}/next`
- `GET /api/admin/queues/{queueCode}`
- `PATCH /api/admin/tokens/{tokenId}`
- `DELETE /api/admin/tokens/{tokenId}`

## Example Create Token Request

```json
{
  "fullName": "Aman Verma",
  "phoneNumber": "+919999999999",
  "email": "aman@example.com",
  "queueCode": "HOSP-GEN",
  "priority": "VIP"
}
```

## WebSocket Endpoint and Topics

- Endpoint: `/ws-queue`
- Queue events: `/topic/queues/{queueCode}/events`
- Queue status: `/topic/queues/{queueCode}/status`
- Token updates: `/topic/tokens/{tokenId}`

## Run

1. Update MySQL credentials in `src/main/resources/application.properties` if needed.
2. Make sure MySQL is running locally.
3. Run `mvn clean package`
4. Run `mvn spring-boot:run`

Sample queues and tokens are inserted automatically on first startup.
