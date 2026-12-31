package com.ignis.API.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ignis.API.dto.response.BoardEntryResponse;
import com.ignis.API.dto.response.BoardResponse;
import com.ignis.API.dto.response.DepartureStatusResponse;
import com.ignis.API.dto.response.TokenResponse;
import com.ignis.API.entity.DepartureResponse;
import com.ignis.API.entity.FireStation;
import com.ignis.API.entity.Firefighter;
import com.ignis.API.exception.ResourceNotFoundException;
import com.ignis.API.repository.DepartureResponseRepository;
import com.ignis.API.repository.FireStationRepository;
import com.ignis.API.repository.FirefighterRepository;

@Service
public class DepartureResponseService {

    private static final int RESPONSE_VALID_MINUTES = 15;
    
    private final FirefighterRepository firefighterRepository;
    private final FireStationRepository fireStationRepository;
    private final DepartureResponseRepository departureResponseRepository;
    private final DepartureCardService departureCardService;

    public DepartureResponseService(FirefighterRepository firefighterRepository, FireStationRepository fireStationRepository, DepartureResponseRepository departureResponseRepository, DepartureCardService departureCardService){
        this.firefighterRepository = firefighterRepository;
        this.fireStationRepository = fireStationRepository;
        this.departureResponseRepository = departureResponseRepository;
        this.departureCardService = departureCardService;
    }

    public TokenResponse getMyResponseToken(String login){
        Firefighter firefighter = findFirefighter(login);
        return new TokenResponse(firefighter.getResponseToken());
    }

    public TokenResponse getBoardToken(Long fireStationId){
        return new TokenResponse(findFireStation(fireStationId).getBoardToken());
    }

    @Transactional(readOnly = true)
    public DepartureStatusResponse getStatus(String token){
        Firefighter firefighter = findByResponseToken(token);
        return toStatus(firefighter, findActiveResponse(firefighter));
    }

    @Transactional
    public TokenResponse regenerateMyResponseToken(String login){
        Firefighter firefighter = findFirefighter(login);
        firefighter.changeResponseToken(UUID.randomUUID().toString());
        return new TokenResponse(firefighter.getResponseToken());
    }

    private Firefighter findFirefighter(String login){
        return firefighterRepository.findByUserLogin(login)
        .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono strażaka."));
    }
    
    @Transactional
    public TokenResponse regenerateBoardToken(Long fireStationId){
        FireStation fireStation = findFireStation(fireStationId);
        fireStation.changeBoardToken(UUID.randomUUID().toString());
        return new TokenResponse(fireStation.getBoardToken());
    }

    private FireStation findFireStation(Long fireStationId){
        return fireStationRepository.findById(fireStationId)
        .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono jednostki."));
    }

    @Transactional
    public DepartureStatusResponse respond(String token){
        Firefighter firefighter = findByResponseTokenWithLock(token);
        DepartureResponse active = findActiveResponse(firefighter);

        if(active == null){
            active = departureResponseRepository.save(new DepartureResponse(firefighter));
        }

        return toStatus(firefighter,active);
    }

    @Transactional
    public DepartureStatusResponse cancel(String token){
        Firefighter firefighter = findByResponseTokenWithLock(token);
        DepartureResponse active = findActiveResponse(firefighter);

        if(active != null){
            active.cancel();
        }

        return toStatus(firefighter, null);
    }

    @Transactional(readOnly = true)
    public BoardResponse getBoard(String token){
        FireStation fireStation = fireStationRepository.findByBoardToken(token)
            .orElseThrow(() -> new ResourceNotFoundException("Nieprawidłowy link tablicy."));

        List<BoardEntryResponse> entries = buildEntries(fireStation);
        

        return new BoardResponse(fireStation.getName(), entries);
    }

    
    private List<BoardEntryResponse> buildEntries(FireStation fireStation){
        LocalDateTime since = LocalDateTime.now().minusMinutes(RESPONSE_VALID_MINUTES);

        List<DepartureResponse> responses = departureResponseRepository.findByFirefighterFireStationIdAndCancelledAtIsNullAndRespondedAtAfterOrderByRespondedAtAsc(fireStation.getId(), since);

        Set<Long> driverIds = departureCardService.getEligibleDrivers(LocalDate.now(), fireStation)
            .values()
            .stream()
            .flatMap(List::stream)
            .collect(Collectors.toSet());

        Set<Long> commanderIds = departureCardService.getQualifiedCommanders(fireStation)
            .stream()
            .collect(Collectors.toSet());

        return responses.stream()
        .map(r -> {
            Firefighter firefighter = r.getFirefighter();
            Long firefighterId = firefighter.getId();

            return new BoardEntryResponse(
                fullName(firefighter),
                r.getRespondedAt(),
                driverIds.contains(firefighterId),
                commanderIds.contains(firefighterId)
            );
        })
        .toList();

    }

    private Firefighter findByResponseToken(String token){
        return firefighterRepository.findByResponseToken(token)
        .orElseThrow(() -> new ResourceNotFoundException("Nieprawidłowy link zgłoszenia."));
    }

    private Firefighter findByResponseTokenWithLock(String token){
        return firefighterRepository.findWithLockByResponseToken(token)
        .orElseThrow(() -> new ResourceNotFoundException("Nieprawidłowy link zgłoszenia."));
    }

    private DepartureResponse findActiveResponse(Firefighter firefighter){
        LocalDateTime since = LocalDateTime.now().minusMinutes(RESPONSE_VALID_MINUTES);
        return departureResponseRepository
        .findFirstByFirefighterIdAndCancelledAtIsNullAndRespondedAtAfterOrderByRespondedAtDesc(firefighter.getId(), since)
        .orElse(null);
    }

    private DepartureStatusResponse toStatus(Firefighter firefighter, DepartureResponse active){
        List<BoardEntryResponse> entries = buildEntries(firefighter.getFireStation());

        long driverCount = entries.stream().filter(BoardEntryResponse::driver).count();
        long commanderCount = entries.stream().filter(BoardEntryResponse::commander).count();
        return new DepartureStatusResponse(fullName(firefighter), active != null, active != null ? active.getRespondedAt():null, entries.size(), driverCount, commanderCount);
    }

    private String fullName(Firefighter firefighter){
        return firefighter.getUser().getName() + " " + firefighter.getUser().getLastName();
    }

}