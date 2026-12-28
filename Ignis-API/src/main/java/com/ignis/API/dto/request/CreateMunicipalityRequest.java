package com.ignis.API.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateMunicipalityRequest(
    @NotBlank(message = "Nazwa gminy jest wymagana")
    @Size(
        max = 255,
        message = "Nazwa jednostki może mieć maksymalnie 255 znaków"
    )
    String name
) {
    
}
