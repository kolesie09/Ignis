package com.ignis.API.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ignis.API.entity.TypeCard;

public interface TypeCardRepository extends JpaRepository<TypeCard, Long> {

    List<TypeCard> findByFireStationIdOrderByIdAsc(Long fireStationId);
}
