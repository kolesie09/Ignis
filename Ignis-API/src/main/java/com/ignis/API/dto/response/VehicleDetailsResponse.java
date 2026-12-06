package com.ignis.API.dto.response;

import java.time.LocalDate;

public record VehicleDetailsResponse(
    Long id,
    String carOperationalNumber,
    Integer places,
    Long statusVehicleId,
    Long typeOfDrivingLicenceId,
    String carMarkings,
    String carBrand,
    String carModel,
    Long typeVehicleId,
    LocalDate dateCarProduction,
    LocalDate dateCarPurchase
) {
    
}
