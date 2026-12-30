// ErrorResponse.java
package com.agrilink.usermanagementservice.exception;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Format standard des reponses d'erreur JSON de MS1")
public record ErrorResponse(
        @Schema(description = "Horodatage de l'erreur", example = "2026-12-29T23:55:00")
        LocalDateTime timestamp,
        @Schema(description = "Code HTTP de l'erreur", example = "400")
        int status,
        @Schema(description = "Libelle HTTP de l'erreur", example = "Bad Request")
        String error,
        @Schema(description = "Message explicatif", example = "Profil introuvable pour ce compte")
        String message,
        @Schema(description = "Chemin de la requete en erreur", example = "/api/ms1/users/me")
        String path
) {
}