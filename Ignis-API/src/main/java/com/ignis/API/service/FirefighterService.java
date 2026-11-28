package com.ignis.API.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.ignis.API.dto.response.FirefighterResponse;
import com.ignis.API.entity.Firefighter;
import com.ignis.API.entity.FirefighterStatus;
import com.ignis.API.entity.Role;
import com.ignis.API.entity.User;
import com.ignis.API.exception.ResourceNotFoundException;
import com.ignis.API.repository.FireStationRepository;
import com.ignis.API.repository.FirefighterRepository;
import com.ignis.API.repository.FirefighterStatusRepository;
import com.ignis.API.repository.RoleRepository;
import com.ignis.API.repository.UserRepository;

@Service
public class FirefighterService {

    private final FirefighterRepository firefighterRepository;
    private final FireStationRepository fireStationRepository;
    private final FirefighterStatusRepository firefighterStatusRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;

    public FirefighterService(FirefighterRepository firefighterRepository, FireStationRepository fireStationRepository, FirefighterStatusRepository firefighterStatusRepository, RoleRepository roleRepository, UserRepository userRepository) {
        this.firefighterRepository = firefighterRepository;
        this.fireStationRepository = fireStationRepository;
        this.firefighterStatusRepository = firefighterStatusRepository;
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
    }

    private FirefighterResponse mapToResponse(Firefighter firefighter) {
        User user = firefighter.getUser();

        List<String> roles = user.getRoles()
                .stream()
                .map(Role::getName)
                .toList();

        String nick = buildNick(user, firefighter.getId());

        return new FirefighterResponse(
                firefighter.getId(),
                user.getLogin(),
                user.getName(),
                user.getLastName(),
                user.getEmail(),
                firefighter.getFirefighterStatus().getName(),
                firefighter.getFireStation().getName(),
                roles,
                nick
        );
    }
// Metoda pomocnicza do budowania nicku strażaka

    private String buildNick(User user, Long firefighterId) {
        if (user == null) {
            return "Strażak " + firefighterId;
        }

        if (user.getNick() != null && !user.getNick().isBlank()) {
            return user.getNick();
        }

        String firstName = user.getName() == null ? "" : user.getName();
        String lastName = user.getLastName() == null ? "" : user.getLastName();

        if (!firstName.isBlank() && !lastName.isBlank()) {
            return lastName + " " + firstName.charAt(0);
        }

        String fullName = (firstName + " " + lastName).trim();

        if (!fullName.isBlank()) {
            return fullName;
        }

        return "Strażak " + firefighterId;
    }

    // Metoda do pobierania wszystkich strażaków
    public List<FirefighterResponse> getAllFirefighters() {
        return firefighterRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Metoda do pobierania strażaka po ID
    public FirefighterResponse getFirefighterById(String login, Long id, boolean isSuperAdmin) {
        Firefighter firefighter = firefighterRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono strażaka"));

        if (!isSuperAdmin) {
            Firefighter adminFirefighter = firefighterRepository.findByUserLogin(login)
                    .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono strażaka dla użytkownika: " + login));

            Long adminStation = adminFirefighter.getFireStation().getId();
            if (!firefighter.getFireStation().getId().equals(adminStation)) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono strażaka");
            }
        }

        return mapToResponse(firefighter);
    }

    // Metoda do pobierania strażaka na podstawie loginu użytkownika
    public FirefighterResponse getCurrentFirefighter(String login) {
        Firefighter firefighter = firefighterRepository.findByUserLogin(login)
                .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono strażaka dla użytkownika: " + login));

        return mapToResponse(firefighter);
    }

    public List<FirefighterResponse> getFirefighters(String login, boolean active, boolean isSuperAdmin) {

        List<Firefighter> firefighters;

        if (isSuperAdmin) {
            firefighters = firefighterRepository.findByUserActive(active);
        } else {
            Firefighter currentFirefighter = firefighterRepository.findByUserLogin(login)
                    .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono strażaka dla użytkownika: " + login));

            firefighters = firefighterRepository.findByFireStationIdAndUserActive(
                    currentFirefighter.getFireStation().getId(), active);
        }

        return firefighters.stream()
                .map(this::mapToResponse)
                .toList();

    }

    @Transactional
    public void approveFirefighter(Long firefighterId, Long statusId, String adminLogin, boolean isSuperAdmin) {

        Firefighter candidatFirefighter = firefighterRepository.findById(firefighterId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono kandydata"));

        if (!isSuperAdmin) {
            Firefighter adminFirefighter = firefighterRepository.findByUserLogin(adminLogin)
                    .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono strażaka dla użytkownika: " + adminLogin));

            Long adminStation = adminFirefighter.getFireStation().getId();
            if (!candidatFirefighter.getFireStation().getId().equals(adminStation)) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono kandydata");
            }
        }

        if (candidatFirefighter.getUser().isActive()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Strażak jest już aktywny");
        }

        candidatFirefighter.getUser().activate();

        FirefighterStatus firefighterStatus = firefighterStatusRepository.findById(statusId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nie znaleziono statusu"));

        candidatFirefighter.changeStatus(firefighterStatus);

    }

    @Transactional
    public void rejectFirefighter(Long firefighterId, String adminLogin, boolean isSuperAdmin) {
        Firefighter candidatFirefighter = firefighterRepository.findById(firefighterId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono kandydata"));
        if (!isSuperAdmin) {
            Firefighter adminFirefighter = firefighterRepository.findByUserLogin(adminLogin)
                    .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono strażaka dla użytkownika: " + adminLogin));

            Long adminStation = adminFirefighter.getFireStation().getId();
            if (!candidatFirefighter.getFireStation().getId().equals(adminStation)) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono kandydata");
            }
        }

        if (candidatFirefighter.getUser().isActive()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Strażak jest już aktywny");
        }

        User candidatUser = candidatFirefighter.getUser();

        firefighterRepository.delete(candidatFirefighter);
        userRepository.delete(candidatUser);

    }

    @Transactional
    public void grantAdmin(Long firefighterId) {
        Firefighter firefighter = firefighterRepository.findById(firefighterId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono strażaka"));
        Role role = roleRepository.findByName("ROLE_ADMIN")
                .orElseThrow(() -> new IllegalStateException("Nie znaleziono roli"));

        if (!firefighter.getUser().isActive()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Kandydat nie może być adminem");
        }

        firefighter.getUser().getRoles().add(role);

    }

    @Transactional
    public void revokeAdmin(Long firefighterId) {
        Firefighter firefighter = firefighterRepository.findById(firefighterId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono strażaka"));
        Role role = roleRepository.findByName("ROLE_ADMIN")
                .orElseThrow(() -> new IllegalStateException("Nie znaleziono roli"));

        firefighter.getUser().getRoles().remove(role);
    }

}
