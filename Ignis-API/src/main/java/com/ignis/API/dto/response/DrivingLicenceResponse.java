package com.ignis.API.dto.response;

import java.time.LocalDate;

import lombok.Getter;
@Getter 
public class DrivingLicenceResponse {

    private Long id;
    private String typeName;
    private Long typeId;
    private LocalDate obtain;
    private LocalDate renewal;

    public DrivingLicenceResponse(Long id, String typeName, Long typeId, LocalDate obtain, LocalDate renewal) {
        this.id = id;
        this.typeName = typeName;
        this.typeId = typeId;
        this.obtain = obtain;
        this.renewal = renewal;
    }

    
}
