package com.ignis.API.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "garage")
public class Garage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "car_operational_number")
    private String carOperationalNumber;

    @Column(name = "places")
    private Integer places;

    @ManyToOne
    @JoinColumn(name = "fire_station_id", nullable = false)
    private FireStation fireStation;

    public Long getId() {
        return id;
    }

    public String getCarOperationalNumber() {
        return carOperationalNumber;
    }

    public Integer getPlaces() {
        return places;
    }

    public FireStation getFireStation() {
        return fireStation;
    }
}
