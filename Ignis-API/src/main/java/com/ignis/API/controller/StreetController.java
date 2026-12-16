package com.ignis.API.controller;

import com.ignis.API.service.FireStationService;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ignis.API.dto.request.CreateStreetRequest;
import com.ignis.API.dto.response.StreetResponse;
import com.ignis.API.entity.FireStation;
import com.ignis.API.service.StreetService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/streets")
public class StreetController {

    private final FireStationService fireStationService;
    private final StreetService streetService;

    // Konstruktor do wstrzykiwania zależności
    public StreetController(StreetService streetService, FireStationService fireStationService) {
        this.streetService = streetService;
        this.fireStationService = fireStationService;
    }

    @GetMapping
    public ResponseEntity<List<StreetResponse>> getStreetsByCity(
            @RequestParam Long cityId,
            @RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId,
            Authentication authentication) {
        FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);
        return ResponseEntity.ok(streetService.getStreetsByCity(cityId, fireStation));
    }

    @PostMapping
    public ResponseEntity<StreetResponse> createStreet(@Valid @RequestBody CreateStreetRequest request,
                    Authentication authentication,
            @RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId) {
        String login = authentication.getName();
        FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);
        return ResponseEntity.ok(streetService.createStreet(login, request, fireStation));
    }

}
