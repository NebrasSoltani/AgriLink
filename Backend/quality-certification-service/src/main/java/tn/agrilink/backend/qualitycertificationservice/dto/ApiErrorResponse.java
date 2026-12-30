package tn.agrilink.backend.qualitycertificationservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Format standard des reponses d'erreur JSON de MS6")
public record ApiErrorResponse(
        @Schema(description = "Horodatage de l'erreur", example = "2026-12-30T00:15:00")
        LocalDateTime timestamp,
        @Schema(description = "Code HTTP de l'erreur", example = "400")
        int status,
        @Schema(description = "Type d'erreur", example = "Business Error")
        String error,
        @Schema(description = "Message explicatif", example = "La ressource demandee est introuvable.")
        String message
) {
}
