package com.example.hotelreservation.data;

import com.example.hotelreservation.model.Reservation;
import com.example.hotelreservation.model.Room;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class HotelData {

    public static final Map<String, Double> SERVICES = new LinkedHashMap<>();
    static {
        SERVICES.put("None", 0.0);
        SERVICES.put("Breakfast", 15.0);
        SERVICES.put("Room service", 10.0);
        SERVICES.put("Airport transfer", 25.0);
    }

    private static final HotelData INSTANCE = new HotelData();

    public static HotelData get() { return INSTANCE; }

    private final List<Room> rooms = new ArrayList<>();
    private final List<Reservation> reservations = new ArrayList<>();
    private int nextId = 1007;

    private HotelData() {
        rooms.add(new Room("101", "Single", 60, 1, false, "Wi-Fi", "AC"));
        rooms.add(new Room("102", "Double", 80, 2, false, "Wi-Fi", "AC", "Room service"));
        rooms.add(new Room("103", "Double", 80, 2, true, "Wi-Fi", "AC"));
        rooms.add(new Room("104", "Twin", 85, 2, false, "Wi-Fi", "AC", "Parking"));
        rooms.add(new Room("105", "Family", 120, 4, false, "Wi-Fi", "AC", "Breakfast"));
        rooms.add(new Room("201", "Single", 65, 1, true, "Wi-Fi", "AC"));
        rooms.add(new Room("202", "Double", 90, 2, false, "Wi-Fi", "AC", "Sea view"));
        rooms.add(new Room("203", "Suite", 150, 3, false, "Wi-Fi", "AC", "Room service", "Sea view"));
        rooms.add(new Room("204", "Deluxe", 130, 2, true, "Wi-Fi", "AC"));
        rooms.add(new Room("205", "Suite", 180, 4, false, "Wi-Fi", "AC", "Sea view"));

        seed("R-1001", "Nikos", "Papadopoulos", "+30 690 000 0000", "n.papadopoulos@example.com",
                "102", 12, 12, 12, 15, 2, "Breakfast", "Confirmed");
        seed("R-1002", "Eleni", "Markou", "+30 691 111 1111", "e.markou@example.com",
                "205", 12, 14, 12, 18, 2, "None", "Confirmed");
        seed("R-1003", "Giorgos", "Nikolaou", "+30 692 222 2222", "g.nikolaou@example.com",
                "104", 12, 18, 12, 20, 2, "None", "Confirmed");
        seed("R-1004", "Maria", "Georgiou", "+30 693 333 3333", "m.georgiou@example.com",
                "201", 12, 22, 12, 27, 1, "None", "Confirmed");
        seed("R-1005", "Kostas", "Dimitriou", "+30 694 444 4444", "k.dimitriou@example.com",
                "203", 12, 26, 12, 30, 2, "Room service", "Pending");
        seed("R-1006", "Sofia", "Vlachou", "+30 695 555 5555", "s.vlachou@example.com",
                "101", 12, 28, 12, 31, 1, "None", "Cancelled");

        LocalDate today = LocalDate.now();
        seedStay("R-1007", "Andreas", "Ioannou", "+30 696 666 6666", "a.ioannou@example.com",
                "103", today.minusDays(2), today.plusDays(3), 2, "Breakfast");
        seedStay("R-1008", "Katerina", "Petrou", "+30 697 777 7777", "k.petrou@example.com",
                "201", today.minusDays(1), today.plusDays(2), 1, "None");
        seedStay("R-1009", "Yannis", "Alexiou", "+30 698 888 8888", "y.alexiou@example.com",
                "204", today, today.plusDays(4), 2, "Room service");
        nextId = 1010;
    }

    private void seedStay(String id, String first, String last, String phone, String email,
                          String roomNo, LocalDate in, LocalDate out, int guests, String service) {
        Room room = findRoom(roomNo);
        if (room == null || findConflict(room, in, out) != null) return;
        reservations.add(new Reservation(id, first, last, phone, email, room, in, out, guests,
                service, "", price(room, in, out, service), "Confirmed"));
    }

    public List<Reservation> bookedStays(Room room, LocalDate day) {
        List<Reservation> list = new ArrayList<>();
        for (Reservation r : reservations) {
            if (r.getRoom() == room && !r.isCancelled() && !r.getCheckOut().isBefore(day)) list.add(r);
        }
        list.sort((a, b) -> a.getCheckIn().compareTo(b.getCheckIn()));
        return list;
    }

    private void seed(String id, String first, String last, String phone, String email,
                      String roomNo, int m1, int d1, int m2, int d2,
                      int guests, String service, String status) {
        Room room = findRoom(roomNo);
        LocalDate in = LocalDate.of(2026, m1, d1);
        LocalDate out = LocalDate.of(2026, m2, d2);
        reservations.add(new Reservation(id, first, last, phone, email, room, in, out, guests,
                service, "", price(room, in, out, service), status));
    }

    public static double price(Room room, LocalDate in, LocalDate out, String service) {
        long nights = ChronoUnit.DAYS.between(in, out);
        return nights * room.getPricePerNight() + SERVICES.getOrDefault(service, 0.0);
    }

    public List<Room> getRooms() { return rooms; }
    public List<Reservation> getReservations() { return reservations; }

    public void addRoom(Room room) {
        rooms.add(room);
        rooms.sort((a, b) -> a.getNumber().compareTo(b.getNumber()));
    }

    public void removeRoom(Room room) { rooms.remove(room); }

    public boolean hasActiveReservations(Room room) {
        for (Reservation r : reservations) {
            if (r.getRoom() == room && !r.isCancelled() && !r.getCheckOut().isBefore(LocalDate.now())) return true;
        }
        return false;
    }

    public Room findRoom(String number) {
        for (Room r : rooms) {
            if (r.getNumber().equals(number)) return r;
        }
        return null;
    }

    public boolean isAvailable(Room room, LocalDate in, LocalDate out) {
        for (Reservation r : reservations) {
            if (r.getRoom() == room && !r.isCancelled() && r.overlaps(in, out)) return false;
        }
        return true;
    }

    public Reservation findConflict(Room room, LocalDate in, LocalDate out) {
        for (Reservation r : reservations) {
            if (r.getRoom() == room && !r.isCancelled() && r.overlaps(in, out)) return r;
        }
        return null;
    }

    public Reservation currentStay(Room room, LocalDate day) {
        Reservation leaving = null;
        for (Reservation r : reservations) {
            if (r.getRoom() != room || r.isCancelled()) continue;
            if (r.overlaps(day, day.plusDays(1))) return r;
            if (r.getCheckOut().equals(day)) leaving = r;
        }
        return leaving;
    }

    public LocalDate freeFrom(Room room) {
        LocalDate start = LocalDate.now();
        if (room.isOccupied()) start = start.plusDays(1);
        return nextFreeDate(room, start);
    }

    public boolean isBookedNight(Room room, LocalDate day) {
        return findConflict(room, day, day.plusDays(1)) != null;
    }

    public LocalDate nextFreeDate(Room room, LocalDate from) {
        LocalDate d = from;
        boolean moved = true;
        while (moved) {
            moved = false;
            for (Reservation r : reservations) {
                if (r.getRoom() == room && !r.isCancelled() && r.overlaps(d, d.plusDays(1))) {
                    d = r.getCheckOut();
                    moved = true;
                }
            }
        }
        return d;
    }

    public Reservation addReservation(String first, String last, String phone, String email,
                                      Room room, LocalDate in, LocalDate out, int guests,
                                      String service, String requests, String status) {
        String id = "R-" + nextId++;
        Reservation r = new Reservation(id, first, last, phone, email, room, in, out, guests,
                service, requests, price(room, in, out, service), status);
        reservations.add(r);
        return r;
    }
}
