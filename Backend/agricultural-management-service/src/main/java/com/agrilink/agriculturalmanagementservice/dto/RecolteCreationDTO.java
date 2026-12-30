package com.agrilink.agriculturalmanagementservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.UUID;

@Schema(description = "Données requises pour déclarer ou modifier une récolte")
public record RecolteCreationDTO(

        @Schema(description = "Identifiant UUID du produit", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Le produit est obligatoire")
        UUID produitId,

        @Schema(description = "Identifiant UUID de l'agriculteur", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "L'identifiant de l'agriculteur est obligatoire")
        UUID agriculteurId,

        @Schema(description = "Quantité totale récoltée (> 0)", example = "250.0", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "La quantité totale est obligatoire")
        @DecimalMin(value = "0.01",
                message = "La quantité doit être supérieure à zéro")
        Double quantiteTotale,

        @Schema(description = "Date de récolte (passée ou présente)", example = "2026-12-28", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "La date de récolte est obligatoire")
        @PastOrPresent(message = "La date de récolte ne peut pas être dans le futur")
        LocalDate dateRecolte,

        @Schema(description = "Date de disponibilité (>= dateRecolte)", example = "2026-12-30", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "La date de disponibilité est obligatoire")
        LocalDate dateDisponibilite,

        @Schema(description = "Description ou notes (max 500 caractères)", example = "Récolte matinale de première qualité")
        @Size(max = 500,
                message = "La description ne doit pas dépasser 500 caractères")
        String description

) {

    @AssertTrue(message =
            "La date de disponibilité doit être postérieure ou égale à la date de récolte")
    public boolean isDateDisponibiliteValide() {

        return dateRecolte == null
                || dateDisponibilite == null
                || !dateDisponibilite.isBefore(dateRecolte);
    }
}