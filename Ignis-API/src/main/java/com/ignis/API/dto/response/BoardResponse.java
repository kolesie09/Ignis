package com.ignis.API.dto.response;

import java.util.List;

public record BoardResponse(String fireStationName, List<BoardEntryResponse> responders) {
    
}
