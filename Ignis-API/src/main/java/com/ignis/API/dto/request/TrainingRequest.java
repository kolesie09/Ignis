package com.ignis.API.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;

public record TrainingRequest(
    @NotNull(message = "Nazwa szkolenia nie może być pusta") Long trainingNameId,
    @NotNull(message = "Data ukończenia szkolenia nie może być pusta") LocalDate dateTraining,
    LocalDate dateNextTraining
) {
}
