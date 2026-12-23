package com.ignis.API.repository;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ignis.API.entity.TrainingName;

public interface TrainingNameRepository extends JpaRepository<TrainingName, Long> {

    List<TrainingName> findAllByOrderByNameAsc();

    boolean existsByNameIgnoreCase(String name);
    
}
