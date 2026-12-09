# Hotel Reservation System

A desktop application for managing hotel rooms and reservations, built with **Java 21** and **JavaFX**.
The interface is available in **English and Greek**.

## Features

- **Two roles at login:** User (receptionist) and Admin (owner / manager)
- **Room dashboard:** see which rooms are available or occupied, mark them, and reserve a room in one click
- **New reservation form:** guest details, check-in / check-out dates, number of guests, extra services
  (breakfast, room service, airport transfer) and special requests, with input validation and
  date-conflict checks
- **Reservations list:** view, filter and cancel bookings
- **Smart search:** one search box that recognises a client name, a room number (`102`),
  a date (`15/12/2026`) or a booking number (`R-1005`)
- **Admin panel:** add, edit and delete rooms (type, price, capacity, facilities) and manage
  hotel services and their prices
- **English / Greek** language switch

## Requirements

- JDK 21 or newer
- Maven 3.8+ (or the Maven support built into IntelliJ IDEA)

JavaFX is downloaded automatically by Maven, so you don't need to install it separately.

## How to run

From the `hotel` folder:

```bash
cd hotel
mvn clean javafx:run
```

In IntelliJ IDEA, open `hotel/pom.xml` as a project and run
`com.example.hotelreservation.HelloApplication`.

## Demo accounts

| Role  | Username | Password |
|-------|----------|----------|
| User  | `user`   | `1234`   |
| Admin | `admin`  | `1234`   |

These are demo logins built into the app for testing; they are not real credentials.

## Project structure

```
hotel/
├── pom.xml
└── src/main/
    ├── java/com/example/hotelreservation/
    │   ├── HelloApplication.java   # Entry point
    │   ├── data/HotelData.java     # In-memory rooms, reservations and services (sample data)
    │   ├── model/                  # Room, Reservation
    │   ├── ui/                     # Login, Dashboard, Reservation form, Reservations,
    │   │                           # Search results, Admin views, navigation and shared components
    │   └── util/                   # I18n (English/Greek texts), Validator
    └── resources/com/example/hotelreservation/styles.css
```

## Notes

Data is kept in memory, so changes are reset when the application closes.
The guests in the sample data are fictional.
