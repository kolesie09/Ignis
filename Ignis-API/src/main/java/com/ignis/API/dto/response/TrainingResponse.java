package com.ignis.API.dto.response;

import java.time.LocalDate;

import lombok.Getter;

@Getter
public class TrainingResponse {

    private Long id;
    private Long trainingNameId;
    private String trainingName;
    private LocalDate dateTraining;
    private LocalDate dateNextTraining;

    public TrainingResponse(Long id, Long trainingNameId, String trainingName, LocalDate dateTraining, LocalDate dateNextTraining){
        this.id = id;
        this.trainingNameId = trainingNameId;
        this.trainingName = trainingName;
        this.dateTraining = dateTraining;
        this.dateNextTraining = dateNextTraining;
    }

    
    
}
