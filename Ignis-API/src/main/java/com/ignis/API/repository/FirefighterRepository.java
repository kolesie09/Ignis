package com.ignis.API.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ignis.API.entity.Firefighter;
import com.ignis.API.entity.FireStation;

public interface FirefighterRepository extends JpaRepository<Firefighter, Long> {

    Optional<Firefighter> findByUserLogin(String login);

    boolean existsByFireStationIdAndUserNick(Long fireStationId, String nick);

    List<Firefighter> findByFireStationIdAndUserActive(Long fireStationId, boolean active);

    List<Firefighter> findByUserActive(boolean active);

}
