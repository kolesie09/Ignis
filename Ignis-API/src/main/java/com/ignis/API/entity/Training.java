package com.ignis.API.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;

@Getter
@Entity
@Table(name = "training")
public class Training {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name= "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "training_name_id", nullable = false)
    private TrainingName trainingName;

    @Column(name = "date_training", nullable = false)
    private LocalDate dateTraining;

    @Column(name = "date_next_training")
    private LocalDate dateNextTraining;

    @ManyToOne
    @JoinColumn(name = "created_by_id", nullable = false)
    private User createdBy;

    public Training(User user, TrainingName trainingName, LocalDate dateTraining, LocalDate dateNextTraining, User createdBy){
        this.user = user;
        this.trainingName = trainingName;
        this.dateTraining = dateTraining;
        this.dateNextTraining = dateNextTraining;
        this.createdBy = createdBy;
    }

    protected Training(){}
    
}
