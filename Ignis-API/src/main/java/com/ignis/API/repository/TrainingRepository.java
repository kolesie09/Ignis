package com.ignis.API.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ignis.API.entity.Training;

public interface TrainingRepository extends JpaRepository<Training, Long>{

    List<Training> findAllByUserIdOrderByDateTrainingDesc(Long userId);
    
    boolean existsByUserIdAndTrainingNameIdIn(Long userId, Collection<Long> trainingNameIds);

    boolean existsByUserIdAndTrainingNameIdAndDateNextTrainingIsNull(Long userId, Long trainingNameId);
}
