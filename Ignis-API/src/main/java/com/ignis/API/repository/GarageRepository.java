package com.ignis.API.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ignis.API.entity.Garage;

public interface GarageRepository extends JpaRepository<Garage, Long> {

    List<Garage> findByFireStationId(Long fireStationId);

    boolean existsByFireStationIdAndCarOperationalNumber(Long fireStationId, String carOperationalNumber);
    boolean existsByFireStationIdAndCarOperationalNumberAndIdNot(Long fireStationId, String carOperationalNumber, Long id);
}
