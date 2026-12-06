package com.ignis.API.entity;

import java.lang.reflect.Type;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;

@Getter 
@Entity
@Table(name = "garage")
public class Garage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "car_operational_number", nullable = false)
    private String carOperationalNumber;

    @Column(name = "places", nullable = false)
    private Integer places;

    @ManyToOne
    @JoinColumn(name = "fire_station_id", nullable = false)
    private FireStation fireStation;

    @Column(name = "car_brand")
    private String carBrand;

    @Column(name = "car_model")
    private String carModel;

    @Column(name = "date_car_production")
    private LocalDate dateCarProduction;

    @Column(name = "date_car_purchase")
    private LocalDate dateCarPurchase;

    @Column(name = "car_markings")
    private String carMarkings;

    @ManyToOne
    @JoinColumn(name = "status_vehicle_id", nullable = false)
    private StatusVehicle statusVehicle;

    @ManyToOne
    @JoinColumn(name = "type_of_driving_licence_id", nullable = false)
    private TypeOfDrivingLicence typeOfDrivingLicence;

    @ManyToOne
    @JoinColumn(name = "type_vehicle_id")
    private TypeVehicle typeVehicle;

    @ManyToOne
    @JoinColumn(name = "created_by_id", nullable = false)
    private User createdBy;

    public Garage(String carOperationalNumber, Integer places, FireStation fireStation, String carBrand, String carModel, LocalDate dateCarProduction,
        LocalDate dateCarPurchase, String carMarkings, StatusVehicle statusVehicle, TypeOfDrivingLicence typeOfDrivingLicence, TypeVehicle typeVehicle, User createdBy
    ){
        this.carOperationalNumber = carOperationalNumber;
        this.places = places;
        this.fireStation = fireStation;
        this.carBrand = carBrand;
        this.carModel = carModel;
        this.dateCarProduction = dateCarProduction;
        this.dateCarPurchase = dateCarPurchase;
        this.carMarkings = carMarkings;
        this.statusVehicle = statusVehicle;
        this.typeOfDrivingLicence = typeOfDrivingLicence;
        this.typeVehicle = typeVehicle;
        this.createdBy = createdBy;
    }

    public void update(String carOperationalNumber, Integer places,  String carBrand, String carModel, LocalDate dateCarProduction,
        LocalDate dateCarPurchase, String carMarkings, StatusVehicle statusVehicle, TypeOfDrivingLicence typeOfDrivingLicence, TypeVehicle typeVehicle
    ){
        this.carOperationalNumber = carOperationalNumber;
        this.places = places;

        this.carBrand = carBrand;
        this.carModel = carModel;
        this.dateCarProduction = dateCarProduction;
        this.dateCarPurchase = dateCarPurchase;
        this.carMarkings = carMarkings;
        this.statusVehicle = statusVehicle;
        this.typeOfDrivingLicence = typeOfDrivingLicence;
        this.typeVehicle = typeVehicle;

    }

    protected Garage(){}
}
