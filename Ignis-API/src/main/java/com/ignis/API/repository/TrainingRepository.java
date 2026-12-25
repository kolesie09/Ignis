package com.ignis.API.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ignis.API.entity.Training;

public interface TrainingRepository extends JpaRepository<Training, Long>{

    List<Training> findAllByUserIdOrderByDateTrainingDesc(Long userId);
    
    boolean existsByUserIdAndTrainingNameIdIn(Long userId, Collection<Long> trainingNameIds);

    boolean existsByUserIdAndTrainingNameIdAndDateNextTrainingIsNull(Long userId, Long trainingNameId);

    @Query("""
        SELECT DISTINCT f.id
        FROM Firefighter f, Training t
        WHERE t.user = f.user
        AND f.fireStation.id = :fireStationId
        AND t.trainingName.id IN :trainingNameIds
        """)
    List<Long> findFirefighterIdsWithTraining(@Param("fireStationId") Long fireStationId, @Param("trainingNameIds") Collection<Long> trainingNameIds);
}
