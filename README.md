# StayWise – Multi-Hotel Booking Portal

A beginner-friendly MVP using Java 17, Spring Boot, MySQL and Angular. It demonstrates hotel search, date-based availability, server-side price calculation, booking lookup and cancellation.

## Features

- Five seeded sample hotels in Mumbai, Goa, Pune, Udaipur and Bengaluru.
- Search hotels by location.
- Check room inventory for a date range.
- Book one room using guest name and email.
- Server calculates nights and total price.
- Unique booking reference.
- Retrieve/cancel a booking using reference + email.
- Cancellation releases capacity because only `CONFIRMED` bookings count.
- No-Surprise Booking Summary displays the nightly rate, number of nights, total and cancellation policy.
- Cancellation policy is copied into the booking so later hotel policy edits do not change an existing booking.

## Requirements

- Java 17+
- Maven 3.9+
- MySQL 8+
- Node.js 20+ and npm

## 1. Create the database

```sql
CREATE DATABASE staywise;
```

## 2. Run the backend

From `backend/`, set database credentials if needed.

PowerShell:
```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
mvn spring-boot:run
```

macOS/Linux:
```bash
export DB_USERNAME=root
export DB_PASSWORD='your_mysql_password'
mvn spring-boot:run
```

The API starts at `http://localhost:8080`. Hibernate creates/updates tables and the application seeds five hotels on first startup.

## 3. Run the frontend

In a second terminal:

```bash
cd frontend
npm install
npm start
```

Open `http://localhost:4200`.

## API endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/hotels` | List all hotels |
| GET | `/api/hotels?location=Mumbai` | Search by location |
| GET | `/api/hotels/{id}` | Hotel details |
| GET | `/api/hotels/{id}/availability?checkIn=2026-12-10&checkOut=2026-12-12` | Check availability |
| POST | `/api/bookings` | Create booking |
| GET | `/api/bookings/{reference}?email=guest@example.com` | Retrieve booking |
| DELETE | `/api/bookings/{reference}?email=guest@example.com` | Cancel booking |

Example booking request:
```json
{
  "hotelId": 1,
  "checkIn": "2026-12-10",
  "checkOut": "2026-12-12",
  "guestName": "Aarav Shah",
  "guestEmail": "aarav@example.com"
}
```

## Booking and availability logic

A booking occupies a room when its status is `CONFIRMED` and its dates overlap the requested range:

```text
existingCheckIn < requestedCheckOut
AND existingCheckOut > requestedCheckIn
```

This uses a half-open date interval: a guest checking out on a date does not conflict with another guest checking in on that same date.

Available rooms = total inventory − count of overlapping confirmed bookings.

Booking creation runs in a transaction and obtains a pessimistic write lock on the room inventory row before rechecking capacity and inserting the booking. This serializes simultaneous booking attempts for the same hotel inventory. A cancelled booking no longer contributes to the overlap count.

## Assumptions and limitations

- Each hotel has one room category/inventory record for this MVP; `totalRooms` represents interchangeable rooms of that category.
- A booking reserves one room.
- The demo has no user accounts, payment processing, taxes, deposits or external email.
- The displayed platform fee is ₹0. The total is strictly nightly rate × nights.
- Cancellation changes status to `CANCELLED`; no refund/payment workflow exists.
- The sample cancellation policy is informational. The MVP does not enforce a refund deadline.
- `ddl-auto=update` is used for local development. Use Flyway/Liquibase migrations for production.
- This is an educational demo, not a production-ready reservation system.

## Tests

Run backend tests:
```bash
cd backend
mvn test
```

The included unit tests cover date validation. Add integration tests with a dedicated test database before production use. The full Spring Boot app must be compiled and run in an environment where Maven dependencies can be downloaded.

## Security notes

Do not commit real database credentials. Use environment variables or a secret manager. The reference + email lookup is a lightweight assignment requirement, not strong identity verification.
