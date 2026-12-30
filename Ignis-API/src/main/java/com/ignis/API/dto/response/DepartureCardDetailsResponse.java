package com.ignis.API.dto.response;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import lombok.Getter;

@Getter
public class DepartureCardDetailsResponse {

    private Long id;
    private Integer departureNumber;
    private LocalDate departureDate;
    private LocalDate returnDate;
    private LocalTime hourDeparture;
    private LocalTime hourReturn;
    private Long cityId;
    private String cityName;
    private Long streetId;
    private String streetName;
    private Long incidentTypeId;
    private String incidentTypeName;
    private Long incidentId;
    private String incidentName;
    private String typeCardName;
    private Long typeCardId;
    private String commanderName;
    private Long commanderId;
    private String createdByName;
    private Integer trip;
    private long durationHours;
    private boolean signed;
    private boolean canSign;

    private List<VehicleCrewResponse> vehicles;

    public DepartureCardDetailsResponse(
            Long id,
            Integer departureNumber,
            LocalDate departureDate,
            LocalDate returnDate,
            LocalTime hourDeparture,
            LocalTime hourReturn,
            Long cityId,
            String cityName,
            Long streetId,
            String streetName,
            Long incidentTypeId,
            String incidentTypeName,
            Long incidentId,
            String incidentName,
            String typeCardName,
            Long typeCardId,
            String commanderName,
            Long commanderId,
            String createdByName,
            List<VehicleCrewResponse> vehicles,
            Integer trip,
            long durationHours,
            boolean signed,
            boolean canSign
    ) {
        this.id = id;
        this.departureNumber = departureNumber;
        this.departureDate = departureDate;
        this.returnDate = returnDate;
        this.hourDeparture = hourDeparture;
        this.hourReturn = hourReturn;
        this.cityId = cityId;
        this.cityName = cityName;
        this.streetId = streetId;
        this.streetName = streetName;
        this.incidentTypeId = incidentTypeId;
        this.incidentTypeName = incidentTypeName;
        this.incidentId = incidentId;
        this.incidentName = incidentName;
        this.typeCardName = typeCardName;
        this.typeCardId = typeCardId;
        this.commanderName = commanderName;
        this.commanderId = commanderId;
        this.createdByName = createdByName;
        this.vehicles = vehicles;
        this.trip = trip;
        this.durationHours = durationHours;
        this.signed = signed;
        this.canSign = canSign;
    }

}
