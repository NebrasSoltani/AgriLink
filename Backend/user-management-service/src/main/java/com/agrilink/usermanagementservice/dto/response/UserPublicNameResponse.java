package com.agrilink.usermanagementservice.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Informations publiques minimales d'un agriculteur affichees sur la marketplace")
public record UserPublicNameResponse(
        @Schema(description = "Identifiant Keycloak de l'agriculteur", example = "a3f5c8e2-9d4b-4a1e-8c7d-1234567890ab")
        String keycloakId,
        @Schema(description = "Nom de famille public de l'agriculteur", example = "Ben Ammar")
        String lastName
) {
}
