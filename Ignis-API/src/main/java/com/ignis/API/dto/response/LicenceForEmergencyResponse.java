package com.ignis.API.dto.response;

import java.time.LocalDate;

public class LicenceForEmergencyResponse {

    private Long id;
    private String licenceNumber;
    private LocalDate obtain;
    private LocalDate renewal;

    public LicenceForEmergencyResponse(Long id, String licenceNumber, LocalDate obtain, LocalDate renewal) {
        this.id = id;
        this.licenceNumber = licenceNumber;
        this.obtain = obtain;
        this.renewal = renewal;
    }

    public Long getId() {
        return id;
    }

    public String getLicenceNumber() {
        return licenceNumber;
    }

    public LocalDate getObtain() {
        return obtain;
    }

    public LocalDate getRenewal() {
        return renewal;
    }

}
