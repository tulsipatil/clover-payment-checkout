# Clover Payment Gateway Checkout (Spring Boot)

Small checkout app for the Clover sandbox - connects to a merchant via OAuth2,
creates an order with a line item, charges a test card through Clover's
Ecommerce (Pay) API, and stores the result.

## Flow

```
Browser ──/oauth/connect──► Spring Boot ──► Clover authorize page
Browser ◄── redirect with code ── Clover
Browser ──/oauth/callback (code, merchant_id)──► Spring Boot ──► exchange code for tokens
                                                        │
                                                        ▼ stored in Postgres (merchant_token)

Checkout form ──POST /api/checkout {amount, description, card}──► Spring Boot
   → create order, add line item    (Orders API v3, OAuth bearer token)
   → tokenize card, create charge   (Ecommerce Pay API, PAKMS key)
   → save Transaction row, return JSON
Checkout form ◄── success/failure + recent transaction log
```

A couple of things worth knowing about the design:

- **OAuth2** - this app never sees the merchant's Clover password. They log in
  on Clover's side and approve the app, and we get back a scoped access token
  (only good for what they approved, and revocable from their Clover dashboard
  at any time).
- **Payments don't use the OAuth token** - Clover keeps "manage merchant data"
  (Orders API) separate from "move money" (Ecommerce/Pay API, PAKMS key pair).
  Card numbers go to `/v1/tokens` with a public key and come back as a
  one-time `clv_...` token, so raw card numbers never touch our server or DB.
  That token then gets charged via `/v1/charges` with the private key.

## API calls made

| Step | Method & URL | Auth | Purpose |
|------|---------------|------|---------|
| Authorize | `GET https://sandbox.dev.clover.com/oauth/v2/authorize?client_id=...&redirect_uri=...` | - | Send merchant to Clover to approve access |
| Token exchange | `POST https://apisandbox.dev.clover.com/oauth/v2/token` | JSON body `client_id`, `client_secret`, `code` | Exchange auth code for access/refresh token |
| Create order | `POST https://apisandbox.dev.clover.com/v3/merchants/{mId}/orders` | `Bearer {access_token}` | Create a new open order |
| Add line item | `POST https://apisandbox.dev.clover.com/v3/merchants/{mId}/orders/{orderId}/line_items` | `Bearer {access_token}` | Add product name + price (cents) to the order |
| Tokenize card | `POST https://token-sandbox.dev.clover.com/v1/tokens` | `apikey: {ecomm public key}` | Turn raw card details into a `clv_...` source token |
| Create charge | `POST https://scl-sandbox.dev.clover.com/v1/charges` | `Bearer {ecomm private key}` | Charge the source token for the order amount |

## Prerequisites

- Java 17+, the included Maven wrapper (`./mvnw`)
- PostgreSQL running locally (default expects db `clover_payments` on `localhost:5432`, user `postgres`)
- A Clover Developer **sandbox** account with:
  - An app with **App ID** + **App Secret**, redirect URL set to `http://localhost:8080/oauth/callback`
  - A sandbox **test merchant** with the app installed
  - **Ecommerce API (PAKMS) public + private keys** generated for that app

## Setup

1. Create the database:
   ```sql
   CREATE DATABASE clover_payments;
   ```
2. Copy `application-local.properties.example` to `application-local.properties`
   (gitignored, never committed) and fill in your values:
   ```
   cp src/main/resources/application-local.properties.example src/main/resources/application-local.properties
   ```
   ```
   spring.datasource.password=your_postgres_password
   clover.app-id=your_clover_app_id
   clover.app-secret=your_clover_app_secret
   clover.ecomm-public-key=your_ecomm_pakms_public_key
   clover.ecomm-private-key=your_ecomm_pakms_private_key
   ```
   This is loaded automatically via the `local` Spring profile, which is active
   by default. (You can also set `CLOVER_APP_ID`, `CLOVER_APP_SECRET`,
   `CLOVER_ECOMM_PUBLIC_KEY`, `CLOVER_ECOMM_PRIVATE_KEY`, `DB_USERNAME`,
   `DB_PASSWORD` as env vars instead - `application.properties` reads those too.)
3. Run the app:
   ```
   ./mvnw spring-boot:run
   ```
4. Open `http://localhost:8080`, click **Connect to Clover**, approve the app
   for your sandbox test merchant. You'll get redirected back with
   `?connected=true`.
5. Fill in the checkout form with a [Clover sandbox test card](https://docs.clover.com/dev/docs/test-card-numbers) -
   e.g. Visa `4242 4242 4242 4242`, any future expiry, any 3-digit CVV - and
   submit. The result (success/failure + payment id) shows up, and every
   attempt is logged in **Recent transactions** and the `transaction_log` table.

## Error handling

- No merchant connected yet → `/api/checkout` returns `401`, pointing you to `/oauth/connect`.
- Any failed Clover call (bad request, network error, declined charge) is caught,
  logged to `transaction_log` with status `error`, and returned as
  `{timestamp, status, error, message}`.
- Missing/invalid request fields → `400` with a field-level message.

## Project structure

```
src/main/java/com/tulsi/paymentcloverapi/
├── config/        CloverProperties (all Clover URLs/keys), RestTemplate bean
├── controller/     OAuthController (/oauth/*), PaymentController (/api/*)
├── service/        CloverOAuthService, CloverOrderService, CloverPaymentService
├── entity/         MerchantToken, Transaction (JPA / Postgres)
├── repository/      Spring Data repositories
├── dto/            Request/response records for Clover APIs and our own API
├── exception/      CloverApiException + GlobalExceptionHandler
└── util/           CloverHttpUtil (bearer headers, error wrapping)

src/main/resources/static/   index.html, script.js, style.css (checkout UI)
```

## Screenshots

**Connect to Clover**
![Connect to Clover](docs/screenshots/connect.png)

**Checkout form**
![Checkout form](docs/screenshots/checkout-form.png)

**Successful payment result**
![Successful payment](docs/screenshots/payment-success.png)

**Recent transactions**
![Recent transactions](docs/screenshots/transactions.png)

### Postman API calls

**Create order**
![Create order](docs/screenshots/postman-create-order.png)

**Add line item**
![Add line item](docs/screenshots/postman-add-line-item.png)

**Tokenize card**
![Tokenize card](docs/screenshots/postman-tokenize.png)

**Create charge**
![Create charge](docs/screenshots/postman-charge.png)
