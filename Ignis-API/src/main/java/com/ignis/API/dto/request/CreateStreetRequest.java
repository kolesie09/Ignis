package com.ignis.API.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreateStreetRequest {

    @NotBlank(message = "Podaj nazwę ulicy.")
    @Size(max = 100, message = "Maksymalna długość wynosi 100 znaków")
    private String name;

    @NotNull(message = "Wybierz miejscowość.")
    private Long cityId;

    public CreateStreetRequest() {
    }

    public String getName() {
        return name;
    }

    public Long getCityId() {
        return cityId;
    }
}
