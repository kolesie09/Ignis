package com.ignis.API.dto.response;

import java.time.LocalDate;

public class DrivingLicenceResponse {

    private Long id;
    private String typeName;
    private LocalDate obtain;
    private LocalDate renewal;

    public DrivingLicenceResponse(Long id, String typeName, LocalDate obtain, LocalDate renewal) {
        this.id = id;
        this.typeName = typeName;
        this.obtain = obtain;
        this.renewal = renewal;
    }

    public Long getId() {
        return id;
    }

    public String getTypeName() {
        return typeName;
    }

    public LocalDate getObtain() {
        return obtain;
    }

    public LocalDate getRenewal() {
        return renewal;
    }
}
