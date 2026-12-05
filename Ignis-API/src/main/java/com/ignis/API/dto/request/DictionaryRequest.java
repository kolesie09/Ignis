package com.ignis.API.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DictionaryRequest(@NotBlank(message = "Nazwa jest wymagana") @Size(max = 50, message = "Liczba znaków nie może przekroczyć 50") String name) {
    
}
