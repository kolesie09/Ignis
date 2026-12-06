package com.ignis.API.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.ignis.API.dto.response.DictionaryResponse;
import com.ignis.API.dto.response.VehicleResponse;
import com.ignis.API.entity.StatusVehicle;
import com.ignis.API.entity.TypeVehicle;
import com.ignis.API.entity.User;
import com.ignis.API.repository.GarageRepository;
import com.ignis.API.repository.StatusVehicleRepository;
import com.ignis.API.repository.TypeVehicleRepository;
import com.ignis.API.repository.UserRepository;

import org.springframework.transaction.annotation.Transactional;

@Service
public class VehicleService {

    private final UserRepository userRepository;
    private final TypeVehicleRepository typeVehicleRepository;
    private final StatusVehicleRepository statusVehicleRepository;
    private final GarageRepository garageRepository;
    
   

    public VehicleService(GarageRepository garageRepository,  StatusVehicleRepository statusVehicleRepository, TypeVehicleRepository typeVehicleRepository, UserRepository userRepository) {
        this.garageRepository = garageRepository;
        
        this.statusVehicleRepository = statusVehicleRepository;
        this.typeVehicleRepository = typeVehicleRepository;
        this.userRepository = userRepository;
    }

    public List<VehicleResponse> getVehicles(Long fireStationId) {
        return garageRepository.findByFireStationId(fireStationId).stream()
                .map(vehicle -> new VehicleResponse(
                        vehicle.getId(),
                        vehicle.getCarOperationalNumber(),
                        vehicle.getPlaces(),
                        vehicle.getCarMarkings(),
                        vehicle.getStatusVehicle().getName(),
                        vehicle.getTypeOfDrivingLicence().getName()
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

    @Transactional
    public void addVehicleStatus(String name, String login)
    {
        name = name.trim();
        if(statusVehicleRepository.existsByName(name))
        {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Taki status już istnieje");
        }

        User admin = userRepository.findByLogin(login).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono użytkownika"));
        
        statusVehicleRepository.save(new StatusVehicle(name, admin));

    }

    @Transactional
    public void addTypeVehicle(String name)
    {
        name = name.trim();
        if(typeVehicleRepository.existsByName(name))
        {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Taki typ już istnieje");
        }


        typeVehicleRepository.save(new TypeVehicle(name));
    }

}
