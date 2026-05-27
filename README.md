# ByteBites — Food Ordering App

Microservices food ordering platform with React frontend, API Gateway, and Eureka service discovery.

## Architecture

| Service | Port | Description |
|---------|------|-------------|
| discovery-server | 8761 | Eureka registry |
| api-gateway | **8080** | Entry point + JWT auth |
| user-service | 8081 | Register, login, users |
| restaurant-service | 8082 | Restaurants & menu |
| order-service | 8083 | Cart & orders |
| redis | 6379 | Restaurant cache |
| frontend (Vite) | 5173 | React UI |

## End-to-end flow

1. **Register** → `/register`
2. **Login** → JWT stored; profile loaded via `/api/users/me`
3. **Browse restaurants** → home page
4. **View menu** → add items to cart (quantities merge on repeat add)
5. **Cart** → review, remove items, place order with address
6. **Orders** → view history at `/orders`

## Quick start

### 1. Start backend (Docker)

Dockerfiles **compile Java inside the image** (they do not use an old `target/*.jar` on your machine).

```bash
cd ByteBites-Food-Ordering-app
docker compose up -d --build
```

If login or user id still fails after code changes, force a fresh user-service image:

```bash
docker compose build --no-cache user-service
docker compose up -d user-service
```

Wait until Eureka and all services are healthy (~1–2 minutes).

Verify gateway:

```bash
curl -X POST http://localhost:8080/api/users/login \
  -H "Content-Type: application/json" \
  -d '{"email":"you@example.com","password":"yourpassword"}'
```

### 2. Start frontend

```bash
cd frontend
npm install
npm run dev
```

Open **http://localhost:5173**

The Vite dev server proxies `/api` → `http://localhost:8080` (no CORS setup needed).

### 3. First use

- Register a new account (role: USER)
- Login
- You should see **ByteBites Kitchen** (seeded on first restaurant-service startup if DB was empty)
- Add menu items → Cart → Place order → Orders

## Configuration

- **JWT secret** must match in `user-service` and `api-gateway` (`jwt.secret` in `application.properties`).
- **Databases**: services use MySQL (defaults point to AWS RDS in `application.properties`). Override with env vars, e.g. `USER_DB_URL`, `USER_DB_USERNAME`, `USER_DB_PASSWORD`.
- **Frontend**: copy `frontend/.env.example` to `frontend/.env` if you need a custom API URL.

## API entry point

All client requests should go through the gateway:

```
http://localhost:8080/api/...
```

Public: `POST /api/users/register`, `POST /api/users/login`  
Authenticated: everything else with `Authorization: Bearer <token>`

## Troubleshooting

| Issue | Fix |
|-------|-----|
| `Failed to fetch` on login/register | Restart Vite after config changes; ensure gateway is on :8080 |
| `401 Unauthorized` | Clear `localStorage` in browser; login again |
| Empty restaurants list | Restart `restaurant-service` once to run seed data (empty DB only) |
| Docker daemon not running | Start Docker Desktop, then `docker compose up -d --build` |
| Cart duplicate error | Rebuild `order-service` after code updates |

## Rebuild a single service

```bash
docker compose up -d --build order-service
docker compose up -d --build api-gateway
```
