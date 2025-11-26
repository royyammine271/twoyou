package com.example.twoyou;

public class Provider {
    public int id;           // <-- add this
    public String name;
    public double rating;
    public int pricePerHour;

    public Provider(int id, String name, double rating, int pricePerHour) {
        this.id = id;
        this.name = name;
        this.rating = rating;
        this.pricePerHour = pricePerHour;
    }
}