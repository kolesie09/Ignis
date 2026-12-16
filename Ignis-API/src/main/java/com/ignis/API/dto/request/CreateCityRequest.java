package com.ignis.API.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateCityRequest {

    @NotBlank(message = "Podaj nazwę miejscowości.")
    @Size(max = 100, message = "Maksymalna długość wynosi 100 znaków")
    private String name;

    public CreateCityRequest() {
    }

    public String getName() {
        return name;
    }
}
