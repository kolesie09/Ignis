package com.ignis.API.entity;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.ManyToOne;

import jakarta.persistence.Column;
import jakarta.persistence.JoinColumn;

@Entity
@Table(name = "driving_licence")
public class DrivingLicence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "type_of_driving_licence_id", nullable = false)
    private TypeOfDrivingLicence typeOfDrivingLicence;

    @Column(name = "obtain")
    private LocalDate obtain;

    @Column(name = "renewal")
    private LocalDate renewal;

    @ManyToOne
    @JoinColumn(name = "created_by_id", nullable = false)
    private User createdBy;

    protected DrivingLicence() {

    }

    public DrivingLicence(User user, TypeOfDrivingLicence typeOfDrivingLicence,
            LocalDate obtain, LocalDate renewal, User createdBy) {
        this.user = user;
        this.typeOfDrivingLicence = typeOfDrivingLicence;
        this.obtain = obtain;
        this.renewal = renewal;
        this.createdBy = createdBy;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public TypeOfDrivingLicence getTypeOfDrivingLicence() {
        return typeOfDrivingLicence;
    }

    public LocalDate getObtain() {
        return obtain;
    }

    public LocalDate getRenewal() {
        return renewal;
    }

    public User getCreatedBy() {
        return createdBy;
    }
}
