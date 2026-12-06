package com.ignis.API.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record VehicleRequest(
    @NotBlank(message = "Numer operacyjny jest wymagany")
    @Size(max = 20, message = "Liczba znaków nie może przekroczyć 20")
    String carOperationalNumber,
    @NotNull(message = "Liczba miejsc jest wymagana")
    @Min(value = 1, message = "Liczba miejsc nie może być mniejsza niż 1")
    @Max(value = 20, message = "Liczba miejsc nie może być większa niż 20")
    Integer places,
    @NotNull(message = "Status pojazdu jest wymagany")
    Long statusVehicleId,
    @NotNull(message = "Kategoria prawa jazdy jest wymagana")
    Long typeOfDrivingLicenceId,
    @Size(max=50, message = "Liczba znaków nie może przekroczyć 50")
    String carMarkings,
    @Size(max = 50, message = "Liczba znaków nie może przekroczyć 50")
    String carBrand,
    @Size(max = 50, message = "Liczba znaków nie może przekroczyć 50")
    String carModel,
    Long typeVehicleId,
    LocalDate dateCarProduction,
    LocalDate dateCarPurchase
) {
    
}
