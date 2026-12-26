package com.ignis.API.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ignis.API.dto.response.TokenResponse;
import com.ignis.API.entity.FireStation;
import com.ignis.API.service.DepartureResponseService;
import com.ignis.API.service.FireStationService;




@RestController
@RequestMapping("/api/departure-responses")
public class DepartureResponseController {
    
    private final FireStationService fireStationService;
    private final DepartureResponseService departureResponseService;

    public DepartureResponseController(DepartureResponseService departureResponseService, FireStationService fireStationService){
        this.departureResponseService = departureResponseService;
        this.fireStationService = fireStationService;
    }

    @GetMapping("/my-token")
    public ResponseEntity<TokenResponse> getMyToken(Authentication authentication) {
        return ResponseEntity.ok(departureResponseService.getMyResponseToken(authentication.getName()));
    }

    @PostMapping("/my-token")
    public ResponseEntity<TokenResponse> regenerateMyToken(Authentication authentication) {
       return ResponseEntity.ok(departureResponseService.regenerateMyResponseToken(authentication.getName()));
    }
    
    @GetMapping("/board-token")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TokenResponse> getBoardToken(@RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId,
        Authentication authentication) {
        FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);
        return ResponseEntity.ok(departureResponseService.getBoardToken(fireStation.getId()));
    }

    @PostMapping("/board-token")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TokenResponse> regenerateBoardToken(@RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId,
        Authentication authentication) {
       FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);
       return ResponseEntity.ok(departureResponseService.regenerateBoardToken(fireStation.getId()));
    }
    
    
}
