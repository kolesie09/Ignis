package com.ignis.API.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.ignis.API.dto.request.CreateStreetRequest;
import com.ignis.API.dto.response.StreetResponse;
import com.ignis.API.entity.City;
import com.ignis.API.entity.FireStation;
import com.ignis.API.entity.Firefighter;
import com.ignis.API.entity.Street;
import com.ignis.API.exception.DuplicateResourceException;
import com.ignis.API.exception.ResourceNotFoundException;
import com.ignis.API.repository.CityRepository;
import com.ignis.API.repository.FirefighterRepository;
import com.ignis.API.repository.StreetRepository;

@Service
public class StreetService {

    private final StreetRepository streetRepository;
    private final CityRepository cityRepository;
    private final FirefighterRepository firefighterRepository;
    private static final String CITY_NOT_FOUND = "Nie znaleziono miejscowości.";

    public StreetService(
            StreetRepository streetRepository,
            CityRepository cityRepository,
            FirefighterRepository firefighterRepository
    ) {
        this.streetRepository = streetRepository;
        this.cityRepository = cityRepository;
        this.firefighterRepository = firefighterRepository;
    }

    public List<StreetResponse> getStreetsByCity(Long cityId, FireStation fireStation) {
        City city = findCityInStation(cityId, fireStation);

        return streetRepository.findByCity(city)
                .stream()
                .map(street -> new StreetResponse(
                street.getId(),
                street.getName()
        ))
                .toList();
    }

    public StreetResponse createStreet(String login, CreateStreetRequest request, FireStation fireStation) {
        String name = request.getName().trim();
        // Pobierz strażaka na podstawie loginu
        Firefighter firefighter = firefighterRepository.findByUserLogin(login)
                .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono strażaka dla użytkownika: " + login));

        // Pobierz miasto na podstawie ID z requestu

        City city = findCityInStation(request.getCityId(), fireStation);

        // Sprawdź, czy ulica o tej samej nazwie już istnieje w danym mieście
        streetRepository.findByNameAndCity(name, city)
                .ifPresent(street -> {
                    throw new DuplicateResourceException("Ulica już istnieje: " + name);

                });

       
        // Utwórz nową ulicę
        Street street = new Street(
                name,
                        city,
                firefighter
        );

        // Zapisz ulicę w bazie danych
        Street savedStreet = streetRepository.save(street);

        // Zwróć odpowiedź z danymi nowo utworzonej ulicy
        return new StreetResponse(
                savedStreet.getId(),
                savedStreet.getName()
        );
    }

    private City findCityInStation(Long cityId, FireStation fireStation) {
        City city = cityRepository.findById(cityId)
                .orElseThrow(() -> new ResourceNotFoundException(CITY_NOT_FOUND));

        if (!city.getFireStation().getId().equals(fireStation.getId())) {
            throw new ResourceNotFoundException(CITY_NOT_FOUND);
        }

        return city;

    }
}
