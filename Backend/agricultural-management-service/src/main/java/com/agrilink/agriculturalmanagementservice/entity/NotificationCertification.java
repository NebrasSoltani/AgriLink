package com.agrilink.agriculturalmanagementservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "notifications_certifications")
public class NotificationCertification {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "recolte_id")
    private UUID recolteId;

    @Column(name = "agriculteur_id")
    private UUID agriculteurId;

    @Column(name = "nom_certification", length = 255)
    private String nomCertification;

    @Column(name = "numero_certification", length = 255)
    private String numeroCertification;

    @Column(nullable = false, length = 1000)
    private String message;

    @Column(nullable = false)
    private boolean lue = false;

    @Column(name = "recue_le", nullable = false)
    private LocalDateTime recueLe;

    protected NotificationCertification() {
    }

    public NotificationCertification(
            UUID recolteId,
            UUID agriculteurId,
            String nomCertification,
            String numeroCertification,
            String message
    ) {
        this.recolteId = recolteId;
        this.agriculteurId = agriculteurId;
        this.nomCertification = nomCertification;
        this.numeroCertification = numeroCertification;
        this.message = message;
        this.lue = false;
        this.recueLe = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getRecolteId() {
        return recolteId;
    }

    public UUID getAgriculteurId() {
        return agriculteurId;
    }

    public String getNomCertification() {
        return nomCertification;
    }

    public String getNumeroCertification() {
        return numeroCertification;
    }

    public String getMessage() {
        return message;
    }

    public boolean isLue() {
        return lue;
    }

    public void marquerCommeLue() {
        this.lue = true;
    }

    public LocalDateTime getRecueLe() {
        return recueLe;
    }
}
