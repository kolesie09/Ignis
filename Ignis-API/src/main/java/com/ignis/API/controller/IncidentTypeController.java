package com.ignis.API.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ignis.API.dto.response.IncidentTypeResponse;
import com.ignis.API.entity.FireStation;
import com.ignis.API.entity.TypeCard;
import com.ignis.API.exception.ResourceNotFoundException;
import com.ignis.API.repository.IncidentTypeRepository;
import com.ignis.API.repository.TypeCardRepository;
import com.ignis.API.service.FireStationService;

@RestController
@RequestMapping("/api/incident-types")
public class IncidentTypeController {

    private final IncidentTypeRepository incidentTypeRepository;
    private final TypeCardRepository typeCardRepository;
    private final FireStationService fireStationService;
    private static final String TYPE_CARD_NOT_FOUND = "Nie znaleziono typu karty.";

    public IncidentTypeController(
            IncidentTypeRepository incidentTypeRepository,
            TypeCardRepository typeCardRepository,
            FireStationService fireStationService
    ) {
        this.incidentTypeRepository = incidentTypeRepository;
        this.typeCardRepository = typeCardRepository;
        this.fireStationService = fireStationService;
    }

    @GetMapping
    public ResponseEntity<List<IncidentTypeResponse>> getIncidentTypes(
            @RequestParam Long typeCardId,
                    @RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId,
            Authentication authentication) {

        FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);
        TypeCard typeCard = typeCardRepository.findById(typeCardId)
                .orElseThrow(() -> new ResourceNotFoundException(TYPE_CARD_NOT_FOUND));

        if(!typeCard.getFireStation().getId().equals(fireStation.getId()))
        {
            throw new ResourceNotFoundException(TYPE_CARD_NOT_FOUND);
        }

        List<IncidentTypeResponse> response = incidentTypeRepository
                .findByTypeCard(typeCard)
                .stream()
                .map(incidentType -> new IncidentTypeResponse(
                incidentType.getId(),
                incidentType.getName()
        ))
                .toList();

        return ResponseEntity.ok(response);
    }
}
