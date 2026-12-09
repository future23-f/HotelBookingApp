package com.example.hotelreservation.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Room {
    private final String number;
    private String type;
    private double pricePerNight;
    private int capacity;
    private boolean occupied;
    private final List<String> facilities = new ArrayList<>();

    public Room(String number, String type, double pricePerNight, int capacity,
                boolean occupied, String... facilities) {
        this.number = number;
        this.type = type;
        this.pricePerNight = pricePerNight;
        this.capacity = capacity;
        this.occupied = occupied;
        this.facilities.addAll(Arrays.asList(facilities));
    }

    public String getNumber() { return number; }
    public String getType() { return type; }
    public double getPricePerNight() { return pricePerNight; }
    public int getCapacity() { return capacity; }
    public boolean isOccupied() { return occupied; }
    public List<String> getFacilities() { return facilities; }

    public void setType(String type) { this.type = type; }
    public void setPricePerNight(double pricePerNight) { this.pricePerNight = pricePerNight; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public void setOccupied(boolean occupied) { this.occupied = occupied; }

    public void setFacilities(List<String> list) {
        facilities.clear();
        facilities.addAll(list);
    }
}
