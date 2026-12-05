package com.ignis.API.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.ignis.API.dto.request.LicenceForEmergencyRequest;
import com.ignis.API.dto.response.DrivingLicenceResponse;
import com.ignis.API.dto.response.LicenceForEmergencyResponse;
import com.ignis.API.dto.response.TypeOfDrivingLicenceResponse;
import com.ignis.API.entity.DrivingLicence;
import com.ignis.API.entity.FireStation;
import com.ignis.API.entity.Firefighter;
import com.ignis.API.entity.LicenceForEmergency;
import com.ignis.API.entity.TypeOfDrivingLicence;
import com.ignis.API.entity.User;
import com.ignis.API.exception.ResourceNotFoundException;
import com.ignis.API.repository.DrivingLicenceRepository;
import com.ignis.API.repository.FirefighterRepository;
import com.ignis.API.repository.LicenceForEmergencyRepository;
import com.ignis.API.repository.TypeOfDrivingLicenceRepository;
import com.ignis.API.repository.UserRepository;

import org.springframework.transaction.annotation.Transactional;

@Service
public class LicenceService {

    private final UserRepository userRepository;
    private final TypeOfDrivingLicenceRepository typeOfDrivingLicenceRepository;
    private final FirefighterRepository firefighterRepository;
    private final DrivingLicenceRepository drivingLicenceRepository;
    private final LicenceForEmergencyRepository licenceForEmergencyRepository;

    private static final String LICENCE_NOT_FOUND = "Nie znaleziono uprawnienia";

    public LicenceService(FirefighterRepository firefighterRepository, DrivingLicenceRepository drivingLicenceRepository, LicenceForEmergencyRepository licenceForEmergencyRepository, TypeOfDrivingLicenceRepository typeOfDrivingLicenceRepository, UserRepository userRepository) {
        this.firefighterRepository = firefighterRepository;
        this.drivingLicenceRepository = drivingLicenceRepository;
        this.licenceForEmergencyRepository = licenceForEmergencyRepository;
        this.typeOfDrivingLicenceRepository = typeOfDrivingLicenceRepository;
        this.userRepository = userRepository;
    }

    private Firefighter findFirefighterInStation(Long firefighterId, FireStation fireStation, boolean isSuperAdmin)
    {

        

        Firefighter firefighter = firefighterRepository.findById(firefighterId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono strażaka"));

        if (!isSuperAdmin && !firefighter.getFireStation().getId().equals(fireStation.getId())) {
            throw new ResourceNotFoundException("Nie znaleziono strażaka");
        }

        return firefighter;

    }

    public List<DrivingLicenceResponse> getDrivingLicences(Long firefighterId, FireStation fireStation, boolean isSuperAdmin) {
        
        Firefighter firefighter = findFirefighterInStation(firefighterId, fireStation, isSuperAdmin);


        return drivingLicenceRepository.findAllByUserId(firefighter.getUser().getId()).stream().map(drivingLicence -> new DrivingLicenceResponse(
                drivingLicence.getId(),
                drivingLicence.getTypeOfDrivingLicence().getName(),
                drivingLicence.getTypeOfDrivingLicence().getId(),
                drivingLicence.getObtain(),
                drivingLicence.getRenewal()
        )).toList();
    }

    public List<LicenceForEmergencyResponse> getLicencesForEmergency(Long firefighterId, FireStation fireStation, boolean isSuperAdmin)
    {
        Firefighter firefighter = findFirefighterInStation(firefighterId, fireStation, isSuperAdmin);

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

    @Transactional
    public void updateDrivingLicences(Long firefighterId, List<Long> typeIds, FireStation fireStation, String login, boolean isSuperAdmin)
    {
         List<Long> uniqueTypeIds = typeIds.stream().distinct().toList();
        Firefighter firefighter = findFirefighterInStation(firefighterId, fireStation, isSuperAdmin);
        User user = firefighter.getUser();     // czyje prawa jazdy

        User admin = userRepository.findByLogin(login)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono użytkownika")); 

        List<DrivingLicence> currentLicences = drivingLicenceRepository.findAllByUserId(user.getId());

        List<DrivingLicence> toDelete = currentLicences.stream().filter(licence -> !uniqueTypeIds.contains(licence.getTypeOfDrivingLicence().getId())).toList();

       
        drivingLicenceRepository.deleteAll(toDelete);

        List<Long> currentTypeIds = currentLicences.stream().map(licence -> licence.getTypeOfDrivingLicence().getId()).toList();

        for(Long typeId : uniqueTypeIds)
        {
            if(!currentTypeIds.contains(typeId)){
                TypeOfDrivingLicence type = typeOfDrivingLicenceRepository.findById(typeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono kategorii"));

                drivingLicenceRepository.save(new DrivingLicence(user, type, null, null, admin));
            }
        }



    }

    @Transactional
    public void addLicenceForEmergency(Long firefighterId, LicenceForEmergencyRequest request, FireStation fireStation, String login, boolean isSuperAdmin)
    {
        Firefighter firefighter = findFirefighterInStation(firefighterId, fireStation, isSuperAdmin);

        User user = firefighter.getUser();

         User admin = userRepository.findByLogin(login)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono użytkownika"));

        if (!request.renewal().isAfter(request.obtain()))
        {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Data zakończenia musi być późniejsza niż data otrzymania");
        }


        licenceForEmergencyRepository.save(new LicenceForEmergency(user, request.licenceNumber(), request.obtain(), request.renewal(), admin));
    }

    @Transactional
    public void deleteLicenceForEmergency(Long firefighterId, Long licenceId, FireStation fireStation, boolean isSuperAdmin){
        Firefighter firefighter = findFirefighterInStation(firefighterId, fireStation, isSuperAdmin);

        User user = firefighter.getUser();

        LicenceForEmergency licence = licenceForEmergencyRepository.findById(licenceId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, LICENCE_NOT_FOUND));

        if(!user.getId().equals(licence.getUser().getId()))
        {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, LICENCE_NOT_FOUND);
        }

        licenceForEmergencyRepository.delete(licence);
    }
}
