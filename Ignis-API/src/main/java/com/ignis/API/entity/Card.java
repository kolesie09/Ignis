package com.ignis.API.entity;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
@Getter 
@Entity
@Table(name = "card")
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "departure_number", nullable = false)
    private Integer departureNumber;

    @Column(name = "departure_date", nullable = false)
    private LocalDate departureDate;

    @Column(name = "return_date", nullable = false)
    private LocalDate returnDate;

    @Column(name = "hour_departure", nullable = false)
    private LocalTime departureTime;

    @Column(name = "hour_return", nullable = false)
    private LocalTime returnTime;

    @Column(name = "trip", nullable = false)
    private Integer trip;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "place_id", nullable = false)
    private Place place;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "incident_id", nullable = false)
    private Incident incident;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "email_send_id", nullable = false)
    private EmailSend emailSend;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "commander_id", nullable = false)
    private Firefighter commander;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "type_card_id", nullable = false)
    private TypeCard typeCard;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "created_by_id", nullable = false)
    private Firefighter createdBy;

    @ManyToOne
    @JoinColumn(name = "fire_station_id", nullable = false)
    private FireStation fireStation;

    @Column(name = "parent_card_id")
    private Long parentCardId;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "signed_at")
    private LocalDateTime signedAt;

    public Card() {
    }

    public Card(
            Integer departureNumber,
            LocalDate departureDate,
            LocalDate returnDate,
            LocalTime departureTime,
            LocalTime returnTime,
            Integer trip,
            Place place,
            Incident incident,
            EmailSend emailSend,
            Firefighter commander,
            TypeCard typeCard,
            Firefighter createdBy,
            FireStation fireStation,
            Long parentCardId,
            Boolean isActive
            
    ) {
        this.departureNumber = departureNumber;
        this.departureDate = departureDate;
        this.returnDate = returnDate;
        this.departureTime = departureTime;
        this.returnTime = returnTime;
        this.trip = trip;
        this.place = place;
        this.incident = incident;
        this.emailSend = emailSend;
        this.commander = commander;
        this.typeCard = typeCard;
        this.createdBy = createdBy;
        this.fireStation = fireStation;
        this.parentCardId = parentCardId;
        this.isActive = isActive;
        
    }

    

    public void deactivate() {
        this.isActive = false;
    }

    public void sign(){
        this.signedAt = LocalDateTime.now();
    }

    public long getDurationHours(){

        LocalDateTime start = LocalDateTime.of(departureDate,departureTime);
        LocalDateTime end = LocalDateTime.of(returnDate, returnTime);

        long minutes = Duration.between(start, end).toMinutes();

        return (minutes + 59) / 60;
    }



}
