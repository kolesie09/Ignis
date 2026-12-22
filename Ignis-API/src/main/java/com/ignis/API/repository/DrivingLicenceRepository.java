package com.ignis.API.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ignis.API.entity.DrivingLicence;

public interface DrivingLicenceRepository extends JpaRepository<DrivingLicence, Long> {

    List<DrivingLicence> findAllByUserId(Long userId);

    boolean existsByUserIdAndTypeOfDrivingLicenceId(Long userId, Long typeOfDrivinglicenceId);

}
