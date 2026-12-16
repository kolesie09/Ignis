package com.ignis.API.controller;

import com.ignis.API.service.FireStationService;

import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ignis.API.dto.request.CreateCityRequest;
import com.ignis.API.dto.response.CityResponse;
import com.ignis.API.entity.FireStation;
import com.ignis.API.service.CityService;

@RestController
@RequestMapping("/api/cities")
public class CityController {

    private final FireStationService fireStationService;
    private final CityService cityService;

    // Konstruktor do wstrzykiwania zależności
    public CityController(CityService cityService, FireStationService fireStationService) {
        this.cityService = cityService;
        this.fireStationService = fireStationService;
    }

    // Endpoint do pobierania miast dla jednostki aktualnie zalogowanego użytkownika
    @GetMapping
    public ResponseEntity<List<CityResponse>> getCities(
            @RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId,
            Authentication authentication) {
        FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);

        List<CityResponse> cities = cityService.getCities(fireStation);

        return ResponseEntity.ok(cities);
    }

    // Endpoint do tworzenia nowego miasta dla aktualnie zalogowanego użytkownika
    @PostMapping
    public ResponseEntity<CityResponse> createCity(
            @Valid @RequestBody CreateCityRequest request,
                    @RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId,
            Authentication authentication) {
        String login = authentication.getName();
        FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);

        return ResponseEntity.ok(cityService.createCity(login, request, fireStation));
    }
}
