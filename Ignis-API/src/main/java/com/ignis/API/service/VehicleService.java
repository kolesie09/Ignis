package com.ignis.API.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.ignis.API.dto.request.VehicleRequest;
import com.ignis.API.dto.response.DictionaryResponse;
import com.ignis.API.dto.response.VehicleDetailsResponse;
import com.ignis.API.dto.response.VehicleResponse;
import com.ignis.API.entity.FireStation;
import com.ignis.API.entity.Garage;
import com.ignis.API.entity.StatusVehicle;
import com.ignis.API.entity.TypeOfDrivingLicence;
import com.ignis.API.entity.TypeVehicle;
import com.ignis.API.entity.User;
import com.ignis.API.repository.GarageRepository;
import com.ignis.API.repository.StatusVehicleRepository;
import com.ignis.API.repository.TypeOfDrivingLicenceRepository;
import com.ignis.API.repository.TypeVehicleRepository;
import com.ignis.API.repository.UserRepository;

import org.springframework.transaction.annotation.Transactional;

@Service
public class VehicleService {

    private final TypeOfDrivingLicenceRepository typeOfDrivingLicenceRepository;
    private final UserRepository userRepository;
    private final TypeVehicleRepository typeVehicleRepository;
    private final StatusVehicleRepository statusVehicleRepository;
    private final GarageRepository garageRepository;
    
   

    public VehicleService(GarageRepository garageRepository,  StatusVehicleRepository statusVehicleRepository, TypeVehicleRepository typeVehicleRepository, UserRepository userRepository, TypeOfDrivingLicenceRepository typeOfDrivingLicenceRepository) {
        this.garageRepository = garageRepository;
        
        this.statusVehicleRepository = statusVehicleRepository;
        this.typeVehicleRepository = typeVehicleRepository;
        this.userRepository = userRepository;
        this.typeOfDrivingLicenceRepository = typeOfDrivingLicenceRepository;
    }

    public List<VehicleResponse> getVehicles(Long fireStationId) {
        return garageRepository.findByFireStationId(fireStationId).stream()
                .map(vehicle -> new VehicleResponse(
                        vehicle.getId(),
                        vehicle.getCarOperationalNumber(),
                        vehicle.getPlaces(),
                        vehicle.getCarMarkings(),
                        vehicle.getStatusVehicle().getName(),
                        vehicle.getTypeOfDrivingLicence().getName(),
                        vehicle.getStatusVehicle().isCanDepart()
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
    
    @Transactional
    public void addVehicle(VehicleRequest request, FireStation fireStation, String login)
    {
       String carOperationalNumber = request.carOperationalNumber().trim();

        if(garageRepository.existsByFireStationIdAndCarOperationalNumber(fireStation.getId(), carOperationalNumber))
        {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Taki pojazd już istnieje");
        }

        StatusVehicle statusVehicle = statusVehicleRepository.findById(request.statusVehicleId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono statusu pojazdu"));

        TypeVehicle typeVehicle = null;
        if(request.typeVehicleId() != null)
        {
            typeVehicle = typeVehicleRepository.findById(request.typeVehicleId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono typu pojazdu"));
        }
        

        TypeOfDrivingLicence typeOfDrivingLicence = typeOfDrivingLicenceRepository.findById(request.typeOfDrivingLicenceId())
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono kategorii prawa jazdy"));


        User admin = userRepository.findByLogin(login).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono użytkownika"));

        garageRepository.save(new Garage(carOperationalNumber, request.places(), fireStation, request.carBrand(), request.carModel(), request.dateCarProduction(), request.dateCarPurchase(), request.carMarkings(), statusVehicle, typeOfDrivingLicence, typeVehicle, admin));
    }

    public VehicleDetailsResponse getVehicle(Long id, FireStation fireStation)
    {
        Garage vehicle = garageRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono takiego pojazdu"));

        if(!vehicle.getFireStation().getId().equals(fireStation.getId()))
        {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono takiego pojazdu");
        }

        return new VehicleDetailsResponse(id, vehicle.getCarOperationalNumber(), vehicle.getPlaces(), vehicle.getStatusVehicle().getId(), vehicle.getTypeOfDrivingLicence().getId(), vehicle.getCarMarkings(), vehicle.getCarBrand(), vehicle.getCarModel(), vehicle.getTypeVehicle() != null ? vehicle.getTypeVehicle().getId() : null, vehicle.getDateCarProduction(), vehicle.getDateCarPurchase());

    }

    @Transactional
    public void updateVehicle(Long id, VehicleRequest request, FireStation fireStation)
    {

        Garage vehicle = garageRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono takiego pojazdu"));

        if(!vehicle.getFireStation().getId().equals(fireStation.getId()))
        {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono takiego pojazdu");
        }
        String carOperationalNumber = request.carOperationalNumber().trim();
        if(garageRepository.existsByFireStationIdAndCarOperationalNumberAndIdNot(fireStation.getId(), carOperationalNumber, id))
        {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Taki pojazd już istnieje");
        }
        StatusVehicle statusVehicle = statusVehicleRepository.findById(request.statusVehicleId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono statusu pojazdu"));

        TypeVehicle typeVehicle = null;
        if(request.typeVehicleId() != null)
        {
            typeVehicle = typeVehicleRepository.findById(request.typeVehicleId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono typu pojazdu"));
        }
        

        TypeOfDrivingLicence typeOfDrivingLicence = typeOfDrivingLicenceRepository.findById(request.typeOfDrivingLicenceId())
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono kategorii prawa jazdy"));


        vehicle.update(carOperationalNumber, request.places(), request.carBrand(), request.carModel(), request.dateCarProduction(), request.dateCarPurchase(), request.carMarkings(),statusVehicle, typeOfDrivingLicence, typeVehicle);
    }

}
