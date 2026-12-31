package com.ignis.API.dto.response;

import java.time.LocalDateTime;

public record DepartureStatusResponse(String firefighterName, boolean active, LocalDateTime respondedAt, long responderCount, long driverCount, long commanderCount) {
    
    

    
}
