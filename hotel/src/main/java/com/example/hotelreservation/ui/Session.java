package com.example.hotelreservation.ui;

public final class Session {
    private static boolean admin;

    private Session() {}

    public static boolean isAdmin() { return admin; }
    public static void setAdmin(boolean value) { admin = value; }
}
