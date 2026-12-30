package com.agrilink.agriculturalmanagementservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Résultat de la réservation d'une quantité de récolte")
public record ReservationQuantiteResponse(
        @Schema(description = "Indique si la réservation a réussi", example = "true")
        boolean reservee,
        @Schema(description = "Identifiant UUID de la récolte")
        UUID recolteId,
        @Schema(description = "Quantité restante disponible après réservation", example = "175.0")
        Double quantiteRestante,
        @Schema(description = "Message de confirmation ou d'information")
        String message
) {
}
