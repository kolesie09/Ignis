package com.ignis.API.repository;

import com.ignis.API.entity.Municipality;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MunicipalityRepository extends JpaRepository<Municipality, Long> {

    boolean existsByNameIgnoreCase(String name);

}
