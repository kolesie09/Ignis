package com.ignis.API.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ignis.API.entity.DepartureResponse;

public interface DepartureResponseRepository extends JpaRepository<DepartureResponse, Long>{

    Optional<DepartureResponse> findFirstByFirefighterIdAndCancelledAtIsNullAndRespondedAtAfterOrderByRespondedAtDesc(Long firefighterId, LocalDateTime since);
    
    List<DepartureResponse> findByFirefighterFireStationIdAndCancelledAtIsNullAndRespondedAtAfterOrderByRespondedAtAsc(Long fireStationId, LocalDateTime since);
}
