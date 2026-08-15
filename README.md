# Grand Java Hotel — src.Room Search, Booking & Management System

A console-based Java system for searching, booking, and managing hotel
room reservations, built with clean OOP layering and CSV-based file
persistence (acting as the system's "database").

## Architecture

| Layer | Class | Responsibility |
|---|---|---|
| Domain | `RoomCategory` | Standard / Deluxe / Suite, each with a base nightly rate |
| Domain | `Room` | A physical room: number, category, price, in-service flag |
| Domain | `Guest` | Name, email, phone for whoever books |
| Domain | `Reservation` | A booking: guest, room, dates, status, payment status, transaction ID |
| Payments | `PaymentSimulator` | Simulates card charges and refunds (mock transaction IDs, ~5% simulated decline rate) |
| Persistence | `HotelDataStore` | **All** file I/O — reads/writes `rooms.csv` and `reservations.csv` |
| Business logic | `HotelService` | Search availability, book, cancel, date-overlap checking, reservation ID generation |
| UI | `HotelBookingApp` | Console menu tying it all together |

This is a layered design: the UI only talks to `HotelService`, and only
`HotelDataStore` touches the filesystem — so the storage backend (e.g.
swapping CSV files for a real JDBC database later) can be replaced
without touching business logic or the UI.

## How to run

```bash
javac *.java
java src.HotelBookingApp
```

On first run, `rooms.csv` is auto-created with 15 default rooms (6
Standard, 5 Deluxe, 4 Suite). `reservations.csv` is created the first
time a booking is made.

## Features

- **Search rooms** by category and date range — only rooms with no
  overlapping *confirmed* reservation for those dates are shown.
- **Book a room** — collects guest details, simulates a card payment,
  and only confirms the reservation if payment succeeds.
- **Cancel a reservation** — flips status to `CANCELLED` and simulates
  a refund if the original payment had succeeded.
- **View booking details** by reservation ID (full itemized summary).
- **Admin view** of all bookings, and a **guest view** by email.
- **Double-booking prevention** via date-range overlap checks against
  all confirmed reservations for a room.

## File formats

`rooms.csv`:
```
roomNumber,category,pricePerNight,inService
101,STANDARD,79.99,true
```

`reservations.csv`:
```
reservationId,guestName,guestEmail,guestPhone,roomNumber,checkIn,checkOut,totalAmount,status,paymentStatus,transactionId
R0001,John Doe,john@example.com,555-1234,101,2026-09-01,2026-09-04,239.97,CONFIRMED,PAID,TXN-...
```

## Notes

- Dates use `YYYY-MM-DD` format.
- Payment is fully simulated — no real card processor is contacted.
- Card numbers must be 13–19 digits and CVV 3–4 digits to pass basic validation.
