package com.ignis.API.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;

@Getter
@Entity
@Table(name = "incident")
public class Incident {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "incident_type_id", nullable = false)
    private IncidentType incidentType;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "created_by_id", nullable = false)
    private Firefighter createdBy;

    @Column(name = "date_log")
    private LocalDateTime dateLog;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fire_station_id", nullable = false)
    private FireStation fireStation;

    public Incident(String name, IncidentType incidentType, Firefighter createdBy, FireStation fireStation) {
        this.name = name;
        this.incidentType = incidentType;
        this.createdBy = createdBy;
        this.fireStation = fireStation;
    }

    protected Incident() {
    }


}
