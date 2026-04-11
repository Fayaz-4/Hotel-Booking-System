# Hotel Booking Backend

Spring Boot backend for hotel booking with JWT authentication and user profile APIs.

## Local Run

1. Ensure MySQL is running and `hotel_booking` is reachable. Initial schema: run `hotel-booking-databases/data/hotel_booking_setup.sql` in MySQL (no `DROP TABLE`; optional data reset is a commented block in that file).
2. Configure DB credentials (recommended: env vars or `.env` file).
3. Run:

```bash
mvn spring-boot:run
```

### DB Credentials (Local)

The backend reads credentials in this order:

- `SPRING_DATASOURCE_USERNAME` / `SPRING_DATASOURCE_PASSWORD`
- `DB_USER` / `DB_PASSWORD`
- defaults: `hotel_user` / `hotel_pass`

Option A (PowerShell, per-terminal):

```powershell
$env:SPRING_DATASOURCE_USERNAME="root"
$env:SPRING_DATASOURCE_PASSWORD="your_mysql_password"
mvn spring-boot:run
```

Option B (`hotel-booking-backend/.env`, persistent on your machine):

Create `hotel-booking-backend/.env` (this repo ignores `.env`) with:

```properties
SPRING_DATASOURCE_USERNAME=root
SPRING_DATASOURCE_PASSWORD=your_mysql_password
```

## Auth Endpoints

- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/auth/forgot-password`
- `POST /api/auth/reset-password`

`/api/health` is public.

All other `/api/**` endpoints require `Authorization: Bearer <jwt>`.

## User Endpoints

- `GET /api/users/me`
- `PUT /api/users/me`

## Config Keys

- `jwt.secret`
- `jwt.expirationMillis`
- `jwt.resetPasswordTokenExpirationMillis`

Use environment variables or external config for production secrets.
