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
@Table(name = "licences_for_emergency")
public class LicenceForEmergency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "licence_number", length = 20, nullable = false)
    private String licenceNumber;

    @Column(name = "obtain", nullable = false)
    private LocalDate obtain;

    @Column(name = "renewal", nullable = false)
    private LocalDate renewal;

    @ManyToOne
    @JoinColumn(name = "created_by_id", nullable = false)
    private User createdBy;

    protected LicenceForEmergency() {

    }

    public LicenceForEmergency(
            User user,
            String licenceNumber,
            LocalDate obtain,
            LocalDate renewal,
            User createdBy
    ) {
        this.user = user;
        this.licenceNumber = licenceNumber;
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

    public String getLicenceNumber() {
        return licenceNumber;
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
