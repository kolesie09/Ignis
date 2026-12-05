package com.ignis.API.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ignis.API.entity.TypeVehicle;


public interface TypeVehicleRepository extends JpaRepository<TypeVehicle, Long>{
    
    boolean existsByName(String name);
}
