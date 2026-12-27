package com.ignis.API.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import com.ignis.API.entity.Firefighter;

import jakarta.persistence.LockModeType;

public interface FirefighterRepository extends JpaRepository<Firefighter, Long> {

    Optional<Firefighter> findByUserLogin(String login);

    boolean existsByFireStationIdAndUserNick(Long fireStationId, String nick);

    List<Firefighter> findByFireStationIdAndUserActive(Long fireStationId, boolean active);

    Optional<Firefighter> findByResponseToken(String responseToken);
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Firefighter> findWithLockByResponseToken(String responseToken);

    
}
