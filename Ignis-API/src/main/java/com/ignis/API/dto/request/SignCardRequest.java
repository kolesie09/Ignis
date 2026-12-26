package com.ignis.API.dto.request;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SignCardRequest(
    @Size(max = 500_000, message = "Podpis jest za duży.")
    @Pattern(regexp = "^data:image/png;base64,[A-Za-z0-9+/=]+$", message = "Nieprawidłowy format podpisu.")
    String signature
) {
    
}
