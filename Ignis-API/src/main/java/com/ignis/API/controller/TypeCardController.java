package com.ignis.API.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ignis.API.dto.response.DictionaryResponse;
import com.ignis.API.entity.FireStation;
import com.ignis.API.repository.TypeCardRepository;
import com.ignis.API.service.FireStationService;

@RestController
@RequestMapping("/api/card-types")
public class TypeCardController {

    private final TypeCardRepository typeCardRepository;
    private final FireStationService fireStationService;

    public TypeCardController(
            TypeCardRepository typeCardRepository,
            FireStationService fireStationService
    ) {
        this.typeCardRepository = typeCardRepository;
        this.fireStationService = fireStationService;
    }

    @GetMapping
    public ResponseEntity<List<DictionaryResponse>> getIncidentTypes(
            @RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId,
            Authentication authentication) {

        FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);

        List<DictionaryResponse> response = typeCardRepository
                .findByFireStationIdOrderByIdAsc(fireStation.getId())
                .stream()
                .map(t -> new DictionaryResponse(
                t.getId(),
                t.getName()
        ))
                .toList();

        return ResponseEntity.ok(response);
    }
    
}
