package com.ignis.API.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ignis.API.dto.response.TokenResponse;
import com.ignis.API.service.DepartureResponseService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;


@RestController
@RequestMapping("/api/departure-responses")
public class DepartureResponseController {
    
    private final DepartureResponseService departureResponseService;

    public DepartureResponseController(DepartureResponseService departureResponseService){
        this.departureResponseService = departureResponseService;
    }

    @GetMapping("/my-token")
    public ResponseEntity<TokenResponse> getMyToken(Authentication authentication) {
        return ResponseEntity.ok(departureResponseService.getMyResponseToken(authentication.getName()));
    }

    @PostMapping("/my-token")
    public ResponseEntity<TokenResponse> regenerateMyToken(Authentication authentication) {
       return ResponseEntity.ok(departureResponseService.regenerateMyResponseToken(authentication.getName()));
    }
    
    
}
