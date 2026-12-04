package com.ignis.API.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.ignis.API.dto.response.DictionaryResponse;
import com.ignis.API.dto.response.VehicleResponse;
import com.ignis.API.repository.GarageRepository;
import com.ignis.API.repository.StatusVehicleRepository;
import com.ignis.API.repository.TypeVehicleRepository;

@Service
public class VehicleService {

    private final TypeVehicleRepository typeVehicleRepository;
    private final StatusVehicleRepository statusVehicleRepository;
    private final GarageRepository garageRepository;
   

    public VehicleService(GarageRepository garageRepository,  StatusVehicleRepository statusVehicleRepository, TypeVehicleRepository typeVehicleRepository) {
        this.garageRepository = garageRepository;
        
        this.statusVehicleRepository = statusVehicleRepository;
        this.typeVehicleRepository = typeVehicleRepository;
    }

    public List<VehicleResponse> getVehicles(Long fireStationId) {
        return garageRepository.findByFireStationId(fireStationId).stream()
                .map(vehicle -> new VehicleResponse(
                        vehicle.getId(),
                        vehicle.getCarOperationalNumber(),
                        vehicle.getPlaces()
                )).toList();
    }


    public List<DictionaryResponse> getVehicleStatuses(){
        return statusVehicleRepository.findAll().stream().map(statusVehicle -> new DictionaryResponse(
            statusVehicle.getId(),
            statusVehicle.getName()
        )).toList();
    }

    public List<DictionaryResponse> getVehicleTypes(){
        return typeVehicleRepository.findAll().stream().map(typeVehicle -> new DictionaryResponse(
            typeVehicle.getId(),
            typeVehicle.getName()
        )).toList();
    }

}
