package com.ignis.API.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.ignis.API.dto.request.DepartureCardRequest;
import com.ignis.API.dto.request.VehicleCrewRequest;
import com.ignis.API.dto.response.CrewMemberResponse;
import com.ignis.API.dto.response.DepartureCardDetailsResponse;
import com.ignis.API.dto.response.DepartureCardHistoryResponse;
import com.ignis.API.dto.response.DepartureCardResponse;
import com.ignis.API.dto.response.VehicleCrewResponse;
import com.ignis.API.entity.Card;
import com.ignis.API.entity.City;
import com.ignis.API.entity.EmailSend;
import com.ignis.API.entity.EmailStatus;
import com.ignis.API.entity.FireStation;
import com.ignis.API.entity.Firefighter;
import com.ignis.API.entity.FirefighterActionRole;
import com.ignis.API.entity.Garage;
import com.ignis.API.entity.Incident;
import com.ignis.API.entity.IncidentType;
import com.ignis.API.entity.Place;
import com.ignis.API.entity.Street;
import com.ignis.API.entity.TypeCard;
import com.ignis.API.entity.TypeFunction;
import com.ignis.API.entity.User;
import com.ignis.API.entity.VehicleToCard;
import com.ignis.API.exception.ResourceNotFoundException;
import com.ignis.API.repository.CardRepository;
import com.ignis.API.repository.CityRepository;
import com.ignis.API.repository.DrivingLicenceRepository;
import com.ignis.API.repository.EmailSendRepository;
import com.ignis.API.repository.EmailStatusRepository;
import com.ignis.API.repository.FirefighterActionRoleRepository;
import com.ignis.API.repository.FirefighterRepository;
import com.ignis.API.repository.GarageRepository;
import com.ignis.API.repository.IncidentRepository;
import com.ignis.API.repository.LicenceForEmergencyRepository;
import com.ignis.API.repository.PlaceRepository;
import com.ignis.API.repository.StreetRepository;
import com.ignis.API.repository.TrainingRepository;
import com.ignis.API.repository.TypeCardRepository;
import com.ignis.API.repository.TypeFunctionRepository;
import com.ignis.API.repository.VehicleToCardRepository;

@Service
public class DepartureCardService {

    
    private final CardRepository cardRepository;
    private final PlaceRepository placeRepository;
    private final EmailSendRepository emailSendRepository;
    private final EmailStatusRepository emailStatusRepository;
    private final CityRepository cityRepository;
    private final StreetRepository streetRepository;
    private final IncidentRepository incidentRepository;
    private final GarageRepository garageRepository;
    private final FirefighterRepository firefighterRepository;
    private final TypeFunctionRepository typeFunctionRepository;
    private final VehicleToCardRepository vehicleToCardRepository;
    private final FirefighterActionRoleRepository firefighterActionRoleRepository;
    private final TypeCardRepository typeCardRepository;
    private final LicenceForEmergencyRepository licenceForEmergencyRepository;
    private final DrivingLicenceRepository drivingLicenceRepository;
    private final TrainingRepository trainingRepository;

    private static final String CITY_NOT_FOUND = "Nie znaleziono miejscowości.";
    private static final String STREET_NOT_FOUND = "Nie znaleziono ulicy.";
    private static final String INCIDENT_NOT_FOUND = "Nie znaleziono powodu wyjazdu.";
    private static final String VEHICLE_NOT_FOUND = "Nie znaleziono pojazdu.";
    private static final String FIREFIGHTER_NOT_FOUND = "Nie znaleziono strażaka.";
    private static final String TYPE_CARD_NOT_FOUND = "Nie znaleziono typu karty.";
    private static final List<Long> COMMANDER_TRAINING_IDS = List.of(2L,3L);


    public DepartureCardService(
            CardRepository cardRepository,
            PlaceRepository placeRepository,
            EmailSendRepository emailSendRepository,
            EmailStatusRepository emailStatusRepository,
            CityRepository cityRepository,
            StreetRepository streetRepository,
            IncidentRepository incidentRepository,
            GarageRepository garageRepository,
            FirefighterRepository firefighterRepository,
            TypeFunctionRepository typeFunctionRepository,
            VehicleToCardRepository vehicleToCardRepository,
            FirefighterActionRoleRepository firefighterActionRoleRepository,
            TypeCardRepository typeCardRepository,
            DrivingLicenceRepository drivingLicenceRepository,
            LicenceForEmergencyRepository licenceForEmergencyRepository, 
            TrainingRepository trainingRepository

    ) {
        this.cardRepository = cardRepository;
        this.placeRepository = placeRepository;
        this.emailSendRepository = emailSendRepository;
        this.emailStatusRepository = emailStatusRepository;
        this.cityRepository = cityRepository;
        this.streetRepository = streetRepository;
        this.incidentRepository = incidentRepository;
        this.garageRepository = garageRepository;
        this.firefighterRepository = firefighterRepository;
        this.typeFunctionRepository = typeFunctionRepository;
        this.vehicleToCardRepository = vehicleToCardRepository;
        this.firefighterActionRoleRepository = firefighterActionRoleRepository;
        this.typeCardRepository = typeCardRepository;
        this.drivingLicenceRepository = drivingLicenceRepository;
        this.licenceForEmergencyRepository = licenceForEmergencyRepository;
        this.trainingRepository = trainingRepository;

    }

    // Metoda do tworzenia karty wyjazdu
    @Transactional
    public DepartureCardResponse createDepartureCard(DepartureCardRequest request, String login, FireStation fireStation) {
        validateDates(request);
        validateCrews(request);

        TypeCard typeCard = typeCardRepository.findById(request.getTypeCardId())
                .orElseThrow(() -> new ResourceNotFoundException(TYPE_CARD_NOT_FOUND));

        if (!typeCard.getFireStation().getId().equals(fireStation.getId())) {
            throw new ResourceNotFoundException(TYPE_CARD_NOT_FOUND);
        }

        int year = request.getDate().getYear();
        int departureNumber = cardRepository.findMaxNumberInYear(fireStation.getId(), typeCard.getId(),
                LocalDate.of(year, 1, 1), LocalDate.of(year, 12, 31)) + 1;
        Firefighter createdBy = firefighterRepository.findByUserLogin(login)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Nie znaleziono strażaka dla użytkownika: " + login
                ));
        City city = cityRepository.findById(request.getCityId())
                .orElseThrow(() -> new ResourceNotFoundException(CITY_NOT_FOUND));

        if(!city.getFireStation().getId().equals(fireStation.getId())){
                throw new ResourceNotFoundException(CITY_NOT_FOUND);
        }

        Street street = null;

        if (request.getStreetId() != null) {
            street = streetRepository.findById(request.getStreetId())
                    .orElseThrow(() -> new ResourceNotFoundException(STREET_NOT_FOUND));

            if (!street.getCity().getId().equals(city.getId())) {
                throw new ResourceNotFoundException(STREET_NOT_FOUND);
            }
        }

        Incident incident = incidentRepository.findById(request.getIncidentId())
                .orElseThrow(() -> new ResourceNotFoundException(INCIDENT_NOT_FOUND));

        if (!incident.getFireStation().getId().equals(fireStation.getId()) || !incident.getIncidentType().getTypeCard().getId().equals(typeCard.getId())) {
            throw new ResourceNotFoundException(INCIDENT_NOT_FOUND);
        }

        EmailStatus emailStatus = emailStatusRepository.findByName("Nie wysłano")
                .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono statusu e-mail: Nie wysłano."));

        Place place = getOrCreatePlace(city, street, createdBy);

        EmailSend emailSend = emailSendRepository.save(new EmailSend(emailStatus));

        Long commanderId = request.getCardCommanderId();

        boolean isVehicleCommander = request.getCrews().stream()
                .anyMatch(crew -> commanderId.equals(crew.getCommanderId()));

        if (!isVehicleCommander) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Dowódca akcji musi być dowódcą jednego z pojazdów.");
        }

        Firefighter commander = firefighterRepository.findById(commanderId)
                .orElseThrow(() -> new ResourceNotFoundException(FIREFIGHTER_NOT_FOUND));

        Card card = new Card(
                departureNumber,
                request.getDate(),
                request.getReturnDate(),
                request.getTimeDeparture(),
                request.getTimeArrival(),
                request.getDistance(),
                place,
                incident,
                emailSend,
                commander,
                typeCard,
                createdBy,
                fireStation,
                null,
                true
        );

        Card savedCard = cardRepository.save(card);

        saveCrews(request, savedCard, Set.of());

        return new DepartureCardResponse(
                savedCard.getId(),
                savedCard.getDepartureNumber(),
                "Karta wyjazdu została zapisana."
        );
    }

    // Metoda pomocnicza do zapisywania załóg pojazdów i przypisywania ról strażakom
    private void saveCrews(DepartureCardRequest request, Card card, Set<Long> allowedVehicleIds) {
        if (request.getCrews() == null || request.getCrews().isEmpty()) {
            return;
        }


        TypeFunction driverFunction = getTypeFunction("Kierowca");
        TypeFunction commanderFunction = getTypeFunction("Dowódca");
        TypeFunction firefighterFunction = getTypeFunction("Strażak");

        // Zapisz powiązania pojazdów z kartą i przypisz role strażakom
        for (VehicleCrewRequest crew : request.getCrews()) {
            Garage garage = garageRepository.findById(crew.getVehicleId())
                    .orElseThrow(() -> new ResourceNotFoundException(VEHICLE_NOT_FOUND));


            if (!garage.getFireStation().getId().equals(card.getFireStation().getId())) {
                throw new ResourceNotFoundException(VEHICLE_NOT_FOUND);
            }

            if (!garage.getStatusVehicle().isCanDepart() && !allowedVehicleIds.contains(garage.getId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pojazd " + garage.getCarOperationalNumber()
                        + " nie może wyjechać (status: " + garage.getStatusVehicle().getName() + ").");
            }

            Set<Long> people = new HashSet<>();

            if (crew.getDriverId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Pojazd " + garage.getCarOperationalNumber() + " nie posiada kierowcy.");
            }

            if (crew.getCommanderId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pojazd " + garage.getCarOperationalNumber()
                        + " nie posiada dowódcy. Jeśli dowodzi kierowca, wybierz go także jako dowódcę.");
            }

            if(crew.getDriverId().equals(crew.getCommanderId())){
                Firefighter firefighter = firefighterRepository.findById(crew.getDriverId())
                .orElseThrow(() -> new ResourceNotFoundException(FIREFIGHTER_NOT_FOUND));
                if (!firefighter.getFireStation().getId().equals(card.getFireStation().getId())) {
                    throw new ResourceNotFoundException(FIREFIGHTER_NOT_FOUND);
                }
                if(!trainingRepository.existsByUserIdAndTrainingNameIdIn(firefighter.getUser().getId(), COMMANDER_TRAINING_IDS)){
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Kierowca pojazdu " + garage.getCarOperationalNumber() + " nie ma kursu dowódcy i nie może dowodzić pojazdem.");
                }
            }

            people.add(crew.getDriverId());
            people.add(crew.getCommanderId());

            if (crew.getFirefighterIds() != null) {
                people.addAll(crew.getFirefighterIds());
            }

            if (people.size() > garage.getPlaces()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Pojazd " + garage.getCarOperationalNumber() + " ma tylko " + garage.getPlaces() + " miejsc.");
            }

            VehicleToCard vehicleToCard = vehicleToCardRepository.save(
                    new VehicleToCard(card, garage)
            );

            if (crew.getDriverId() != null) {
                Firefighter driver = saveFirefighterRole(vehicleToCard, crew.getDriverId(), driverFunction);
                validateDriver(driver, garage, card.getDepartureDate());
            }

            if (crew.getCommanderId() != null) {
                saveFirefighterRole(vehicleToCard, crew.getCommanderId(), commanderFunction);
            }

            if (crew.getFirefighterIds() != null) {
                crew.getFirefighterIds().forEach(firefighterId
                        -> saveFirefighterRole(vehicleToCard, firefighterId, firefighterFunction)
                );
            }
        }
    }

    // Metoda pomocnicza do pobierania TypeFunction po nazwie
    private TypeFunction getTypeFunction(String name) {
        return typeFunctionRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono funkcji: " + name));
    }

    // Metoda pomocnicza do zapisywania roli strażaka w akcji
    private Firefighter saveFirefighterRole(
            VehicleToCard vehicleToCard,
            Long firefighterId,
            TypeFunction typeFunction
    ) {
        Firefighter firefighter = firefighterRepository.findById(firefighterId)
                .orElseThrow(() -> new ResourceNotFoundException(FIREFIGHTER_NOT_FOUND));

        if (!firefighter.getFireStation().getId().equals(vehicleToCard.getCard().getFireStation().getId())) {
            throw new ResourceNotFoundException(FIREFIGHTER_NOT_FOUND);
        }

        firefighterActionRoleRepository.save(
                new FirefighterActionRole(vehicleToCard, typeFunction, firefighter)
        );

        return firefighter;
    }

    // Metoda pomocnicza do pobierania lub tworzenia miejsca
    private Place getOrCreatePlace(City city, Street street, Firefighter createdBy) {
        if (street == null) {
            return placeRepository.findByCityAndStreetIsNull(city)
                    .orElseGet(() -> placeRepository.save(
                            new Place(city, null, createdBy)
                    ));
        }

        return placeRepository.findByCityAndStreet(city, street)
                .orElseGet(() -> placeRepository.save(
                        new Place(city, street, createdBy)
                ));
    }

    // Metoda do pobierania historii kart wyjazdu
    public List<DepartureCardHistoryResponse> getCardHistory(Long fireStationId, String login) {
    List<Card> cards = cardRepository.findByFireStationIdAndIsActiveTrueOrderByDepartureDateDescReturnTimeDescDepartureTimeDescDepartureNumberDesc(fireStationId);

    return cards.stream().map(card -> toHistoryResponse(card, login)).toList();
    }

    public List<DepartureCardHistoryResponse> getCardsToSign(Long fireStationId, String login) {
    List<Card> cards = cardRepository.findByFireStationIdAndIsActiveTrueAndSignedAtIsNullAndCommanderUserLoginOrderByDepartureDateDescDepartureTimeDesc(fireStationId, login);

    return cards.stream().map(card -> toHistoryResponse(card, login)).toList();
}

    private DepartureCardHistoryResponse toHistoryResponse(Card card, String login){

            String cityName = card.getPlace().getCity().getName();

            String streetName = card.getPlace().getStreet() != null
                    ? card.getPlace().getStreet().getName()
                    : null;

            String placeName = streetName != null
                    ? cityName + ", " + streetName
                    : cityName;

            String incidentName = card.getIncident().getName();

            String commanderName = card.getCommander().getUser().getName()
                    + " "
                    + card.getCommander().getUser().getLastName();

            String typeCardName = card.getTypeCard().getName();

            boolean signed = card.getSignedAt() != null;
            boolean canSign = !signed && login.equals(card.getCommander().getUser().getLogin());

            List<VehicleToCard> vehicleToCards = vehicleToCardRepository.findByCardId(card.getId());

             List<String> vehicles = vehicleToCards.stream()
                    .map(VehicleToCard::getGarage)
                    .map(Garage::getCarOperationalNumber)
                    .toList();

            return new DepartureCardHistoryResponse(
                    card.getId(),
                    card.getDepartureNumber(),
                    card.getDepartureDate(),
                    card.getReturnDate(),
                    card.getDepartureTime(),
                    card.getReturnTime(),
                    placeName,
                    incidentName,
                    commanderName,
                    typeCardName,
                    signed,
                    canSign,
                    card.getDurationHours(),
                    vehicles
            );
        
    }

    // Metoda do pobierania szczegółów karty wyjazdu
    public DepartureCardDetailsResponse getCardDetails(Long cardId, Long fireStationId, String login) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono karty wyjazdu."));

        if (!card.getFireStation().getId().equals(fireStationId)) {
            throw new ResourceNotFoundException("Nie znaleziono karty wyjazdu.");
        }

        City city = card.getPlace().getCity();
        Street street = card.getPlace().getStreet();
        Incident incident = card.getIncident();
        IncidentType incidentType = incident.getIncidentType();
        String cityName = card.getPlace().getCity().getName();

        String streetName = card.getPlace().getStreet() != null
                ? card.getPlace().getStreet().getName()
                : null;

        String commanderName = card.getCommander().getUser().getName()
                + " "
                + card.getCommander().getUser().getLastName();

        String typeCardName = card.getTypeCard().getName();

        Long typeCardId = card.getTypeCard().getId();

        String createdByName = card.getCreatedBy().getUser().getName()
                + " "
                + card.getCreatedBy().getUser().getLastName();
        
        boolean signed = card.getSignedAt() != null;
        
       
        boolean canSign = !signed && card.getCommander().getUser().getLogin().equals(login);

        List<VehicleCrewResponse> vehicleCrews = vehicleToCardRepository
                .findByCardId(card.getId())
                .stream()
                .map(vehicleToCard -> {
                    List<CrewMemberResponse> crew = firefighterActionRoleRepository
                            .findByVehicleToCardId(vehicleToCard.getId())
                            .stream()
                            .map(role -> new CrewMemberResponse(
                                    role.getFirefighter().getId(),
                                    role.getFirefighter().getUser().getName()
                                    + " "
                                    + role.getFirefighter().getUser().getLastName(),
                                    role.getTypeFunction().getName(),
                                    role.getFirefighter().getUser().getNick()
                            ))
                            .toList();

                    return new VehicleCrewResponse(
                            vehicleToCard.getId(),
                            vehicleToCard.getGarage().getId(),
                            vehicleToCard.getGarage().getCarOperationalNumber(),
                            crew,
                            vehicleToCard.getGarage().getPlaces()
                    );
                })
                .toList();

        return new DepartureCardDetailsResponse(
                card.getId(),
                card.getDepartureNumber(),
                card.getDepartureDate(),
                card.getReturnDate(),
                card.getDepartureTime(),
                card.getReturnTime(),
                city.getId(),
                cityName,
                street == null ? null : street.getId(),
                streetName,
                incidentType.getId(),
                incidentType.getName(),
                incident.getId(),
                incident.getName(),
                typeCardName,
                typeCardId,
                commanderName,
                card.getCommander().getId(),
                createdByName,
                vehicleCrews,
                card.getTrip(),
                card.getDurationHours(),
                signed,
                canSign

        );
    }
    
    // Metoda do tworzenia rewizji karty wyjazdu
    @Transactional
    public DepartureCardResponse createCardRevision(Long parentCardId, DepartureCardRequest request, String login, Long fireStationId) {

        validateDates(request);
        validateCrews(request);

        Card parentCard = cardRepository.findById(parentCardId)
                .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono karty wyjazdu."));
                
                if (!parentCard.getFireStation().getId().equals(fireStationId)) {
            throw new ResourceNotFoundException("Nie znaleziono karty wyjazdu.");
        }

        if (!parentCard.getIsActive()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ta karta została już poprawiona. Odśwież stronę i edytuj aktualną wersję.");
        }

        Set<Long> parentVehicleIds = vehicleToCardRepository.findByCardId(parentCard.getId())
                .stream()
                .map(vehicleToCard -> vehicleToCard.getGarage().getId())
                .collect(Collectors.toSet());

        Firefighter createdBy = firefighterRepository.findByUserLogin(login)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Nie znaleziono strażaka dla użytkownika: " + login
                ));

        City city = cityRepository.findById(request.getCityId())
                .orElseThrow(() -> new ResourceNotFoundException(CITY_NOT_FOUND));

        if(!city.getFireStation().getId().equals(fireStationId)){
                throw new ResourceNotFoundException(CITY_NOT_FOUND);
        }

        Street street = null;

        if (request.getStreetId() != null) {
            street = streetRepository.findById(request.getStreetId())
                    .orElseThrow(() -> new ResourceNotFoundException(STREET_NOT_FOUND));

            if (!street.getCity().getId().equals(city.getId())) {
                throw new ResourceNotFoundException(STREET_NOT_FOUND);
            }
        }

        Place place = getOrCreatePlace(city, street, createdBy);

        TypeCard typeCard = typeCardRepository.findById(request.getTypeCardId())
                .orElseThrow(() -> new ResourceNotFoundException(TYPE_CARD_NOT_FOUND));

        if (!typeCard.getFireStation().getId().equals(fireStationId)) {
            throw new ResourceNotFoundException(TYPE_CARD_NOT_FOUND);
        }

        Incident incident = incidentRepository.findById(request.getIncidentId())
                .orElseThrow(() -> new ResourceNotFoundException(INCIDENT_NOT_FOUND));

        if (!incident.getFireStation().getId().equals(fireStationId) || !incident.getIncidentType().getTypeCard().getId().equals(typeCard.getId())) {
            throw new ResourceNotFoundException(INCIDENT_NOT_FOUND);
        }

        if (request.getCrews() == null || request.getCrews().isEmpty()) {
            throw new ResourceNotFoundException("Nie wskazano obsady pojazdu.");
        }
        Long commanderId = request.getCardCommanderId();

        boolean isVehicleCommander = request.getCrews().stream()
                .anyMatch(crew -> commanderId.equals(crew.getCommanderId()));

        if (!isVehicleCommander) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Dowódca akcji musi być dowódcą jednego z pojazdów.");
        }

        Firefighter commander = firefighterRepository.findById(commanderId)
                .orElseThrow(() -> new ResourceNotFoundException(FIREFIGHTER_NOT_FOUND));

        

        Integer departureNumber = request.getDepartureNumber() != null
                ? request.getDepartureNumber()
                : parentCard.getDepartureNumber();

        int year = request.getDate().getYear();
        if (cardRepository.existsActiveNumberInYear(
                fireStationId,
                typeCard.getId(),
                departureNumber,
                LocalDate.of(year, 1, 1),
                LocalDate.of(year, 12, 31),
                parentCardId)) {
        throw new ResponseStatusException(HttpStatus.CONFLICT,
                "Karta z numerem " + departureNumber + " w roku " + year + " już istnieje");
        }

        EmailStatus emailStatus = emailStatusRepository.findByName("Nie wysłano")
                .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono statusu e-mail: Nie wysłano."));

        EmailSend emailSend = emailSendRepository.save(new EmailSend(emailStatus));

        parentCard.deactivate();
        cardRepository.save(parentCard);

        Card newCard = new Card(
                departureNumber,
                request.getDate(),
                request.getReturnDate(),
                request.getTimeDeparture(),
                request.getTimeArrival(),
                request.getDistance(),
                place,
                incident,
                emailSend,
                commander,
                typeCard,
                createdBy,
                parentCard.getFireStation(),
                parentCard.getId(),
                true
        );

        Card savedCard = cardRepository.save(newCard);

        saveCrews(request, savedCard, parentVehicleIds);

        return new DepartureCardResponse(savedCard.getId(), savedCard.getDepartureNumber(), "Rewizja karty wyjazdu została zapisana.");
    }

    private void validateDates(DepartureCardRequest request)
    {
        LocalDateTime departure = LocalDateTime.of(request.getDate(), request.getTimeDeparture());
        LocalDateTime returned = LocalDateTime.of(request.getReturnDate(), request.getTimeArrival());

        if(!returned.isAfter(departure))
        {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Powrót musi być później niż wyjazd");
        }

        LocalDate today = LocalDate.now(ZoneId.of("Europe/Warsaw"));
        if(request.getDate().isAfter(today))
        {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Data wyjazdu nie może być w przyszłości");
        }
    }

    private void validateCrews(DepartureCardRequest request) {
        Set<Long> everyoneOnCard = new HashSet<>();

        for (VehicleCrewRequest crew : request.getCrews()) {
            Set<Long> peopleInVehicle = new HashSet<>();

            if (crew.getDriverId() != null) {
                peopleInVehicle.add(crew.getDriverId());
            }

            if (crew.getCommanderId() != null) {
                peopleInVehicle.add(crew.getCommanderId());
            }

            if (crew.getFirefighterIds() != null) {
                for (Long firefighterId : crew.getFirefighterIds()) {
                    if (!peopleInVehicle.add(firefighterId)) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                                "Ta sama osoba nie może mieć kilku ról w jednym pojeździe.");
                    }
                }
            }

            for (Long personId : peopleInVehicle) {
                if (!everyoneOnCard.add(personId)) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "Ta sama osoba nie może być w kilku pojazdach.");
                }
            }
        }
    }

    private void validateDriver(Firefighter driver, Garage garage, LocalDate departureDate) {

        Long userId = driver.getUser().getId();

        if (!drivingLicenceRepository.hasValidLicence(userId, garage.getTypeOfDrivingLicence().getId(),
                departureDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Kierowca " + driver.getUser().getName() + " " + driver.getUser().getLastName()
                            + " nie ma ważnego prawa jazdy kat. " + garage.getTypeOfDrivingLicence().getName());
        }

        if (!licenceForEmergencyRepository.existsByUserIdAndObtainLessThanEqualAndRenewalGreaterThanEqual(
                userId, departureDate, departureDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Kierowca " + driver.getUser().getName() + " "
                    + driver.getUser().getLastName() + " nie ma ważnej wkładki w dniu wyjazdu.");
        }

    }

    public Map<Long, List<Long>> getEligibleDrivers(LocalDate date, FireStation fireStation) {
        List<Garage> vehicles = garageRepository.findByFireStationId(fireStation.getId());
        List<Firefighter> firefighters = firefighterRepository.findByFireStationIdAndUserActive(fireStation.getId(),
                true);

        Map<Long, List<Long>> result = new HashMap<>();

        for (Garage vehicle : vehicles) {
            List<Long> driverIds = new ArrayList<>();
            Long licenceTypeId = vehicle.getTypeOfDrivingLicence().getId();

            for (Firefighter firefighter : firefighters) {

                Long userId = firefighter.getUser().getId();
                boolean hasLicence = drivingLicenceRepository.hasValidLicence(userId, licenceTypeId, date);
                boolean hasEmergencyLicence = licenceForEmergencyRepository
                        .existsByUserIdAndObtainLessThanEqualAndRenewalGreaterThanEqual(userId, date, date);

                if (hasLicence && hasEmergencyLicence) {
                    driverIds.add(firefighter.getId());
                }
            }
            result.put(vehicle.getId(), driverIds);
        }

        return result;
    }

    public List<Long> getQualifiedCommanders(FireStation fireStation){
        return trainingRepository.findFirefighterIdsWithTraining(fireStation.getId(), COMMANDER_TRAINING_IDS);
    }

    @Transactional
    public void signCard(Long cardId, String login, Long fireStationId, String signature){
        Card card = cardRepository.findById(cardId)
        .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono karty wyjazdu."));

        if(!card.getFireStation().getId().equals(fireStationId)){
            throw new ResourceNotFoundException("Nie znaleziono karty wyjazdu.");
        }

        if(!card.getIsActive()){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ta karta została już poprawiona. Odśwież stronę i podpisz aktualną wersję.");
        }

        User commanderUser = card.getCommander().getUser();

        if(commanderUser == null || !commanderUser.getLogin().equals(login)){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Tylko dowódca akcji może podpisać kartę.");
        }

        if(card.getSignedAt() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Karta jest już podpisana.");
        }

        if(signature != null){
            commanderUser.setSignature(signature);
        }

        if(commanderUser.getSignature() == null){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Najpierw stwórz swój podpis.");
        }

        card.sign();
    }
}
