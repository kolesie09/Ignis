package com.ignis.API.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record IncidentRequest(
        @NotBlank(message = "Nazwa jest wymagana") @Size(max = 100, message = "Liczba znaków nie może być większa niż 100") String name,
        @NotNull(message = "Typ powodu wyjazdu musi być wybrany") Long incidentTypeId) {


}
