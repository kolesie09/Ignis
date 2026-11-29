package com.ignis.API.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.ignis.API.dto.response.DrivingLicenceResponse;
import com.ignis.API.entity.DrivingLicence;
import com.ignis.API.entity.FireStation;
import com.ignis.API.entity.Firefighter;
import com.ignis.API.exception.ResourceNotFoundException;
import com.ignis.API.repository.DrivingLicenceRepository;
import com.ignis.API.repository.FirefighterRepository;

@Service
public class LicenceService {

    private final FirefighterRepository firefighterRepository;
    private final DrivingLicenceRepository drivingLicenceRepository;

    public LicenceService(FirefighterRepository firefighterRepository, DrivingLicenceRepository drivingLicenceRepository) {
        this.firefighterRepository = firefighterRepository;
        this.drivingLicenceRepository = drivingLicenceRepository;
    }

    public List<DrivingLicenceResponse> getDrivingLicences(Long firefighterId, FireStation fireStation) {
        Firefighter firefighter = firefighterRepository.findById(firefighterId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono strażaka"));

        if (!firefighter.getFireStation().getId().equals(fireStation.getId())) {
            throw new ResourceNotFoundException("Nie znaleziono strażaka");
        }

        return drivingLicenceRepository.findAllByUserId(firefighter.getUser().getId()).stream().map(drivingLicence -> new DrivingLicenceResponse(
                drivingLicence.getId(),
                drivingLicence.getTypeOfDrivingLicence().getName(),
                drivingLicence.getObtain(),
                drivingLicence.getRenewal()
        )).toList();
    }
}
