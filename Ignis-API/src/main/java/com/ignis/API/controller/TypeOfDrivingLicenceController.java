package com.ignis.API.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ignis.API.dto.response.TypeOfDrivingLicenceResponse;
import com.ignis.API.service.LicenceService;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;


@RestController 
@RequestMapping("/api/driving-licence-types")
public class TypeOfDrivingLicenceController {
    
    private final LicenceService licenceService;

    public TypeOfDrivingLicenceController(LicenceService licenceService)
    {
        this.licenceService = licenceService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<TypeOfDrivingLicenceResponse>> getTypeOfDrivingLicence() {
        List<TypeOfDrivingLicenceResponse> typeLicence = licenceService.getTypeOfDrivingLicence();


        return ResponseEntity.ok(typeLicence);
    }
    
}
