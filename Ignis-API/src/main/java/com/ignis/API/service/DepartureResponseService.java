package com.ignis.API.service;

import com.ignis.API.repository.FireStationRepository;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ignis.API.dto.response.TokenResponse;
import com.ignis.API.entity.FireStation;
import com.ignis.API.entity.Firefighter;
import com.ignis.API.exception.ResourceNotFoundException;
import com.ignis.API.repository.FirefighterRepository;

@Service
public class DepartureResponseService {

    
    private final FirefighterRepository firefighterRepository;
    private final FireStationRepository fireStationRepository;

    public DepartureResponseService(FirefighterRepository firefighterRepository, FireStationRepository fireStationRepository){
        this.firefighterRepository = firefighterRepository;
        this.fireStationRepository = fireStationRepository;
    }

    public TokenResponse getMyResponseToken(String login){
        Firefighter firefighter = findFirefighter(login);
        return new TokenResponse(firefighter.getResponseToken());
    }

    public TokenResponse getBoardToken(Long fireStationId){
        return new TokenResponse(findFireStation(fireStationId).getBoardToken());
    }

    @Transactional
    public TokenResponse regenerateMyResponseToken(String login){
        Firefighter firefighter = findFirefighter(login);
        firefighter.changeResponseToken(UUID.randomUUID().toString());
        return new TokenResponse(firefighter.getResponseToken());
    }

    private Firefighter findFirefighter(String login){
        return firefighterRepository.findByUserLogin(login)
        .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono strażaka."));
    }
    
    @Transactional
    public TokenResponse regenerateBoardToken(Long fireStationId){
        FireStation fireStation = findFireStation(fireStationId);
        fireStation.changeBoardToken(UUID.randomUUID().toString());
        return new TokenResponse(fireStation.getBoardToken());
    }

    private FireStation findFireStation(Long fireStationId){
        return fireStationRepository.findById(fireStationId)
        .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono jednostki."));
    }

    

}
