package com.ignis.API.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.ignis.API.dto.request.CreateCityRequest;
import com.ignis.API.dto.response.CityResponse;
import com.ignis.API.entity.City;
import com.ignis.API.entity.FireStation;
import com.ignis.API.entity.Firefighter;
import com.ignis.API.exception.DuplicateResourceException;
import com.ignis.API.exception.ResourceNotFoundException;
import com.ignis.API.repository.CityRepository;
import com.ignis.API.repository.FirefighterRepository;

@Service
public class CityService {

    private final CityRepository cityRepository;
    private final FirefighterRepository firefighterRepository;

    public CityService(
            CityRepository cityRepository,
            FirefighterRepository firefighterRepository
    ) {
        this.cityRepository = cityRepository;
        this.firefighterRepository = firefighterRepository;
    }

    // Metoda do pobierania miast wybranej jednostki
    public List<CityResponse> getCities(FireStation fireStation) {
        return cityRepository.findByFireStation(fireStation)
                .stream()
                .map(city -> new CityResponse(
                city.getId(),
                city.getName()
        ))
                .toList();
    }

    public CityResponse createCity(String login, CreateCityRequest request, FireStation fireStation) {

        String name = request.getName().trim();

        Firefighter firefighter = firefighterRepository.findByUserLogin(login)
                .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono strażaka dla użytkownika: " + login));

        cityRepository.findByNameAndFireStation(name, fireStation)
                .ifPresent(city -> {
                    throw new DuplicateResourceException("Miasto już istnieje: " + name);
                });

        City city = new City(
                name,
                        fireStation,
                firefighter
        );

        City savedCity = cityRepository.save(city);

        return new CityResponse(
                savedCity.getId(),
                savedCity.getName()
        );
    }
}
