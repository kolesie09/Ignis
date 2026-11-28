package com.ignis.API.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ignis.API.dto.response.VehicleResponse;
import com.ignis.API.security.SecurityUtils;
import com.ignis.API.service.VehicleService;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @GetMapping
    public ResponseEntity<List<VehicleResponse>> getVehicles(Authentication authentication) {
        boolean isSuperAdmin = SecurityUtils.isSuperAdmin(authentication);

        List<VehicleResponse> vehicles = vehicleService.getVehicles(authentication.getName(), isSuperAdmin);

        return ResponseEntity.ok(vehicles);
    }
}
