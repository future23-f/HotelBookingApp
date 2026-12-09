package com.example.hotelreservation.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Reservation {
    private final String id;
    private final String firstName;
    private final String lastName;
    private final String phone;
    private final String email;
    private final Room room;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private final int guests;
    private final String service;
    private final String requests;
    private final double total;
    private String status;

    public Reservation(String id, String firstName, String lastName, String phone, String email,
                       Room room, LocalDate checkIn, LocalDate checkOut, int guests,
                       String service, String requests, double total, String status) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.email = email;
        this.room = room;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.guests = guests;
        this.service = service;
        this.requests = requests;
        this.total = total;
        this.status = status;
    }

    public String getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getFullName() { return firstName + " " + lastName; }
    public String getShortName() { return firstName.charAt(0) + ". " + lastName; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public Room getRoom() { return room; }
    public LocalDate getCheckIn() { return checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public int getGuests() { return guests; }
    public String getService() { return service; }
    public String getRequests() { return requests; }
    public double getTotal() { return total; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getNights() { return ChronoUnit.DAYS.between(checkIn, checkOut); }

    public boolean isCancelled() { return "Cancelled".equals(status); }

    public boolean overlaps(LocalDate in, LocalDate out) {
        return in.isBefore(checkOut) && out.isAfter(checkIn);
    }

    public boolean coversDate(LocalDate d) {
        return !d.isBefore(checkIn) && !d.isAfter(checkOut);
    }
}
