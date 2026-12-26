package com.ignis.API.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ignis.API.dto.response.TokenResponse;
import com.ignis.API.entity.Firefighter;
import com.ignis.API.exception.ResourceNotFoundException;
import com.ignis.API.repository.FirefighterRepository;

@Service
public class DepartureResponseService {

    private final FirefighterRepository firefighterRepository;

    public DepartureResponseService(FirefighterRepository firefighterRepository){
        this.firefighterRepository = firefighterRepository;
    }

    public TokenResponse getMyResponseToken(String login){
        Firefighter firefighter = findFirefighter(login);
        return new TokenResponse(firefighter.getResponseToken());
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
    
}
