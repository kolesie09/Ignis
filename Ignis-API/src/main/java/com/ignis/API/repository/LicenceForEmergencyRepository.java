package com.ignis.API.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ignis.API.entity.LicenceForEmergency;

public interface LicenceForEmergencyRepository extends JpaRepository<LicenceForEmergency, Long> {

    List<LicenceForEmergency> findAllByUserId(Long userId);

    boolean existsByUserIdAndObtainLessThanEqualAndRenewalGreaterThanEqual(
            Long userId, LocalDate obtainDate, LocalDate renewalDate);
}
