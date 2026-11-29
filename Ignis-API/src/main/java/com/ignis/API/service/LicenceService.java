package com.ignis.API.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.ignis.API.dto.response.DrivingLicenceResponse;
import com.ignis.API.dto.response.LicenceForEmergencyResponse;
import com.ignis.API.dto.response.TypeOfDrivingLicenceResponse;
import com.ignis.API.entity.DrivingLicence;
import com.ignis.API.entity.FireStation;
import com.ignis.API.entity.Firefighter;
import com.ignis.API.entity.LicenceForEmergency;
import com.ignis.API.exception.ResourceNotFoundException;
import com.ignis.API.repository.DrivingLicenceRepository;
import com.ignis.API.repository.FirefighterRepository;
import com.ignis.API.repository.LicenceForEmergencyRepository;
import com.ignis.API.repository.TypeOfDrivingLicenceRepository;

@Service
public class LicenceService {

    private final TypeOfDrivingLicenceRepository typeOfDrivingLicenceRepository;
    private final FirefighterRepository firefighterRepository;
    private final DrivingLicenceRepository drivingLicenceRepository;
    private final LicenceForEmergencyRepository licenceForEmergencyRepository;

    public LicenceService(FirefighterRepository firefighterRepository, DrivingLicenceRepository drivingLicenceRepository, LicenceForEmergencyRepository licenceForEmergencyRepository, TypeOfDrivingLicenceRepository typeOfDrivingLicenceRepository) {
        this.firefighterRepository = firefighterRepository;
        this.drivingLicenceRepository = drivingLicenceRepository;
        this.licenceForEmergencyRepository = licenceForEmergencyRepository;
        this.typeOfDrivingLicenceRepository = typeOfDrivingLicenceRepository;
    }

    private Firefighter findFirefighterInStation(Long firefighterId, FireStation fireStation)
    {

        Firefighter firefighter = firefighterRepository.findById(firefighterId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono strażaka"));

        if (!firefighter.getFireStation().getId().equals(fireStation.getId())) {
            throw new ResourceNotFoundException("Nie znaleziono strażaka");
        }

        return firefighter;

    }

    public List<DrivingLicenceResponse> getDrivingLicences(Long firefighterId, FireStation fireStation) {
        
        Firefighter firefighter = findFirefighterInStation(firefighterId, fireStation);

        return drivingLicenceRepository.findAllByUserId(firefighter.getUser().getId()).stream().map(drivingLicence -> new DrivingLicenceResponse(
                drivingLicence.getId(),
                drivingLicence.getTypeOfDrivingLicence().getName(),
                drivingLicence.getTypeOfDrivingLicence().getId(),
                drivingLicence.getObtain(),
                drivingLicence.getRenewal()
        )).toList();
    }

    public List<LicenceForEmergencyResponse> getLicencesForEmergency(Long firefighterId, FireStation fireStation)
    {
        Firefighter firefighter = findFirefighterInStation(firefighterId, fireStation);

        return licenceForEmergencyRepository.findAllByUserId(firefighter.getUser().getId()).stream().map(licenceForEmergency -> new LicenceForEmergencyResponse(
            licenceForEmergency.getId(),
            licenceForEmergency.getLicenceNumber(),
            licenceForEmergency.getObtain(),
            licenceForEmergency.getRenewal())).toList();
    }

    public List<TypeOfDrivingLicenceResponse> getTypeOfDrivingLicence()
    {
        return typeOfDrivingLicenceRepository.findAll().stream().map(typeLicence -> new TypeOfDrivingLicenceResponse(typeLicence.getId(), typeLicence.getName())).toList();
    }
}
