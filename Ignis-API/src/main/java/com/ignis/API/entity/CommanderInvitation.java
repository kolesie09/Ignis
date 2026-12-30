package com.ignis.API.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity
@Getter
@Table(name = "commander_invitation")
public class CommanderInvitation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;
    
    @Column(name = "revoked", nullable = false)
    private boolean revoked;

    @Column(name = "token", nullable = false, unique = true)
    private String token;

    @ManyToOne
    @JoinColumn(name = "municipality_id", nullable = false)
    private Municipality municipality;

    @ManyToOne
    @JoinColumn(name = "used_by_id")
    private User usedBy;

    @Column(name = "used_at")
    private LocalDateTime usedAt;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    protected CommanderInvitation(){}

    public CommanderInvitation(LocalDateTime expiresAt, String token, Municipality municipality){
        this.expiresAt = expiresAt;
        this.revoked = false;
        this.token = token;
        this.municipality = municipality;
    }

    public void revoke() {
        this.revoked = true;
    }

    public void use(User user){
        this.usedBy = user;
        this.usedAt = LocalDateTime.now();
    }

    public void approve(){
        this.approvedAt = LocalDateTime.now();
    }
}
