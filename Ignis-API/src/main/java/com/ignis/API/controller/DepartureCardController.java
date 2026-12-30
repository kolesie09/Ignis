package com.ignis.API.controller;

import com.ignis.API.service.CardPdfService;


import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ignis.API.dto.request.DepartureCardRequest;
import com.ignis.API.dto.request.SignCardRequest;
import com.ignis.API.dto.response.DepartureCardDetailsResponse;
import com.ignis.API.dto.response.DepartureCardHistoryResponse;
import com.ignis.API.dto.response.DepartureCardResponse;
import com.ignis.API.entity.FireStation;
import com.ignis.API.service.DepartureCardService;
import com.ignis.API.service.FireStationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/departure-cards")
public class DepartureCardController {

    private final FireStationService fireStationService;
    private final DepartureCardService departureCardService;
    private final CardPdfService cardPdfService;

    public DepartureCardController(DepartureCardService departureCardService, FireStationService fireStationService, CardPdfService cardPdfService) {
        this.departureCardService = departureCardService;
        this.fireStationService = fireStationService;
        this.cardPdfService = cardPdfService;
    }

    @PostMapping
    public ResponseEntity<DepartureCardResponse> createDepartureCard(
            @Valid
            @RequestBody DepartureCardRequest request,
            Authentication authentication,
            @RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId
    ) {
        String login = authentication.getName();
        FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);

        return ResponseEntity.ok(
                departureCardService.createDepartureCard(request, login, fireStation)
        );
    }

    @GetMapping
    public ResponseEntity<List<DepartureCardHistoryResponse>> getCardHistory(@RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId, Authentication authentication) {
        FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);

        return ResponseEntity.ok(departureCardService.getCardHistory(fireStation.getId(), authentication.getName()));
    }

    @GetMapping("/to-sign")
    public ResponseEntity<List<DepartureCardHistoryResponse>> getCardsToSign(@RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId, Authentication authentication) {
       FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);
       return ResponseEntity.ok(departureCardService.getCardsToSign(fireStation.getId(), authentication.getName()));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<DepartureCardDetailsResponse> getCardDetails(@PathVariable Long id, @RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId,
            Authentication authentication) {

        FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);
        return ResponseEntity.ok(departureCardService.getCardDetails(id, fireStation.getId(), authentication.getName()));
    }

    @PostMapping("/{id}/revision")
    public ResponseEntity<DepartureCardResponse> createCardRevision(@PathVariable("id") Long parentCardId, @Valid @RequestBody DepartureCardRequest request, @RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId, Authentication authentication) {
        // Pobierz login użytkownika z obiektu Authentication
        String login = authentication.getName();
        FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);
        // Wywołaj metodę serwisu, przekazując login użytkownika
        DepartureCardResponse response = departureCardService.createCardRevision(parentCardId, request, login, fireStation.getId());

        return ResponseEntity.ok(response);

    }

    @GetMapping("/eligible-drivers")
    public ResponseEntity<Map<Long, List<Long>>> getEligibleDrivers(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId,
            Authentication authentication) {
        FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);

        return ResponseEntity.ok(departureCardService.getEligibleDrivers(date, fireStation));
    }

    @GetMapping("/qualified-commanders")
    public ResponseEntity<List<Long>> getQualifiedCommanders(@RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId,
            Authentication authentication) {
                FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);
            
        return ResponseEntity.ok(departureCardService.getQualifiedCommanders(fireStation));
    }
    
    @PostMapping("/{id}/sign")
    public ResponseEntity<Void> signCard(@PathVariable Long id, @Valid @RequestBody SignCardRequest request, @RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId, Authentication authentication) {
        FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);
        departureCardService.signCard(id, authentication.getName(), fireStation.getId(), request.signature());
        
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> getCardPdf(@PathVariable Long id, @RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId, Authentication authentication) {
        FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);
        byte[] pdf = cardPdfService.generateCardPdf(id, fireStation.getId());
        
        return ResponseEntity.ok()
        .contentType(MediaType.APPLICATION_PDF)
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"karta-" + id + ".pdf\"")
        .body(pdf);
    }
    
}
