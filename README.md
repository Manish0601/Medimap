# MediMap

Find nearby pharmacies, check medicine availability and get real-time updates.

**Stack:** Java 17 · Spring Boot 3 · Spring Data JPA / Hibernate · MySQL 8 · Maven · HTML/CSS/JavaScript · Docker

## Run with Docker (recommended)

```
docker compose up --build
```
Open http://localhost:8080. The first start builds the app (a few minutes), starts MySQL, creates the tables and loads sample data.
Stop with `Ctrl+C`; `docker compose down -v` also deletes the database.

## Run without Docker

1. Install JDK 17+, Maven and MySQL 8, and start MySQL.
2. `export DB_USER=root DB_PASSWORD=your_password`
3. `mvn spring-boot:run` then open http://localhost:8080

## Demo logins

| Role | Email | Password | Lands on |
|---|---|---|---|
| User | user@medimap.com | User@123 | Dashboard, search, nearby, notifications |
| Pharmacy owner | owner@medimap.com | Owner@123 | Pharmacy dashboard, inventory |
| Admin | admin@medimap.com | Admin@123 | Admin dashboard, approvals |

New visitors can create a User account on the Register page.

## Pages (src/main/resources/static)

`index.html` · `login.html` · `register.html` · `dashboard.html` · `search.html` · `nearby.html` ·
`medicine-details.html` · `pharmacy-dashboard.html` · `admin-dashboard.html` · `notifications.html`

`js/common.js` (API client, session, layout), `js/pages.js` (each page), `css/app.css`.

## Backend layers

```
controller/   REST endpoints
service/      business logic (distance, availability, stock rules, auth, notifications)
repository/   Spring Data JPA interfaces
entity/       User, Pharmacy, Medicine, Stock, Notification, SavedMedicine
dto/          request/response shapes
exception/    global JSON error handling (400/401/403/404/409)
config/       CORS + sample-data seeder
```

## REST API

Sign in with `POST /api/auth/login`, then send `Authorization: Bearer <token>`.

| Method | Endpoint | Who | Purpose |
|---|---|---|---|
| POST | `/api/auth/register`, `/api/auth/login` | public | Create account / sign in |
| GET | `/api/auth/me` | any | Current user |
| GET | `/api/medicines/search?name=` | public | Results with availability and lowest price |
| GET | `/api/medicines/{id}` | public | Medicine details |
| GET | `/api/medicines/availability?name=&lat=&lng=&radiusKm=` | public | Pharmacies that have it in stock, nearest first |
| GET | `/api/pharmacies/nearby?lat=&lng=&radiusKm=` | public | Approved pharmacies within radius |
| GET | `/api/me/dashboard` | user | Name, search count, unread notifications |
| GET, POST, DELETE | `/api/me/saved[/{medicineId}]` | user | "My List" |
| GET, POST | `/api/notifications`, `/api/notifications/read-all` | any | Notifications |
| GET | `/api/owner/dashboard` | pharmacy | Stats and inventory |
| POST | `/api/owner/inventory` | pharmacy | Add medicine / update stock and price |
| GET | `/api/admin/stats`, `/api/admin/pending` | admin | Totals, growth, availability, pending pharmacies |
| POST | `/api/admin/pharmacies/{id}/approve` | admin | Approve a pharmacy |
| POST, PUT, DELETE | `/api/pharmacies`, `/api/medicines` | admin | Manage records |

Notifications are created automatically: people who saved a medicine are told when a pharmacy restocks it,
and a pharmacy owner is told when an item drops below 20 units.
