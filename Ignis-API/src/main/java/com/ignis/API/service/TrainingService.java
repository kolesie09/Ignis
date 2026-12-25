package com.ignis.API.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.ignis.API.dto.request.TrainingRequest;
import com.ignis.API.dto.response.TrainingResponse;
import com.ignis.API.entity.FireStation;
import com.ignis.API.entity.Firefighter;
import com.ignis.API.entity.Training;
import com.ignis.API.entity.TrainingName;
import com.ignis.API.entity.User;
import com.ignis.API.exception.DuplicateResourceException;
import com.ignis.API.exception.ResourceNotFoundException;
import com.ignis.API.repository.FirefighterRepository;
import com.ignis.API.repository.TrainingNameRepository;
import com.ignis.API.repository.TrainingRepository;
import com.ignis.API.repository.UserRepository;

@Service
public class TrainingService {

    private final FirefighterRepository firefighterRepository;
    private final TrainingRepository trainingRepository;
    private final TrainingNameRepository trainingNameRepository;
    private final UserRepository userRepository;

    private static final String TRAINING_NOT_FOUND = "Nie znaleziono szkolenia.";
    private static final String TRAINING_NAME_NOT_FOUND = "Nie znaleziono rodzaju szkolenia.";

    public TrainingService(FirefighterRepository firefighterRepository, TrainingRepository trainingRepository, TrainingNameRepository trainingNameRepository, UserRepository userRepository){
        this.firefighterRepository = firefighterRepository;
        this.trainingRepository = trainingRepository;
        this.trainingNameRepository = trainingNameRepository;
        this.userRepository = userRepository;
    }

    private Firefighter findFirefighterInStation(Long firefighterId, FireStation fireStation, boolean isSuperAdmin)
    {

        

        Firefighter firefighter = firefighterRepository.findById(firefighterId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono strażaka"));

        if (!isSuperAdmin && !firefighter.getFireStation().getId().equals(fireStation.getId())) {
            throw new ResourceNotFoundException("Nie znaleziono strażaka");
        }

        return firefighter;

    }

    public List<TrainingResponse> getTrainings(Long firefighterId, FireStation fireStation, boolean isSuperAdmin){
        Firefighter firefighter = findFirefighterInStation(firefighterId, fireStation, isSuperAdmin);

        return trainingRepository.findAllByUserIdOrderByDateTrainingDesc(
            firefighter.getUser().getId()).stream()
            .map(t -> new TrainingResponse(
                t.getId(), 
                t.getTrainingName().getId(),
                t.getTrainingName().getName(), 
                t.getDateTraining(), 
                t.getDateNextTraining()))
            .toList();
    }

    @Transactional
    public void addTraining(Long firefighterId, TrainingRequest request, FireStation fireStation, String login, boolean isSuperAdmin){
        Firefighter firefighter = findFirefighterInStation(firefighterId, fireStation, isSuperAdmin);

        User createdBy = userRepository.findByLogin(login)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono użytkownika"));

        TrainingName trainingName = trainingNameRepository.findById(request.trainingNameId())
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,TRAINING_NAME_NOT_FOUND));

        if(trainingRepository.existsByUserIdAndTrainingNameIdAndDateNextTrainingIsNull(firefighter.getUser().getId(), trainingName.getId())){
            throw new DuplicateResourceException("To szkolenie jest już wpisane i nie wygasa.");
        }

        if(request.dateNextTraining() != null && !request.dateNextTraining().isAfter(request.dateTraining())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Data ważności musi być później niż data ukończenia szkolenia");
        }

        trainingRepository.save(new Training(firefighter.getUser(), trainingName, request.dateTraining(), request.dateNextTraining(), createdBy));
    }

    @Transactional
    public void deleteTraining(Long firefighterId, Long trainingId, FireStation fireStation, boolean isSuperAdmin){
        Firefighter firefighter = findFirefighterInStation(firefighterId, fireStation, isSuperAdmin);

        Training training = trainingRepository.findById(trainingId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, TRAINING_NOT_FOUND));

        if(!firefighter.getUser().getId().equals(training.getUser().getId())){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, TRAINING_NOT_FOUND);
        }

        trainingRepository.delete(training);
    } 
    
}
