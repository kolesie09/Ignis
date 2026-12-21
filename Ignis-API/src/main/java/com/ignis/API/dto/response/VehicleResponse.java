package com.ignis.API.dto.response;

public record VehicleResponse(
    Long id,
    String title,
    Integer firefightersCount,
    String carMarkings,
    String statusName,
        String drivingLicenceCategory,
        boolean canDepart
        ) {
} 
