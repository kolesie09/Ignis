package com.ignis.API.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ignis.API.entity.FireStation;
import com.ignis.API.entity.Incident;
import com.ignis.API.entity.IncidentType;

public interface IncidentRepository extends JpaRepository<Incident, Long> {

    List<Incident> findByIncidentTypeAndFireStation(IncidentType incidentType, FireStation fireStation);

    boolean existsByNameAndIncidentTypeAndFireStation(String name, IncidentType incidentType, FireStation fireStation);

}
