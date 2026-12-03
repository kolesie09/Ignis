package com.ignis.API.dto.request;

import java.util.List;

import jakarta.validation.constraints.NotNull;

public record DrivingLicencesRequest(@NotNull(message = "Typ nie może być pusty") List<Long> typeIds) {
}
