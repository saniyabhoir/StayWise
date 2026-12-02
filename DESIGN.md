# StayWise – Design Notes

## Problem addressed

Hotel booking flows can create uncertainty around availability, the final amount and cancellation conditions. StayWise keeps those details visible before confirmation and provides a simple way to retrieve a reservation.

## Architecture

```text
Angular UI
   |
   | HTTP / JSON
   v
Spring Boot REST Controllers
   |
   v
Services (validation, pricing, capacity, transactions)
   |
   v
Spring Data JPA Repositories
   |
   v
MySQL (hotels, amenities, room inventory, bookings)
```

## Data model

- `Hotel`: property details and current cancellation policy.
- `Room`: one inventory row per hotel, with room type, price per night and total capacity.
- `Booking`: one room reservation, guest details, dates, calculated price, status and cancellation-policy snapshot.
- `hotel_amenities`: collection table for amenity labels.

Relationship: Hotel 1 → 1 Room inventory in this simplified MVP; Room 1 → many Bookings.

## Price calculation

The backend calculates:

`nights = DAYS(checkOut - checkIn)`

`total = pricePerNight × nights`

The browser's displayed estimate is informational only. The server reads the stored room rate and calculates the authoritative total during booking creation.

## Overlap and capacity

Two date ranges overlap if:

`existingCheckIn < requestedCheckOut AND existingCheckOut > requestedCheckIn`

The strict inequalities allow same-day checkout/check-in turnover. Cancelled bookings are excluded.

To reduce race conditions, the booking service starts a transaction, locks the room inventory row with `PESSIMISTIC_WRITE`, rechecks overlapping confirmed bookings, then inserts the reservation. All bookings for the same inventory row are serialized.

## No-Surprise Booking Summary

Before confirmation, the UI shows nightly price, number of nights, total, zero platform fee and cancellation policy. The booking stores a copy of the policy text. This means changing a hotel's current policy later does not rewrite the terms shown for an older booking.

## Trade-offs

- One room category per hotel keeps the demo small; a larger system would model multiple room types and possibly physical room assignments.
- No login/payment integration keeps the assignment focused on booking logic.
- `ddl-auto=update` speeds up local setup but is not a substitute for versioned database migrations.
- Cancellation is represented as a status change; refunds are outside scope.
