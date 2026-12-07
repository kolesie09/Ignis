package com.ignis.API.dto.request;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter 
public class DepartureCardRequest {

    @Positive(message = "Numer wyjazdu musi być większy od zera")
    @NotNull(message = "Numer wyjazdu jest wymagany")
    private Integer departureNumber;

    @NotNull(message = "Data wyjazdu jest wymagana")
    private LocalDate date;

    @NotNull(message = "Data powrotu jest wymagana")
    private LocalDate returnDate;

    @NotNull(message = "Godzina wyjazdu jest wymagana")
    private LocalTime timeDeparture;

    @NotNull(message = "Godzina powrotu jest wymagana")
    private LocalTime timeArrival;

    @NotNull(message = "Miejscowość jest wymagana")
    private Long cityId;

    // Ulica jest opcjonalna — serwis obsługuje null
    private Long streetId;

    @NotNull(message = "Liczba kilometrów jest wymagana")
    @PositiveOrZero(message = "Liczba kilometrów nie może być ujemna")
    private Integer distance;

    @NotNull(message = "Powód wyjazdu jest wymagany")
    private Long incidentId;

    // @Valid sprawia, że walidowany jest też każdy element listy (VehicleCrewRequest)
    @NotEmpty(message = "Wymagany jest co najmniej jeden pojazd z obsadą")
    @Valid
    private List<VehicleCrewRequest> crews;


   
}
