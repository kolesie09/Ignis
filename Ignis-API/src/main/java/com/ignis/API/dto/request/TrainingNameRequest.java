package com.ignis.API.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TrainingNameRequest(@NotBlank(message = "Podaj nazwę szkolenia.")@Size(max = 255, message = "Nazwa szkolenia nie może przekroczyć 255 znaków") String name) {
    
}
