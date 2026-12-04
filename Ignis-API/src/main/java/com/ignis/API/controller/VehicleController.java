package com.ignis.API.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ignis.API.dto.response.DictionaryResponse;
import com.ignis.API.dto.response.VehicleResponse;
import com.ignis.API.entity.FireStation;
import com.ignis.API.service.FireStationService;
import com.ignis.API.service.VehicleService;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final FireStationService fireStationService;
    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService, FireStationService fireStationService) {
        this.vehicleService = vehicleService;
        this.fireStationService = fireStationService;
    }

    @GetMapping
    public ResponseEntity<List<VehicleResponse>> getVehicles(@RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId, Authentication authentication) {
        FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);

        List<VehicleResponse> vehicles = vehicleService.getVehicles(fireStation.getId());

        return ResponseEntity.ok(vehicles);
    }

    @GetMapping("/statuses")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<DictionaryResponse>> getStatusesVehicle() {

        List<DictionaryResponse> statusVehicle = vehicleService.getVehicleStatuses();
        return ResponseEntity.ok(statusVehicle);
    }


    @GetMapping("/types")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<DictionaryResponse>> getTypesVehicle() {

        List<DictionaryResponse> typesVehicle = vehicleService.getVehicleTypes();
        return ResponseEntity.ok(typesVehicle);
    }



    
}
