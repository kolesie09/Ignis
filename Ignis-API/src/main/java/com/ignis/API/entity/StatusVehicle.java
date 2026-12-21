package com.ignis.API.entity;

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
@Table(name = "status_vehicle")
public class StatusVehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "can_depart", nullable = false)
    private boolean canDepart;

    @ManyToOne
    @JoinColumn(name = "created_by_id", nullable = false)
    private User createdBy;


    protected StatusVehicle(){}

    public StatusVehicle(String name, User createdBy)
    {
        this.name = name;
        this.createdBy = createdBy;
    }
    
}
