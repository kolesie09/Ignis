package com.ignis.API.service;

import com.ignis.API.repository.DepartureResponseRepository;
import com.ignis.API.repository.FireStationRepository;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ignis.API.dto.response.DepartureStatusResponse;
import com.ignis.API.dto.response.TokenResponse;
import com.ignis.API.entity.DepartureResponse;
import com.ignis.API.entity.FireStation;
import com.ignis.API.entity.Firefighter;
import com.ignis.API.exception.ResourceNotFoundException;
import com.ignis.API.repository.FirefighterRepository;

@Service
public class DepartureResponseService {

    private static final int RESPONSE_VALID_MINUTES = 15;
    
    private final FirefighterRepository firefighterRepository;
    private final FireStationRepository fireStationRepository;
    private final DepartureResponseRepository departureResponseRepository;

    public DepartureResponseService(FirefighterRepository firefighterRepository, FireStationRepository fireStationRepository, DepartureResponseRepository departureResponseRepository){
        this.firefighterRepository = firefighterRepository;
        this.fireStationRepository = fireStationRepository;
        this.departureResponseRepository = departureResponseRepository;
    }

    public TokenResponse getMyResponseToken(String login){
        Firefighter firefighter = findFirefighter(login);
        return new TokenResponse(firefighter.getResponseToken());
    }

    public TokenResponse getBoardToken(Long fireStationId){
        return new TokenResponse(findFireStation(fireStationId).getBoardToken());
    }

    public DepartureStatusResponse getStatus(String token){
        Firefighter firefighter = findByResponseToken(token);
        return toStatus(firefighter, findActiveResponse(firefighter));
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

    @Transactional
    public DepartureStatusResponse respond(String token){
        Firefighter firefighter = findByResponseToken(token);
        DepartureResponse active = findActiveResponse(firefighter);

        if(active == null){
            active = departureResponseRepository.save(new DepartureResponse(firefighter));
        }

        return toStatus(firefighter,active);
    }

    @Transactional
    public DepartureStatusResponse cancel(String token){
        Firefighter firefighter = findByResponseToken(token);
        DepartureResponse active = findActiveResponse(firefighter);

        if(active != null){
            active.cancel();
        }

        return toStatus(firefighter, null);
    }

    private Firefighter findByResponseToken(String token){
        return firefighterRepository.findByResponseToken(token)
        .orElseThrow(() -> new ResourceNotFoundException("Nieprawidłowy link zgłoszenia."));
    }

    private DepartureResponse findActiveResponse(Firefighter firefighter){
        LocalDateTime since = LocalDateTime.now().minusMinutes(RESPONSE_VALID_MINUTES);
        return departureResponseRepository
        .findFirstByFirefighterIdAndCancelledAtIsNullAndRespondedAtAfterOrderByRespondedAtDesc(firefighter.getId(), since)
        .orElse(null);
    }

    private DepartureStatusResponse toStatus(Firefighter firefighter, DepartureResponse active){
        String name = firefighter.getUser().getName() + " " + firefighter.getUser().getLastName();
        return new DepartureStatusResponse(name, active != null, active != null ? active.getRespondedAt():null);
    }
}