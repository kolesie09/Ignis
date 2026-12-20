package com.ignis.API.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ignis.API.dto.request.IncidentRequest;
import com.ignis.API.dto.response.IncidentResponse;
import com.ignis.API.entity.FireStation;
import com.ignis.API.service.FireStationService;
import com.ignis.API.service.IncidentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    private final FireStationService fireStationService;
    private final IncidentService incidentService;

    public IncidentController(

            IncidentService incidentService,
            FireStationService fireStationService
    ) {
        this.incidentService = incidentService;
        this.fireStationService = fireStationService;
    }

    @GetMapping
    public ResponseEntity<List<IncidentResponse>> getIncidentsByIncidentType(
            @RequestParam Long incidentTypeId,
            @RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId,
            Authentication authentication
    ) {
        FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);
        List<IncidentResponse> response = incidentService.getIncidents(incidentTypeId, fireStation);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<IncidentResponse> createIncident(
            @Valid @RequestBody IncidentRequest request,
            @RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId,
            Authentication authentication) {
        FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);
        IncidentResponse response = incidentService.createIncident(request, fireStation, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
