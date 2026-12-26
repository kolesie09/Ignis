package com.ignis.API.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
@Getter
@Entity
@Table(name = "firefighter")
public class Firefighter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "firefighter_status_id", nullable = false)
    private FirefighterStatus firefighterStatus;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fire_station_id", nullable = false)
    private FireStation fireStation;

    @Column(name = "response_token", unique = true, length = 64)
    private String responseToken;

    protected Firefighter() {
    }

    public Firefighter(
            User user,
            FirefighterStatus firefighterStatus,
            FireStation fireStation
            
    ) {
        this.user = user;
        this.firefighterStatus = firefighterStatus;
        this.fireStation = fireStation;
        
    }

    
    public void changeStatus(FirefighterStatus firefighterStatus) {
        this.firefighterStatus = firefighterStatus;
    }

    public void changeResponseToken(String responseToken) {
        this.responseToken = responseToken;
    }
}
