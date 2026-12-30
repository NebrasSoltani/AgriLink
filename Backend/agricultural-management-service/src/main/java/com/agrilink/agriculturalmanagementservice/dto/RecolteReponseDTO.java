package com.agrilink.agriculturalmanagementservice.dto;

import com.agrilink.agriculturalmanagementservice.enums.StatutRecolte;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.UUID;

@Schema(description = "Représentation d'une récolte agricole")
public record RecolteReponseDTO(
        @Schema(description = "Identifiant unique de la récolte")
        UUID id,
        @Schema(description = "Identifiant UUID du produit associé")
        UUID produitId,
        @Schema(description = "Identifiant UUID de l'agriculteur")
        UUID agriculteurId,
        @Schema(description = "Quantité totale déclarée", example = "250.0")
        Double quantiteTotale,
        @Schema(description = "Quantité restante disponible", example = "200.0")
        Double quantiteDisponible,
        @Schema(description = "Quantité reçue par la coopérative", example = "50.0")
        Double quantiteRecue,
        @Schema(description = "Date de récolte", example = "2026-12-28")
        LocalDate dateRecolte,
        @Schema(description = "Date de disponibilité", example = "2026-12-30")
        LocalDate dateDisponibilite,
        @Schema(description = "Description de la récolte")
        String description,
        @Schema(description = "Statut de la récolte")
        StatutRecolte statut
) {}