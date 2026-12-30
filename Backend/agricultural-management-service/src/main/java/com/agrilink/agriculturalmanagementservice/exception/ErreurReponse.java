package com.agrilink.agriculturalmanagementservice.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.Map;

@Schema(description = "Structure standardisée des réponses d'erreur retournées par MS2")
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErreurReponse(
        @Schema(description = "Date et heure de l'erreur", example = "2026-12-30T10:15:30")
        LocalDateTime horodatage,
        @Schema(description = "Code HTTP de l'erreur", example = "400")
        int statut,
        @Schema(description = "Libellé du statut HTTP", example = "Bad Request")
        String erreur,
        @Schema(description = "Message détaillé de l'erreur", example = "Erreur de validation des données fournies")
        String message,
        @Schema(description = "URI de la requête ayant provoqué l'erreur", example = "/api/ms2/products")
        String chemin,
        @Schema(description = "Détail des erreurs de validation par champ (optionnel)")
        Map<String, String> erreursValidation
) {
    public ErreurReponse(int statut, String erreur, String message, String chemin) {
        this(LocalDateTime.now(), statut, erreur, message, chemin, null);
    }

    public ErreurReponse(int statut, String erreur, String message, String chemin, Map<String, String> erreursValidation) {
        this(LocalDateTime.now(), statut, erreur, message, chemin, erreursValidation);
    }
}
