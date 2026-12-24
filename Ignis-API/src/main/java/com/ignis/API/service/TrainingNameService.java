package com.ignis.API.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ignis.API.dto.request.TrainingNameRequest;
import com.ignis.API.dto.response.DictionaryResponse;
import com.ignis.API.entity.TrainingName;
import com.ignis.API.exception.DuplicateResourceException;
import com.ignis.API.repository.FirefighterRepository;
import com.ignis.API.repository.TrainingNameRepository;

@Service
public class TrainingNameService {
    
    
    private final TrainingNameRepository trainingNameRepository;

    public TrainingNameService(TrainingNameRepository trainingNameRepository, FirefighterRepository firefighterRepository){
        this.trainingNameRepository = trainingNameRepository;
       
    }

    

    public List<DictionaryResponse> getTrainingNames(){
        return trainingNameRepository.findAllByOrderByNameAsc().stream().map(t -> new DictionaryResponse(t.getId(), t.getName())).toList();
    }

    @Transactional
    public DictionaryResponse addTrainingName(TrainingNameRequest request){
       

        String name = request.name().trim();

        if(trainingNameRepository.existsByNameIgnoreCase(name)){
            throw new DuplicateResourceException("Takie szkolenie już istnieje.");
        }

        TrainingName saved = trainingNameRepository.save(new TrainingName(name));

        return new DictionaryResponse(saved.getId(), saved.getName());
    }
}
