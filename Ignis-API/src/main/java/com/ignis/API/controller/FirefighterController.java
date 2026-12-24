package com.ignis.API.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ignis.API.dto.request.ApproveFirefighterRequest;
import com.ignis.API.dto.request.DrivingLicencesRequest;
import com.ignis.API.dto.request.LicenceForEmergencyRequest;
import com.ignis.API.dto.request.TrainingRequest;
import com.ignis.API.dto.response.DrivingLicenceResponse;
import com.ignis.API.dto.response.FirefighterResponse;
import com.ignis.API.dto.response.LicenceForEmergencyResponse;
import com.ignis.API.dto.response.TrainingResponse;
import com.ignis.API.entity.FireStation;
import com.ignis.API.security.SecurityUtils;
import com.ignis.API.service.FireStationService;
import com.ignis.API.service.FirefighterService;
import com.ignis.API.service.LicenceService;
import com.ignis.API.service.TrainingService;

import jakarta.validation.Valid;





@RestController
@RequestMapping("/api/firefighters")
public class FirefighterController {

    private final FirefighterService firefighterService;
    private final FireStationService fireStationService;
    private final LicenceService licenceService;
    private final TrainingService trainingService;
    

    public FirefighterController(FirefighterService firefighterService, FireStationService fireStationService, LicenceService licenceService, TrainingService trainingService) {
        this.firefighterService = firefighterService;
        this.fireStationService = fireStationService;
        this.licenceService = licenceService;
        this.trainingService = trainingService;
    }

    @GetMapping
    public ResponseEntity<List<FirefighterResponse>> getAllFirefighters(
            @RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId,
            Authentication authentication) {
        FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);
        return ResponseEntity.ok(firefighterService.getFirefighters(fireStation, true));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FirefighterResponse> getFirefighterById(@PathVariable Long id, Authentication authentication) {
        boolean isSuperAdmin = SecurityUtils.isSuperAdmin(authentication);
        return ResponseEntity.ok(firefighterService.getFirefighterById(authentication.getName(), id, isSuperAdmin));
    }

    @GetMapping("/me")
    public ResponseEntity<FirefighterResponse> getCurrentFirefighter(Authentication authentication) {
        String login = authentication.getName();
        return ResponseEntity.ok(firefighterService.getCurrentFirefighter(login));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<FirefighterResponse>> getPendingFirefighters(
            @RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId,
            Authentication authentication) {
        FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);
        return ResponseEntity.ok(firefighterService.getFirefighters(fireStation, false));
    }

    @PatchMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> patchApproveCandidat(@PathVariable Long id, @Valid @RequestBody ApproveFirefighterRequest request, Authentication authentication) {
        Long statusId = request.firefighterStatusId();
        boolean isSuperAdmin = SecurityUtils.isSuperAdmin(authentication);
        firefighterService.approveFirefighter(id, statusId, authentication.getName(), isSuperAdmin);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> patchRejectCandidat(@PathVariable Long id, Authentication authentication) {
        boolean isSuperAdmin = SecurityUtils.isSuperAdmin(authentication);
        firefighterService.rejectFirefighter(id, authentication.getName(), isSuperAdmin);

        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/admin")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> putAdmin(@PathVariable Long id) {

        firefighterService.grantAdmin(id);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/admin")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteAdmin(@PathVariable Long id) {

        firefighterService.revokeAdmin(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/driving-licences")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<DrivingLicenceResponse>> getDrivingLicence(@PathVariable Long id, @RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId, Authentication authentication) {
        boolean isSuperAdmin = SecurityUtils.isSuperAdmin(authentication);
        FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);

        List<DrivingLicenceResponse> drivingLicence = licenceService.getDrivingLicences(id, fireStation, isSuperAdmin);
        return ResponseEntity.ok(drivingLicence);
    }

    @GetMapping("/{id}/licences-for-emergency")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<LicenceForEmergencyResponse>> getLicencesForEmergency(@PathVariable Long id, @RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId, Authentication authentication) {
        boolean isSuperAdmin = SecurityUtils.isSuperAdmin(authentication);
        FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);
        
        List<LicenceForEmergencyResponse> licenceForEmergency = licenceService.getLicencesForEmergency(id, fireStation, isSuperAdmin);



        return ResponseEntity.ok(licenceForEmergency);
    }

    @PutMapping("/{id}/driving-licences")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> putDrivingLicences(@PathVariable Long id,@Valid @RequestBody DrivingLicencesRequest request,@RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId, Authentication authentication ) {
      boolean isSuperAdmin = SecurityUtils.isSuperAdmin(authentication);
        FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);

      licenceService.updateDrivingLicences(id, request.typeIds(), fireStation, authentication.getName(), isSuperAdmin);

      return ResponseEntity.noContent().build();
    }
    

    @PostMapping("/{id}/licences-for-emergency")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> postLicencesForEmergency(@PathVariable Long id, @Valid @RequestBody LicenceForEmergencyRequest request, @RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId, Authentication authentication) {
        boolean isSuperAdmin = SecurityUtils.isSuperAdmin(authentication);
        FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);

        licenceService.addLicenceForEmergency(id, request, fireStation, authentication.getName(), isSuperAdmin);
        
        return ResponseEntity.noContent().build();
    }
    
    @DeleteMapping("/{id}/licences-for-emergency/{licenceId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteLicencesForEmergency(@PathVariable Long id, @PathVariable Long licenceId, @RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId, Authentication authentication )
    {
        boolean isSuperAdmin = SecurityUtils.isSuperAdmin(authentication);
        FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);

        licenceService.deleteLicenceForEmergency(id, licenceId, fireStation, isSuperAdmin);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/{id}/trainings")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<TrainingResponse>> getTrainings(@PathVariable Long id, @RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId, Authentication authentication) {
        boolean isSuperAdmin = SecurityUtils.isSuperAdmin(authentication);
        FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);

        List<TrainingResponse> trainings = trainingService.getTrainings(id, fireStation, isSuperAdmin);
        
        
        return  ResponseEntity.ok(trainings);
    }

    @PostMapping("/{id}/trainings")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> postTraining(@PathVariable Long id, @Valid @RequestBody TrainingRequest request, @RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId, Authentication authentication) {
        boolean isSuperAdmin = SecurityUtils.isSuperAdmin(authentication);
        FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);

        trainingService.addTraining(id, request, fireStation, authentication.getName(), isSuperAdmin);
        
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/trainings/{trainingId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteTraining(@PathVariable Long id, @PathVariable Long trainingId, @RequestHeader(value = "X-Fire-Station-Id", required = false) Long fireStationId, Authentication authentication){
        boolean isSuperAdmin = SecurityUtils.isSuperAdmin(authentication);
        FireStation fireStation = fireStationService.resolveFireStation(authentication, fireStationId);

        trainingService.deleteTraining(id, trainingId, fireStation, isSuperAdmin);
        return ResponseEntity.noContent().build();
    }
    
}
