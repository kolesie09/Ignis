package com.ignis.API.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ignis.API.dto.request.TrainingNameRequest;
import com.ignis.API.dto.response.DictionaryResponse;
import com.ignis.API.service.TrainingNameService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;



@RestController
@RequestMapping("/api/training-names")
public class TrainingNameController {
    
    private final TrainingNameService trainingNameService;

    public TrainingNameController(TrainingNameService trainingNameService){
        this.trainingNameService = trainingNameService;
    }

    @GetMapping
    public ResponseEntity<List<DictionaryResponse>> getTrainingName() {
        return ResponseEntity.ok(trainingNameService.getTrainingNames());
    }
    
    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<DictionaryResponse> postTrainingName(@Valid @RequestBody TrainingNameRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(trainingNameService.addTrainingName(request));
    }
    
}
