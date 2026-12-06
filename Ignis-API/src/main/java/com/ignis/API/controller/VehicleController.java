package com.ignis.API.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ignis.API.dto.request.DictionaryRequest;
import com.ignis.API.dto.request.VehicleRequest;
import com.ignis.API.dto.response.DictionaryResponse;
import com.ignis.API.dto.response.VehicleDetailsResponse;
import com.ignis.API.dto.response.VehicleResponse;
import com.ignis.API.entity.FireStation;
import com.ignis.API.service.FireStationService;
import com.ignis.API.service.VehicleService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PutMapping;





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

    @PostMapping("/statuses")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> addVehicleStatus(@Valid @RequestBody DictionaryRequest request, Authentication authentication) {
       
        vehicleService.addVehicleStatus(request.name(), authentication.getName());
       
        return ResponseEntity.status(HttpStatus.CREATED).build();

    }
    


    @GetMapping("/types")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<DictionaryResponse>> getTypesVehicle() {

        List<DictionaryResponse> typesVehicle = vehicleService.getVehicleTypes();
        return ResponseEntity.ok(typesVehicle);
    }

    @PostMapping("/types")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> addTypeVehicle(@Valid @RequestBody DictionaryRequest request) {
        vehicleService.addTypeVehicle(request.name());
        
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
    

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> addVehicle(@Valid @RequestBody VehicleRequest request, @RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId, Authentication authentication) {
        FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);

        vehicleService.addVehicle(request, fireStation, authentication.getName());
        
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<VehicleDetailsResponse> getVehicle(@PathVariable Long id, @RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId,Authentication authentication) {
        FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);

        VehicleDetailsResponse vehicleDetails = vehicleService.getVehicle(id, fireStation);
        return ResponseEntity.ok(vehicleDetails);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> putVehicle(@PathVariable Long id, @Valid @RequestBody VehicleRequest request, @RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId, Authentication authentication) {
       FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);
        vehicleService.updateVehicle(id, request, fireStation);
        
        return ResponseEntity.noContent().build();
    }
    
    

    
}
