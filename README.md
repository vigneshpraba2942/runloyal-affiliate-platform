# RunLoyal Multi-Tenant Affiliate Platform

Backend: Spring Boot (Java 17) – folder `backend_service`  
Frontend: Angular – folder `frontend_service`

## 1. How to run locally

### Backend (API)

1. Ensure PostgreSQL is running and create a database (default name `runloyal`).
2. Configure credentials if needed via env vars:
   - `DB_URL` (default `jdbc:postgresql://localhost:5432/runloyal`)
   - `DB_USER` (default `postgres`)
   - `DB_PASSWORD` (default `postgres`)
3. From `backend_service`:

```bash
./gradlew.bat bootRun
```

The service starts on `http://localhost:8080`. Flyway will create all tables.

### Frontend (Angular dashboard)

From `frontend_service`:

```bash
npm install
npm start
```

Open `http://localhost:4200`.

- Use **Tenants** to create businesses (HappyPaws, PetCarePro, etc.).
- Use **Affiliates / Items / Campaigns / Links / Orders / Analytics** to exercise the full flow.

### Docker (optional)

You can also run the whole stack with Docker:

1. From the repo root (`pet-software`):

```bash
docker-compose up --build
```

2. Services:
   - PostgreSQL: `localhost:5432`
   - Backend API (Spring Boot): `http://localhost:8080`
   - Frontend (Angular via Nginx): `http://localhost:4200`

The Angular app is built in the `frontend_service` image and served by Nginx; it talks to the backend at `http://localhost:8080` just like the local dev setup.

## 2. Architecture overview

### Multi-tenant model

- **Strategy**: **shared database, shared schema**, every table has a `tenant_id` column for isolation.
- Tenants are stored in the `tenants` table. All other tables reference tenants by `tenant_id` and are always filtered by that id in the service layer.
- This keeps operations simple (single DB, single Flyway migration set) while still isolating data per tenant and allowing per-tenant analytics.

Key tables (all with `tenant_id`):

- `tenants`, `affiliates`, `items`, `campaigns`
- `affiliate_links`
- `click_events`
- `orders`, `commissions`

### Backend layering

Each module follows a clean layering:

- `controller` – REST endpoints (`@RestController`)
- `service` – business logic, validation, multi-tenant checks
- `repository` – Spring Data JPA interfaces
- `entity` – JPA entities
- `dto` – request/response records

Modules:

- `tenant`, `affiliate`, `item`, `campaign`, `affiliateLink`, `tracking`, `order`, `analytics`

### Click tracking architecture

- Public endpoint: `GET /track?tenant=...&utm_source=...&utm_campaign=...&utm_item=...`
- Flow:
  1. `TrackingController` resolves tenant by domain, parses `utm_source` and `utm_campaign` into `affiliate_id` and `campaign_id` when possible.
  2. Extracts `ip_address` and `user_agent` from the HTTP request.
  3. Enqueues a `ClickEventEntity` into an **in-memory bounded queue** (`ClickTrackingService`, `LinkedBlockingQueue`).
  4. A background worker thread periodically drains the queue in **batches** and performs `saveAll(...)` into `click_events`.
- The controller is extremely lightweight (no DB call on the request thread) so it can sustain very high RPS.
- Queue size, batch size and flush interval are configurable via properties:
  - `runloyal.tracking.queue-capacity`
  - `runloyal.tracking.batch-size`
  - `runloyal.tracking.flush-interval-ms`
- This design can be swapped for Kafka by publishing click events to a topic instead of an in-memory queue, with a consumer performing batch inserts.

### Conversion attribution

- Conversions are posted via `POST /orders` with:
  - `tenant_id`, `item_id`, `order_value`, `utm_source`, `utm_campaign`.
- Attribution logic:
  - `utm_source` is expected to be like `affiliate_12` → we parse the trailing number as `affiliate_id`.
  - `utm_campaign` can be like `campaign_5` → trailing number parsed as `campaign_id`.
- The order is persisted into `orders` with these resolved IDs.
- A corresponding commission row is created in `commissions`:
  - `commission = order_value * 10%` (simple flat rule).

### Analytics & reporting

- Endpoint: `GET /tenants/{tenantId}/analytics/summary`
- Parameters:
  - `from` / `to` (ISO datetime, required)
  - Optional: `affiliateId`, `campaignId`, `itemId`
- Aggregations:
  - Clicks: `COUNT(*)` from `click_events`
  - Orders: `COUNT(*)` from `orders`
  - Revenue: `SUM(order_value)` from `orders`
  - Commission: `SUM(commission)` from `commissions`
- The analytics service uses indexed columns (`tenant_id`, `occurred_at`, `affiliate_id`, `campaign_id`, `item_id`) so queries remain efficient with high volume.

## 3. Scaling strategy

### High click volume (1M+ clicks/day)

- **Write path**:
  - Tracking requests do not hit the DB directly; they enqueue in memory and are flushed in configurable batches.
  - This reduces DB connection pressure and amortizes insert cost over many rows.
- **DB tuning**:
  - Proper indexes on `click_events(tenant_id, occurred_at DESC)` and by affiliate/campaign/item.
  - Partitioning by time or tenant can be added later if volume grows.
- **Next steps for more scale** (not implemented but supported by the design):
  - Replace in-memory queue with **Kafka** (or another message queue).
  - Use a dedicated consumer service for heavy writes and analytics pre-aggregation.

### Database scaling

- For this assignment a **single Postgres instance** is used.
- Horizontal options:
  - Read replicas for heavy analytics dashboards.
  - Time-based partitioning for `click_events` and `orders`.
  - In extreme cases, shard by tenant range.

## 4. Frontend overview

Angular app (`frontend_service`) provides a simple admin dashboard:

- **Tenants** – create and list tenants.
- **Affiliates** – per-tenant list + create.
- **Items** – per-tenant list + create (product/service).
- **Campaigns** – per-tenant list + create.
- **Links** – select tenant + affiliate + item (+ optional campaign) and generate affiliate tracking link.
- **Orders** – simulate purchases (conversions) using UTM source/campaign, see computed commission.
- **Analytics** – summary metrics (clicks, orders, revenue, commission) over a date range and tenant.

All HTTP calls are centralized in `ApiService` so the Angular components stay thin and focused on forms and tables.

## 5. Assumptions & limitations

- Authentication/authorization is omitted for simplicity; APIs are open.
- UTM conventions are fixed (`affiliate_123`, `campaign_456`).
- Commission rate is a single global 10%; no per-tenant commission rules.

