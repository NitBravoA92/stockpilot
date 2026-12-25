# StockPilot

Multi-tenant inventory, point of sale, and invoicing in one Spring Boot process. MySQL is the system of record.

## Tenancy

A user belongs to exactly one tenant. Passwords live in memory. Tenants live in MySQL.

Flyway inserts `NORTH` and `SOUTH`. On startup, `TenantDataInitializer` inserts either code only when that row is missing.

After HTTP Basic succeeds, a filter reads `X-Tenant-Id`. The value is the tenant code (`NORTH` or `SOUTH`). A missing header, or a code other than the user's tenant, returns 403. The filter stores that tenant's numeric id on the request thread and clears it when the request ends.

Repositories load a row with `findByIdAndTenantId`. A product, sale, or invoice owned by the other tenant is a 404.

| User | Password | Role | Tenant |
| --- | --- | --- | --- |
| maria | maria-secret | CLERK | NORTH |
| north-admin | north-secret | ADMIN | NORTH |
| south-clerk | south-secret | CLERK | SOUTH |

`catalog` does not reference `sale` or `invoice`. `sale` uses `catalog` and `inventory`. `invoice` reads a completed sale.

## Sale transaction

`POST /api/v1/sales` opens a `DRAFT`. Each line copies `unitPriceMinor` at the moment it is added. `completeSale` runs in one database transaction. A sale that is no longer a draft returns 422 `SALE_NOT_DRAFT`. An inactive product returns 422 `PRODUCT_INACTIVE` when the line is added. If any line asks for more stock than is on hand, the call returns 422 `INSUFFICIENT_STOCK` and the transaction rolls back, so `quantityOnHand` stays as it was. When every line fits, stock decreases for each line and the sale stores `paymentMethod` as `CASH` or `CARD`.

An invoice is created only from a `COMPLETED` sale. The number is `{tenantCode}-{sequence}` with a six-digit sequence unique per tenant, for example `NORTH-000001`. The invoice stores `totalMinor`. `GET /api/v1/invoices/{invoiceId}/pdf` returns `application/pdf` rendered with OpenPDF (invoice number, tenant, lines, total).

## Run

Requires Java 25. Docker is required for the MySQL process below.

```bash
docker compose up -d
.\mvnw.cmd spring-boot:run
```

The API listens on port 8090. Compose publishes MySQL 8.4 on `localhost:3308`. Database, user, and password are `stockpilot`. Hibernate `ddl-auto` is `validate`. Open-in-view is off.

Swagger UI: `http://localhost:8090/swagger-ui.html`  
Health: `http://localhost:8090/actuator/health`  

Those two are public. `/api/**` requires basic auth and `X-Tenant-Id`.

```bash
curl.exe -u maria:maria-secret -H "X-Tenant-Id: NORTH" -H "Content-Type: application/json" -d "{\"sku\":\"COF-1\",\"productName\":\"Coffee\",\"unitPriceMinor\":250,\"isActive\":true}" http://localhost:8090/api/v1/products

curl.exe -u maria:maria-secret -H "X-Tenant-Id: NORTH" -H "Content-Type: application/json" -d "{\"quantityReceived\":5}" http://localhost:8090/api/v1/products/1/receipts

curl.exe -u maria:maria-secret -H "X-Tenant-Id: NORTH" -X POST http://localhost:8090/api/v1/sales

curl.exe -u maria:maria-secret -H "X-Tenant-Id: NORTH" -H "Content-Type: application/json" -d "{\"productId\":1,\"quantity\":2}" http://localhost:8090/api/v1/sales/1/lines

curl.exe -u maria:maria-secret -H "X-Tenant-Id: NORTH" -H "Content-Type: application/json" -d "{\"paymentMethod\":\"CASH\"}" http://localhost:8090/api/v1/sales/1/completion

curl.exe -u maria:maria-secret -H "X-Tenant-Id: NORTH" -X POST http://localhost:8090/api/v1/sales/1/invoice

curl.exe -u maria:maria-secret -H "X-Tenant-Id: NORTH" -H "Accept: application/pdf" -o invoice.pdf http://localhost:8090/api/v1/invoices/1/pdf
```

Replace the ids with the values returned by the previous call.

## Tests

```bash
.\mvnw.cmd test
```

Unit tests cover the sale total and a stock decrease that would go negative. ArchUnit rejects a catalog type that references sale or invoice. The API test starts MySQL 8.4 with Testcontainers and `@ServiceConnection`. North creates a product, receives stock, completes a sale, and downloads a PDF that starts with `%PDF`. Completing that sale again returns 422 `SALE_NOT_DRAFT`. A second sale that exceeds the remaining quantity returns 422 `INSUFFICIENT_STOCK` and leaves the quantity unchanged. South, authenticated as `south-clerk` with `X-Tenant-Id: SOUTH`, receives 404 when reading or selling the North product.

## Out of scope

Stripe and any other payment-provider call. `CARD` is only a value recorded on the sale. JasperReports. This slice renders invoice bytes with OpenPDF.

## Counter UI

The Angular app in `frontend` proxies `/api` to port 8090 and sends `X-Tenant-Id` from the signed-in account. Start MySQL and the API, then:

```powershell
cd frontend
npm start
```

Open `http://localhost:4201`. Accounts on the sign-in card: `maria` and `north-admin` for NORTH, `south-clerk` for SOUTH.
