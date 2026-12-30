package com.agrilink.agriculturalmanagementservice.dto;

import com.agrilink.agriculturalmanagementservice.enums.StatutOffre;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Représentation d'une offre commerciale")
public record OffreReponseDTO(
        @Schema(description = "Identifiant unique de l'offre")
        UUID id,
        @Schema(description = "Identifiant UUID du produit associé")
        UUID produitId,
        @Schema(description = "Identifiant UUID de l'agriculteur")
        UUID agriculteurId,
        @Schema(description = "Prix unitaire", example = "4.50")
        Double prix,
        @Schema(description = "Quantité proposée", example = "100.0")
        Double quantite,
        @Schema(description = "Date de disponibilité", example = "2026-12-31")
        LocalDate dateDisponibilite,
        @Schema(description = "Statut de l'offre", example = "PUBLIEE")
        StatutOffre statut,
        @Schema(description = "Date et heure de publication")
        LocalDateTime datePublication
) {}
