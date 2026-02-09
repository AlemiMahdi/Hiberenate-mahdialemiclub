package com.mahdi.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "gopros")
public class GoPro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "gopro_names", unique = true)
    private String name;

    @Column(name = "resolution", nullable = false)
    private String resolution;

    @Column(name = "is_waterproof", nullable = false)
    private boolean isWaterproof;

    @Column(name = "battery_life", nullable = false)
    private int batteryLife;

    @Column(name = "base_price_per_day", nullable = false)
    private double basePricePerDay;

    @Column(name = "is_available", nullable = false)
    private boolean isAvailable;

    protected GoPro() {
    }

    public GoPro(String name, String resolution, boolean isWaterproof,
            int batterLife, double basePricePerDay) {
        this.name = name;
        this.resolution = resolution;
        this.isWaterproof = isWaterproof;
        this.batteryLife = batterLife;
        this.basePricePerDay = basePricePerDay;
        this.isAvailable = true;

    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getResolution() {
        return resolution;
    }

    public void setResolution(String resolution) {
        this.resolution = resolution;
    }

    public boolean isWaterproof() {
        return isWaterproof;
    }

    public void setWaterproof(boolean waterproof) {
        isWaterproof = waterproof;
    }

    public int getBatteryLife() {
        return batteryLife;
    }

    public void setBatteryLife(int batteryLife) {
        this.batteryLife = batteryLife;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    public String getItemDetails() {
        return String.format(
                "%s (%.2f kr/dag) - %s | Resolution: %s, Waterproof: %s, Battery: %d min",
                name,
                basePricePerDay,
                isAvailable ? "Tillgänglig" : "Uthyrd",
                resolution,
                isWaterproof ? "Yes" : "No",
                batteryLife);
    }
}
