package com.ignis.API.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LicenceForEmergencyRequest(
    @NotBlank(message = "Identyfikator uprawnienia na pojazdy uprzywilejowane nie może być pusty") @Size(max = 20, message = "Numer może mieć maksymalnie 20 znaków") String licenceNumber,
    @NotNull(message = "Data otrzymania uprawnienia nie może być pusta") LocalDate obtain, 
    @NotNull(message = "Data zakończenia uprawnienia nie może być pusta") LocalDate renewal) {
    
}
