package com.ignis.API.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.ignis.API.dto.response.VehicleResponse;
import com.ignis.API.repository.FirefighterRepository;
import com.ignis.API.repository.GarageRepository;

@Service
public class VehicleService {

    private final GarageRepository garageRepository;
    private final FirefighterRepository firefighterRepository;

    public VehicleService(GarageRepository garageRepository, FirefighterRepository firefighterRepository) {
        this.garageRepository = garageRepository;
        this.firefighterRepository = firefighterRepository;
    }

    public List<VehicleResponse> getVehicles(Long fireStationId) {
        return garageRepository.findByFireStationId(fireStationId).stream()
                .map(vehicle -> new VehicleResponse(
                        vehicle.getId(),
                        vehicle.getCarOperationalNumber(),
                        vehicle.getPlaces()
                )).toList();
    }

}
