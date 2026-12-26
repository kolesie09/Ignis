package com.ignis.API.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ignis.API.entity.Card;

public interface CardRepository extends JpaRepository<Card, Long> {

    List<Card> findByFireStationIdAndIsActiveTrueOrderByDepartureDateDescReturnTimeDescDepartureTimeDescDepartureNumberDesc(
            Long fireStationId);

    @Query("""
            SELECT COUNT(c) > 0 FROM Card c
            WHERE c.fireStation.id = :fireStationId
              AND c.typeCard.id = :typeCardId
              AND c.departureNumber = :departureNumber
              AND c.departureDate BETWEEN :yearStart AND :yearEnd
              AND c.isActive = true
              AND (:excludeCardId IS NULL OR c.id <> :excludeCardId)
            """)
    boolean existsActiveNumberInYear(
            @Param("fireStationId") Long fireStationId,
            @Param("typeCardId") Long typeCardId,
            @Param("departureNumber") Integer departureNumber,
            @Param("yearStart") LocalDate yearStart,
            @Param("yearEnd") LocalDate yearEnd,
            @Param("excludeCardId") Long excludeCardId);

    @Query("""
            SELECT COALESCE(MAX(c.departureNumber), 0) FROM Card c
            WHERE c.fireStation.id = :fireStationId
              AND c.typeCard.id = :typeCardId
              AND c.departureDate BETWEEN :yearStart AND :yearEnd
              AND c.isActive = true
            """)
    Integer findMaxNumberInYear(
            @Param("fireStationId") Long fireStationId,
            @Param("typeCardId") Long typeCardId,
            @Param("yearStart") LocalDate yearStart,
            @Param("yearEnd") LocalDate yearEnd);

    List<Card> findByFireStationIdAndIsActiveTrueAndSignedAtIsNullAndCommanderUserLoginOrderByDepartureDateDescDepartureTimeDesc(
        Long fireStationId, String login);
}
