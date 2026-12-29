package com.ignis.API.dto.response;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import lombok.Getter;
@Getter
public class DepartureCardHistoryResponse {

    private Long id;
    private Integer departureNumber;
    private LocalDate departureDate;
    private LocalDate returnDate;
    private LocalTime hourDeparture;
    private LocalTime hourReturn;
    private String placeName;
    private String incidentName;
    private String commanderName;
    private String typeCardName;
    private boolean signed;
    private boolean canSign;
    private long durationHours;
    private List<String> vehicles;

    protected DepartureCardHistoryResponse() {
    }

    public DepartureCardHistoryResponse(
            Long id,
            Integer departureNumber,
            LocalDate departureDate,
            LocalDate returnDate,
            LocalTime hourDeparture,
            LocalTime hourReturn,
            String placeName,
            String incidentName,
            String commanderName,
            String typeCardName,
            boolean signed,
            boolean canSign,
            long durationHours,
            List<String> vehicles
    ) {
        this.id = id;
        this.departureNumber = departureNumber;
        this.departureDate = departureDate;
        this.returnDate = returnDate;
        this.hourDeparture = hourDeparture;
        this.hourReturn = hourReturn;
        this.placeName = placeName;
        this.incidentName = incidentName;
        this.commanderName = commanderName;
        this.typeCardName = typeCardName;
        this.signed = signed;
        this.canSign = canSign;
        this.durationHours = durationHours;
        this.vehicles = vehicles;
    }

    
}
