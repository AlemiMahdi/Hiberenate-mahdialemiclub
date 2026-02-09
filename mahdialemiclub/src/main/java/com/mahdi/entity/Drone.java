package com.mahdi.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "drones")
public class Drone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "drones_names", nullable = false, unique = true)
    private String name;

    @Column(name = "max_flight_time", nullable = false)
    private int maxFlightTime;

    @Column(name = "max_range", nullable = false)
    private int maxRange;

    @Column(name = "base_price_per_day", nullable = false)
    private double basePricePerDay;

    @Column(name = "is_available", nullable = false)
    private boolean isAvailable;

    protected Drone() {
    }

    public Drone(String name, int maxFlightTime, int maxRange, double basePricePerDay) {

        this.name = name;
        this.maxFlightTime = maxFlightTime;
        this.maxRange = maxRange;
        this.basePricePerDay = basePricePerDay;
        this.isAvailable = true;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getBasePricePerDay() {
        return basePricePerDay;
    }

    public void setBasePricePerDay(double basePricePerDay) {
        this.basePricePerDay = basePricePerDay;
    }

    public int getMaxFlightTime() {
        return maxFlightTime;
    }

    public void setMaxFlightTime(int maxFlightTime) {
        this.maxFlightTime = maxFlightTime;
    }

    public int getMaxRange() {
        return maxRange;
    }

    public void setMaxRange(int maxRange) {
        this.maxRange = maxRange;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    public String getItemDetails() {
        return String.format(
                "%s (%.2f kr/dag) - %s | Flight Time: %d min, Range: %d m",
                name,
                basePricePerDay,
                isAvailable ? "Tillgänglig" : "Uthyrd",
                maxFlightTime,
                maxRange);
    }

}
