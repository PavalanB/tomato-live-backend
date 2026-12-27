# Tomato Live backend (Java 21 / Spring Boot / MySQL)

## Run
1. Create database: `CREATE DATABASE tomato_live;`
2. Set environment variables (recommended):
   - `DB_USERNAME=root`
   - `DB_PASSWORD=your_mysql_password`
   - `JWT_SECRET` to a random secret of at least 32 bytes
   - `PAYMENT_WEBHOOK_SECRET=whsec_aiopen_r2_test`
3. Run: `mvn spring-boot:run`
4. OpenAPI UI: `http://localhost:8080/docs` (or `/swagger-ui/index.html` depending on springdoc defaults; configure redirect if needed).

## APIs
- `POST /api/auth/register` body `{ "name":"...", "email":"...", "password":"..." }`
- `POST /api/auth/login` body `{ "email":"...", "password":"..." }`
- `POST /api/orders` CUSTOMER, `Idempotency-Key` header, body `{ "total": 450.50 }`
- `GET /api/orders/{id}` authenticated owner
- `PATCH /api/orders/{id}/status` RESTAURANT/RIDER/ADMIN body `{ "status":"ACCEPTED" }`
- `POST /api/riders/{id}/location` RIDER body `{ "lat":13.0,"lng":80.2 }`
- `GET /api/riders/{id}/offers` RIDER
- `GET /api/orders/{id}/track` SSE
- `POST /api/payments/webhook` signed webhook
- `POST /api/eval/actors` when `EVAL_ENABLED=true`

## Important implementation scope
This is a runnable starter baseline, not a fully acceptance-tested production implementation. Rider location and dispatch offer storage are in-memory (not durable/shared); dispatch worker, nearest-rider selection, offer timeout/acceptance concurrency, live tracking event publication, payment-to-order state integration, and AI support tool execution still require completion. Do not claim those requirements as complete. The webhook's idempotency set is also in-memory. Replace these with durable queue/database/Redis-backed implementations before production or evaluation requiring multi-instance correctness.
