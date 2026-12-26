package com.ignis.API.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ignis.API.dto.response.DepartureStatusResponse;
import com.ignis.API.service.DepartureResponseService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;



@RestController
@RequestMapping("/api/public/responses")
public class PublicDepartureResponseController {

    private final DepartureResponseService departureResponseService;

    public PublicDepartureResponseController(DepartureResponseService departureResponseService){
        this.departureResponseService = departureResponseService;
    }

    @GetMapping("/{token}")
    public ResponseEntity<DepartureStatusResponse> getStatus(@PathVariable String token) {
        return ResponseEntity.ok(departureResponseService.getStatus(token));
    }
    
    @PostMapping("/{token}")
    public ResponseEntity<DepartureStatusResponse> respond(@PathVariable String token) {
        return ResponseEntity.ok(departureResponseService.respond(token));
    }

    @DeleteMapping("/{token}")
    public ResponseEntity<DepartureStatusResponse> cancel(@PathVariable String token){
        return ResponseEntity.ok(departureResponseService.cancel(token));
    }
    
}
