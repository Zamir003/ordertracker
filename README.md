# OrderTracker

Backend for e-commerce order management. Payment and shipping providers report events through signed webhooks, order statuses are updated automatically, and customers are notified by email and in real time over WebSocket.

## Features

- Registration and login with JWT, `USER` and `ADMIN` roles
- Create, view, edit and cancel orders, with a full status history
- Payment and shipment webhooks: HMAC signature check, duplicate detection, asynchronous processing
- Webhook log for admins: payload, returned HTTP status, result and reason
- Emails on status changes, failed emails are retried automatically
- Real-time status updates over WebSocket (STOMP)
- CSV export of orders and status history
- Admin dashboard API: orders and revenue, webhook success rate, emails
- One error format for the whole API (Problem Detail, RFC 9457)
- API documentation with Swagger UI

## Tech stack

- Java 21, Spring Boot 4, Maven
- Spring Modulith
- Spring Security, JWT (JJWT)
- Spring Data JPA, PostgreSQL, Flyway
- Spring WebSocket, Spring Mail
- springdoc-openapi (Swagger UI)
- JUnit, Testcontainers
- Docker Compose

## Architecture

The application is a **modular monolith**: one deployable application, split into modules by business domain. Modules use each other only through their public API, and a test verifies these boundaries with Spring Modulith.

```mermaid
graph TD
    webhook --> order
    notification --> order
    notification --> user
```

| Module | Responsibility |
|---|---|
| `user` | Registration, login, JWT, roles |
| `order` | Orders, status transitions, status history, CSV export |
| `webhook` | Receiving payment and shipment events, webhook log |
| `notification` | Emails and WebSocket updates |
| `common` | Error format, OpenAPI and web settings, used by all modules |

`order` does not know who is interested in its changes. It publishes an `OrderStatusChanged` event, and `notification` listens to it. Events are stored in the database, so an email is not lost if the application stops.

### Order statuses

```mermaid
stateDiagram-v2
    [*] --> PENDING_PAYMENT
    PENDING_PAYMENT --> PAID
    PENDING_PAYMENT --> PAYMENT_FAILED
    PENDING_PAYMENT --> CANCELLED
    PAYMENT_FAILED --> PAID
    PAYMENT_FAILED --> CANCELLED
    PAID --> SHIPPED
    PAID --> DELIVERED
    SHIPPED --> DELIVERED
    DELIVERED --> [*]
    CANCELLED --> [*]
```

- An order can be edited only in `PENDING_PAYMENT`.
- `PAID` can change directly to `DELIVERED`, because webhooks can arrive out of order.

## Getting started

### 1. Configure

Copy the example file and fill in the empty values:

```bash
cp .env.example .env
```

| Variable | Description |
|---|---|
| `DB_PASSWORD` | Any password for the local database |
| `JWT_SECRET` | `openssl rand -base64 48` |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | The first admin, created at startup if no admin exists |
| `PAYMENT_WEBHOOK_SECRET` | `openssl rand -hex 32` |
| `SHIPMENT_WEBHOOK_SECRET` | `openssl rand -hex 32`, a different value |

The other variables have working defaults for local use. `ALLOWED_ORIGINS` lists the sites that may call the API and open a WebSocket from a browser.

### 2. Run

**Everything in Docker:**

```bash
docker compose up -d --build
```

**Or the application on your machine** (requires Java 21), with the database and mail server in Docker:

```bash
docker compose up -d postgres mailpit
./mvnw spring-boot:run
```

### 3. Open

| Address | What |
|---|---|
| http://localhost:8080/swagger-ui.html | Swagger UI |
| http://localhost:8025 | Mailpit, shows the emails sent by the application |

To call protected endpoints in Swagger UI, log in with `POST /api/auth/login`, copy `accessToken` and paste it into **Authorize**.

## API

| Method | Path | Access |
|---|---|---|
| POST | `/api/auth/register` | Public |
| POST | `/api/auth/login` | Public |
| POST | `/api/orders` | Authenticated |
| GET | `/api/orders` | Own orders, admin: all |
| GET | `/api/orders/{id}` | Owner, admin |
| PUT | `/api/orders/{id}` | Owner |
| DELETE | `/api/orders/{id}` | Owner, admin |
| GET | `/api/orders/{id}/history` | Owner, admin |
| GET | `/api/orders/export` | Own orders, admin: all |
| GET | `/api/orders/export/history` | Own orders, admin: all |
| POST | `/api/webhooks/payment` | HMAC signature |
| POST | `/api/webhooks/shipment` | HMAC signature |
| GET | `/api/admin/webhook-logs` | Admin |
| GET | `/api/admin/webhook-logs/{id}` | Admin |
| GET | `/api/admin/dashboard/orders` | Admin |
| GET | `/api/admin/dashboard/webhooks` | Admin |
| GET | `/api/admin/dashboard/notifications` | Admin |

- Protected endpoints expect the header `Authorization: Bearer <token>`. A token is valid for 1 hour.
- `DELETE` cancels an order, it is never removed from the database.
- The CSV export accepts `from` and `to` (for example `?from=2026-12-01&to=2026-12-31`), which filter by the date the order was created. Without them it covers the last 30 days. A file has at most 10,000 rows.

Every error has a stable `code` for clients. Validation errors also contain an `errors` list:

```json
{
  "title": "Conflict",
  "status": 409,
  "detail": "Only an order that is pending payment can be edited",
  "instance": "/api/orders/15",
  "code": "ORDER_NOT_EDITABLE"
}
```

## Webhooks

| Endpoint | Event types |
|---|---|
| `/api/webhooks/payment` | `payment.succeeded`, `payment.failed` |
| `/api/webhooks/shipment` | `shipment.shipped`, `shipment.delivered` |

The `X-Signature` header contains the HMAC-SHA256 of the raw request body as a hex string, calculated with the secret of the provider. Example in Bash:

```bash
SECRET='value of PAYMENT_WEBHOOK_SECRET'
BODY='{"eventId":"evt_1001","type":"payment.succeeded","orderId":1,"occurredAt":"2026-12-27T10:00:00Z"}'
SIGNATURE=$(printf '%s' "$BODY" | openssl dgst -sha256 -hmac "$SECRET" | awk '{print $NF}')

curl -i http://localhost:8080/api/webhooks/payment \
  -H 'Content-Type: application/json' \
  -H "X-Signature: $SIGNATURE" \
  -d "$BODY"
```

A valid event is saved and answered with `202 Accepted`, then processed in the background. If the order is being changed by another operation at that moment, processing is tried up to 3 times.

| Log status | Meaning |
|---|---|
| `RECEIVED` | Saved, not processed yet |
| `PROCESSED` | The order was updated |
| `IGNORED` | Unknown event type, or the order status does not allow the change |
| `FAILED` | The order was not found, or processing failed |
| `DUPLICATE` | The event was already received, not processed again |
| `INVALID` | Valid signature, but an unreadable or incomplete payload (`400`) |
| `REJECTED` | Missing or invalid signature (`401`), the payload is not stored |

## Real-time updates

Connect to `ws://localhost:8080/ws` with a STOMP client and send the token in the `CONNECT` frame. Example with [`@stomp/stompjs`](https://www.npmjs.com/package/@stomp/stompjs):

```js
import { Client } from '@stomp/stompjs';

const client = new Client({
  brokerURL: 'ws://localhost:8080/ws',
  connectHeaders: { Authorization: `Bearer ${accessToken}` },
  onConnect: () => {
    client.subscribe('/user/queue/orders', (message) => {
      console.log(JSON.parse(message.body));
    });
  },
});

client.activate();
```

| Destination | Who can subscribe | Receives |
|---|---|---|
| `/user/queue/orders` | Any user | Updates of their own orders |
| `/topic/orders` | Admin | Updates of all orders |

```json
{
  "orderId": 15,
  "fromStatus": "PENDING_PAYMENT",
  "toStatus": "PAID",
  "changedAt": "2026-12-27T10:00:01Z"
}
```

- The server closes the connection when the token expires. Log in again and reconnect with a new token.
- Updates sent while a client is disconnected are not delivered later. Load the current state with `GET /api/orders` after connecting.

## Tests

The tests start PostgreSQL with Testcontainers, so Docker must be running. The `.env` file must be filled in as well.

```bash
./mvnw test
```

They cover the module boundaries, the error format and the main webhook scenarios.

## Limitations

- There is no product catalog: an order item holds a product name, a unit price and a quantity.
- Payment and shipping providers are simulated with the webhook format above.
- Refunds are out of scope, so a paid order cannot be cancelled.
- There are no refresh tokens.
- WebSocket updates use an in-memory broker and work with a single application instance.
