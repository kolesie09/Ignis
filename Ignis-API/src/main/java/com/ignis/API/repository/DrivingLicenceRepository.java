package com.ignis.API.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ignis.API.entity.DrivingLicence;

public interface DrivingLicenceRepository extends JpaRepository<DrivingLicence, Long> {

    List<DrivingLicence> findAllByUserId(Long userId);

    @Query("""
            SELECT COUNT(dl) > 0 FROM DrivingLicence dl
            WHERE dl.user.id = :userId
              AND dl.typeOfDrivingLicence.id = :typeId
              AND (dl.obtain IS NULL OR dl.obtain <= :date)
              AND (dl.renewal IS NULL OR dl.renewal >= :date)
            """)
    boolean hasValidLicence(@Param("userId") Long userId,
            @Param("typeId") Long typeId,
            @Param("date") LocalDate date);
}
