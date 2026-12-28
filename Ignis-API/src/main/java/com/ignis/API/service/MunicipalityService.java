package com.ignis.API.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.ignis.API.dto.request.CreateMunicipalityRequest;
import com.ignis.API.dto.response.MunicipalityResponse;
import com.ignis.API.entity.Municipality;
import com.ignis.API.repository.MunicipalityRepository;

@Service
public class MunicipalityService {

    private final MunicipalityRepository municipalityRepository;

    public MunicipalityService(MunicipalityRepository municipalityRepository) {
        this.municipalityRepository = municipalityRepository;
    }

    public List<MunicipalityResponse> getAllMunicipalities() {
        return municipalityRepository
                .findAll()
                .stream()
                .map(municipality -> new MunicipalityResponse(
                        municipality.getId(),
                        municipality.getName()
                ))
                .toList();
    }

    @Transactional
    public MunicipalityResponse createMunicipality(CreateMunicipalityRequest request){
        String name = request.name().trim();
        boolean exists = municipalityRepository.existsByNameIgnoreCase(name);

        if(exists){
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Gmina o podanej nazwie już istnieje.");
        }

        Municipality saved = municipalityRepository.save(new Municipality(name));

        return new MunicipalityResponse(saved.getId(), saved.getName());
    }
}
