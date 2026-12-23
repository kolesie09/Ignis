package com.ignis.API.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ignis.API.dto.request.IncidentRequest;
import com.ignis.API.dto.response.IncidentResponse;
import com.ignis.API.entity.FireStation;
import com.ignis.API.entity.Firefighter;
import com.ignis.API.entity.Incident;
import com.ignis.API.entity.IncidentType;
import com.ignis.API.exception.DuplicateResourceException;
import com.ignis.API.exception.ResourceNotFoundException;
import com.ignis.API.repository.FirefighterRepository;
import com.ignis.API.repository.IncidentRepository;
import com.ignis.API.repository.IncidentTypeRepository;

@Service
public class IncidentService {

    private final IncidentRepository incidentRepository;
    private final IncidentTypeRepository incidentTypeRepository;
    private final FirefighterRepository firefighterRepository;
    private static final String INCIDENT_TYPE_NOT_FOUND = "Nie znaleziono kategorii zdarzenia.";

    public IncidentService(
        IncidentRepository incidentRepository,
        IncidentTypeRepository incidentTypeRepository,
        FirefighterRepository firefighterRepository
    ){
        this.incidentRepository = incidentRepository;
        this.incidentTypeRepository = incidentTypeRepository;
        this.firefighterRepository = firefighterRepository;
    }

    public List<IncidentResponse> getIncidents(Long incidentTypeId, FireStation fireStation)
    {
        IncidentType incidentType = incidentTypeRepository.findById(incidentTypeId)
                .orElseThrow(() -> new ResourceNotFoundException(INCIDENT_TYPE_NOT_FOUND));

        if (!incidentType.getTypeCard().getFireStation().getId().equals(fireStation.getId())) {
            throw new ResourceNotFoundException(INCIDENT_TYPE_NOT_FOUND);
        }

       return incidentRepository
                .findByIncidentTypeAndFireStation(incidentType, fireStation)
                .stream()
                .map(incident -> new IncidentResponse(
                incident.getId(),
                incident.getName()
        ))
                .toList();

        
    }

    @Transactional
    public IncidentResponse createIncident(IncidentRequest request, FireStation fireStation, String login)
    {
        String name = request.name().trim();

        IncidentType incidentType = incidentTypeRepository.findById(request.incidentTypeId())
                .orElseThrow(() -> new ResourceNotFoundException(INCIDENT_TYPE_NOT_FOUND));

        if (!incidentType.getTypeCard().getFireStation().getId().equals(fireStation.getId())) {
            throw new ResourceNotFoundException(INCIDENT_TYPE_NOT_FOUND);
        }

        if(incidentRepository.existsByNameAndIncidentTypeAndFireStation(name, incidentType, fireStation))
        {
            throw new DuplicateResourceException("Taka nazwa powodu wyjazdu już istnieje");
        }

        Firefighter firefighter = firefighterRepository.findByUserLogin(login)
        .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono takiego użytkownika"));

        Incident saved = incidentRepository.save(new Incident(name, incidentType, firefighter, fireStation));

        return new IncidentResponse(saved.getId(), saved.getName());
    }
    
}
