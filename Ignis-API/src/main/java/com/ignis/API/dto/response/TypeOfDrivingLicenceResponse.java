package com.ignis.API.dto.response;

import lombok.Getter;

@Getter 
public class TypeOfDrivingLicenceResponse {

    private Long id;
    private String name;

    public TypeOfDrivingLicenceResponse(Long id, String name)
    {
        this.id = id;
        this.name = name;
    }
    
}
