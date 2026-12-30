package com.agrilink.agriculturalmanagementservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Notification de certification reçue pour une récolte")
public record NotificationCertificationDTO(
        @Schema(description = "Identifiant unique de la notification")
        UUID id,
        @Schema(description = "Identifiant UUID de la récolte concernée")
        UUID recolteId,
        @Schema(description = "Identifiant UUID de l'agriculteur")
        UUID agriculteurId,
        @Schema(description = "Nom de la certification", example = "Agriculture Biologique")
        String nomCertification,
        @Schema(description = "Numéro de certification", example = "CERT-2026-001")
        String numeroCertification,
        @Schema(description = "Message de notification")
        String message,
        @Schema(description = "Indique si la notification a été lue", example = "false")
        boolean lue,
        @Schema(description = "Date et heure de réception")
        LocalDateTime recueLe
) {}
