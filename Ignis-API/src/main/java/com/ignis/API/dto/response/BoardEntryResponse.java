package com.ignis.API.dto.response;

import java.time.LocalDateTime;

public record BoardEntryResponse(String firefighterName, LocalDateTime respondedAt, boolean driver, boolean commander) {
    
}
