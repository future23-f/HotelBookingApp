package com.example.hotelreservation.util;

import com.example.hotelreservation.model.Room;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.regex.Pattern;

public final class Validator {

    private static final Pattern NAME = Pattern.compile("^[\\p{L}][\\p{L} .'-]{1,39}$");
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9 ]{10,16}$");
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    public static final int MAX_NIGHTS = 30;
    public static final int MAX_REQUESTS = 200;

    private Validator() {}

    public static String name(String v, String fieldLabel) {
        if (v == null || v.trim().isEmpty()) return I18n.f("v.required", fieldLabel);
        if (!NAME.matcher(v.trim()).matches()) return I18n.f("v.name", fieldLabel);
        return null;
    }

    public static String phone(String v) {
        if (v == null || v.trim().isEmpty()) return I18n.f("v.required", I18n.t("form.phone"));
        if (!PHONE.matcher(v.trim()).matches()) return I18n.t("v.phone");
        return null;
    }

    public static String email(String v) {
        if (v == null || v.trim().isEmpty()) return I18n.f("v.required", I18n.t("form.email"));
        if (!EMAIL.matcher(v.trim()).matches()) return I18n.t("v.email");
        return null;
    }

    public static String checkIn(LocalDate d) {
        if (d == null) return I18n.t("v.in.empty");
        if (d.isBefore(LocalDate.now())) return I18n.t("v.in.past");
        return null;
    }

    public static String checkOut(LocalDate in, LocalDate out) {
        if (out == null) return I18n.t("v.out.empty");
        if (in != null && !out.isAfter(in)) return I18n.t("v.out.order");
        if (in != null && ChronoUnit.DAYS.between(in, out) > MAX_NIGHTS) return I18n.f("v.out.long", MAX_NIGHTS);
        return null;
    }

    public static String guests(Integer guests, Room room) {
        if (guests == null) return I18n.t("v.guests.empty");
        if (room != null && guests > room.getCapacity())
            return I18n.f("v.guests.cap", room.getNumber(), room.getCapacity());
        return null;
    }

    public static String requests(String v) {
        if (v != null && v.trim().length() > MAX_REQUESTS) return I18n.f("v.requests.long", MAX_REQUESTS);
        return null;
    }

    public static boolean roomNumber(String v) { return v != null && v.matches("\\d{2,4}"); }

    public static Double positivePrice(String v, boolean allowZero) {
        try {
            double d = Double.parseDouble(v.trim().replace(',', '.'));
            if (d < 0 || (!allowZero && d == 0) || Double.isNaN(d) || Double.isInfinite(d)) return null;
            return d;
        } catch (RuntimeException e) {
            return null;
        }
    }

    public static Integer capacity(String v) {
        try {
            int n = Integer.parseInt(v.trim());
            return (n >= 1 && n <= 6) ? n : null;
        } catch (RuntimeException e) {
            return null;
        }
    }
}
