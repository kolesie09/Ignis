package com.ignis.API.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ignis.API.entity.StatusVehicle;

public interface StatusVehicleRepository extends JpaRepository<StatusVehicle, Long>{

    boolean existsByName(String name);
    
}
