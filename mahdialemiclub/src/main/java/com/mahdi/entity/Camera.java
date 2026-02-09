package com.mahdi.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "cameras")
public class Camera {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "camera_names", nullable = false, unique = true)
    private String name;

    @Column(name = "sensor_type", nullable = false)
    private String sensorType;

    @Column(name = "lens_type", nullable = false)
    private String lensType;

    @Column(name = "base_price_per_day", nullable = false)
    private double basePricePerDay;

    @Column(name = "is_available")
    private boolean isAvailable;

    protected Camera() {
    }

    public Camera(String name, String sensorType, String lensType, double basePricePerDay) {

        this.name = name;
        this.sensorType = sensorType;
        this.lensType = lensType;
        this.basePricePerDay = basePricePerDay;
        this.isAvailable = true;

    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getBasePricePerDay() {
        return basePricePerDay;
    }

    public String getSensorType() {
        return sensorType;
    }

    public String getLensType() {
        return lensType;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    public String getItemDetails() {
        return String.format(
                "%s (%.2f kr/dag) - %s | Sensor: %s, Lens: %s",
                name,
                basePricePerDay,
                isAvailable ? "Tillgänglig" : "Uthyrd",
                sensorType,
                lensType);
    }
}
