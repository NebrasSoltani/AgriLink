package com.agrilink.agriculturalmanagementservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

@Schema(description = "Requête de réservation d'une quantité sur une récolte")
public record ReservationQuantiteRequest(
        @Schema(description = "Quantité à réserver (> 0)", example = "25.0", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull @DecimalMin("0.01") BigDecimal quantite,
        @Schema(description = "Identifiant de la proposition associée (MS5)", example = "12", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull Long propositionId,
        @Schema(description = "Identifiant de l'annonce associée (MS5)", example = "5", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull Long annonceId
) {
}
