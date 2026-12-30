package com.agrilink.agriculturalmanagementservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.UUID;

@Schema(description = "Données requises pour créer ou modifier une offre commerciale")
public record OffreCreationDTO(

        @Schema(description = "Identifiant UUID du produit", example = "22222222-2222-2222-2222-222222222222", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Le produit est obligatoire")
        UUID produitId,

        @Schema(description = "Identifiant UUID de l'agriculteur", example = "11111111-1111-1111-1111-111111111111", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "L'identifiant de l'agriculteur est obligatoire")
        UUID agriculteurId,

        @Schema(description = "Prix unitaire (> 0)", example = "4.50", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Le prix est obligatoire")
        @DecimalMin(value = "0.01",
                message = "Le prix doit être supérieur à zéro")
        Double prix,

        @Schema(description = "Quantité proposée (> 0)", example = "100.0", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "La quantité est obligatoire")
        @DecimalMin(value = "0.01",
                message = "La quantité doit être supérieure à zéro")
        Double quantite,

        @Schema(description = "Date de disponibilité (aujourd'hui ou future)", example = "2026-12-31", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "La date de disponibilité est obligatoire")
        @FutureOrPresent(message =
                "La date de disponibilité doit être aujourd'hui ou dans le futur")
        LocalDate dateDisponibilite

) {}